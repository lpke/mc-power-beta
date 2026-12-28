"""Run the pack's Loom builds one at a time.

They share one Gradle daemon, so only the first build pays for a cold start. The daemon has its own
registry and stops with the script that started it. Loom caches are shared, so never run two at once.
"""
from pathlib import Path
import atexit
import json
import subprocess

ROOT = Path(__file__).resolve().parents[1]
DAEMON = [f'-Dorg.gradle.daemon.registry.base={ROOT / "build/loom-daemon"}', '-Dorg.gradle.daemon.idletimeout=120000',
          '-Dorg.gradle.jvmargs=-Xmx3G']
MISSING_DOWNLOAD = ['offline mode', 'Failed to setup Minecraft']  # Gradle's and Loom's own wording.
started = building = False


def catalog():
    """Enabled utility modules by name, in dependency order."""
    modules = json.loads((ROOT / 'source-build/modules.json').read_text())
    return {name: spec for name, spec in modules.items() if spec['enabled']}


def utilities():
    """The same modules' names by source folder."""
    return {spec['source']: name for name, spec in catalog().items()}


def builds():
    """Every build of the pack, in dependency order."""
    return ['input-api', 'modules/creative', 'modules/building', 'modules/worldedit', *utilities(), '.']


def stop():
    """Stop the daemon, unless a build was interrupted. Loom would leave its shared cache half written,
    so that daemon finishes and then times out on its own."""
    if not building:
        subprocess.run(['bash', './gradlew', *DAEMON, '--stop'], cwd=ROOT, capture_output=True)


def package(directory):
    """The tasks that make one build's jar and run Loom's checks. tools/run_tests.py owns the unit tests."""
    return ['jar' if directory == 'input-api' else 'remapJar', 'check', '-x', 'test', '-x', 'compileTestJava']


def run(directory, *arguments, offline=False):
    """Run one build from cached dependencies. Unless offline, fetch any that are missing."""
    global started, building
    if not started:
        started = True
        atexit.register(stop)
    module = utilities().get(directory)
    # Modules share one build folder. Without their own history, each would undo the last one's up-to-date checks.
    project = (['-p', 'source-build', '-Pmodule=' + module, '--project-cache-dir', ROOT / 'source-build/.gradle' / module]
               if module else ['-p', directory])
    print(f'  {module or directory}', flush=True)
    for cached in [True] if offline else [True, False]:
        building = True
        result = subprocess.run(['bash', './gradlew', *project, '--daemon', *DAEMON, '--console=plain', '-q',
                                 *(['--offline'] if cached else []), *arguments],
                                cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        building = False
        if not result.returncode:
            return
        if not any(sign in result.stdout for sign in MISSING_DOWNLOAD):
            break
    raise SystemExit(f'{result.stdout[-14000:]}\n{module or directory} failed to build')
