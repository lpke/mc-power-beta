"""Keep a local copy of the jars each module compiles and tests against.

Loom is slow to start, so only this step runs it. The copy is refreshed when a build input
changes. Modules of this pack are left out: the tests compile those from source.
"""
from pathlib import Path
import hashlib
import json
import re
import tempfile
import zipfile
import loom
from prepare_platform import main as prepare_platform

ROOT = Path(__file__).resolve().parents[1]
DEPS = ROOT / 'tests/build/deps'
# Build files name these modules directly. source-build/modules.json lists what the others need.
SHARED = {'input-api', 'modules/creative', 'modules/controls'}
IN_HOUSE = re.compile(r'power[_-]([a-z_-]+)-\d')


def suite_name(directory):
    return 'root' if directory == '.' else Path(directory).name


def tested_modules():
    """Every module with a test folder. A new one is picked up without registering it."""
    found = ['.', *(str(p.parents[1].relative_to(ROOT)) for p in
                    [*ROOT.glob('input-api/src/test'), *sorted(ROOT.glob('modules/*/src/test'))])]
    unknown = set(found) - set(loom.builds())
    if unknown:
        raise SystemExit(f'No enabled build compiles the tests in {", ".join(sorted(unknown))}')
    return found


def needed_jars():
    """Modules that must be built first, because Loom cannot configure a tested module without their jars."""
    needed, catalog, names = set(SHARED), loom.catalog(), loom.utilities()
    for directory in reversed([*names]):
        if directory in needed or directory in tested_modules():
            needed.update(catalog[name]['source'] for name in catalog[names[directory]]['dependencies'])
    return needed


def fingerprint():
    files = [ROOT / 'gradle/wrapper/gradle-wrapper.properties', ROOT / 'source-build/modules.json',
             ROOT / 'vendor/manifest.json', *sorted(ROOT.glob('vendor/libraries/*')),
             ROOT / 'tools/prepare_platform.py', ROOT / 'tests/export.init.gradle', Path(__file__), Path(loom.__file__)]
    for build in sorted({*loom.builds(), 'source-build'} - set(loom.utilities())):
        files += [ROOT / build / name for name in ['build.gradle', 'settings.gradle', 'gradle.properties']]
    for name in ['*.accesswidener', 'fabric.mod.json']:
        files += sorted(ROOT.glob('modules/*/src/main/resources/' + name))
    digest = hashlib.sha256(json.dumps(tested_modules()).encode())
    for path in files:
        if path.is_file():
            # The pack version changes every release and never changes a dependency.
            content = re.sub(rb'(?m)^mod_version=.*$', b'', path.read_bytes())
            digest.update(str(path.relative_to(ROOT)).encode() + b'\0' + content + b'\0')
    return digest.hexdigest()


def current():
    snapshot = DEPS / 'suites.json'
    if not snapshot.is_file():
        return False
    saved = json.loads(snapshot.read_text())
    return saved['fingerprint'] == fingerprint() and jars(saved['suites']) <= {jar.name for jar in (DEPS / 'jars').iterdir()}


def jars(suites):
    return {jar for suite in suites.values() for names in suite['jars'].values() for jar in names}


def store(jar):
    """Copy a jar without its nested jars. Equal contents share one file, however they were zipped."""
    with zipfile.ZipFile(jar) as source:
        names = sorted(name for name in set(source.namelist()) if not name.endswith(('/', '.jar')))
        digest = hashlib.sha256()
        for name in names:
            info = source.getinfo(name)
            digest.update(f'{name}\0{info.CRC}\0{info.file_size}\0'.encode())
        target = DEPS / 'jars' / f'{digest.hexdigest()[:16]}.jar'
        if not target.exists():
            partial = target.with_suffix('.part')
            with zipfile.ZipFile(partial, 'w', zipfile.ZIP_DEFLATED) as copy:
                for name in names:
                    copy.writestr(zipfile.ZipInfo(name), source.read(name), zipfile.ZIP_DEFLATED)
            partial.replace(target)
    return target.name


def read(directory, classpaths):
    """Split each classpath into modules of this pack and jars from elsewhere."""
    suite = {'dir': directory, 'tests': directory in tested_modules(), 'modules': {}, 'jars': {}}
    for kind, paths in classpaths.items():
        files = [path for path in map(Path, paths) if path.suffix == '.jar']
        if kind == 'processors':  # The others only write metadata for release jars.
            files = [path for path in files if path.name.startswith('lombok-')]
        own = {path: match[1].replace('beta-input', 'input-api') for path in files if (match := IN_HOUSE.match(path.name))}
        suite['modules'][kind] = list(dict.fromkeys(own.values()))
        suite['jars'][kind] = [store(path) for path in files if path not in own]
    return suite


def refresh(package=False, offline=False):
    """Export every suite's classpaths. With package, the same pass also builds all the release jars."""
    (DEPS / 'jars').mkdir(parents=True, exist_ok=True)
    mark = fingerprint()
    prepare_platform()
    suites, needed = {}, needed_jars()
    with tempfile.TemporaryDirectory() as folder:
        for directory in loom.builds():
            output = Path(folder) / 'classpaths.json'
            tasks = loom.package(directory) if package or directory in needed else []
            if directory in needed or directory in tested_modules():
                tasks += ['exportClasspaths', '--init-script', ROOT / 'tests/export.init.gradle', f'-PexportTo={output}']
            if tasks:
                loom.run(directory, *tasks, offline=offline)
            if output.exists():
                suites[suite_name(directory)] = read(directory, json.loads(output.read_text()))
                output.unlink()
    used = {name for suite in suites.values() for names in suite['modules'].values() for name in names}
    if used - set(suites):
        raise SystemExit(f'List what depends on {", ".join(sorted(used - set(suites)))} in source-build/modules.json')
    wanted = jars(suites)
    snapshot = DEPS / 'suites.json'
    snapshot.with_suffix('.part').write_text(json.dumps({'fingerprint': mark, 'suites': suites}, indent=1))
    snapshot.with_suffix('.part').replace(snapshot)
    for jar in (DEPS / 'jars').iterdir():
        if jar.name not in wanted:
            jar.unlink()
