#!/usr/bin/env python3
"""Test, build sequentially and export an account-free Prism instance with pinned dependencies."""
from pathlib import Path
import argparse,hashlib,json,shutil,subprocess,zipfile
import loom,run_tests,test_classpaths
from prepare_platform import main as prepare_platform
from release_data import pack_version, release_notes, verify_archive
ROOT=Path(__file__).resolve().parents[1]
def export_markdown(source,target):
 text=(ROOT/source).read_text()
 base='https://github.com/lpke/mc-power-beta/blob/main/'
 text=text.replace('(docs/screenshots/','(screenshots/')
 for quote in ['"', "'"]:
  text=text.replace('src='+quote+'docs/screenshots/','src='+quote+'screenshots/')
  text=text.replace('src='+quote+'docs/logo.svg'+quote,'src='+quote+'logo.svg'+quote)
 text=text.replace('(docs/logo.svg)','(logo.svg)')
 text=text.replace('(docs/','('+base+'docs/').replace('(AGENTS.md)','('+base+'AGENTS.md)')
 text=text.replace('(music-assets.md)','('+base+'docs/music-assets.md)').replace('(LICENSE)','(LICENSE.txt)')
 target.write_text(text)
def build_all(offline):
 prepare_platform()
 for directory in loom.builds():loom.run(directory,*loom.package(directory),offline=offline)
def main():
 version=pack_version();release_notes()
 parser=argparse.ArgumentParser();parser.add_argument('--skip-build',action='store_true');parser.add_argument('--offline',action='store_true',help='Use cached Gradle dependencies');args=parser.parse_args()
 build_commit=subprocess.check_output(['git','rev-parse','HEAD'],cwd=ROOT,text=True).strip()
 build_clean=not subprocess.check_output(['git','status','--porcelain'],cwd=ROOT,text=True).strip()
 for entry in json.loads((ROOT/'vendor/libraries/manifest.json').read_text()):
  source=ROOT/entry['file']
  assert hashlib.sha256(source.read_bytes()).hexdigest()==entry['sha256'],f'Library changed: {source.name}'
 if not args.skip_build:
  # Tests go first when they can. A changed build input needs one pass over the builds before them.
  if test_classpaths.current():
   run_tests.run(rerun=True);print('Building',flush=True);build_all(args.offline)
  else:
   print('Building',flush=True);test_classpaths.refresh(package=True,offline=args.offline);run_tests.run(rerun=True)
 out=ROOT/'dist';out.mkdir(exist_ok=True);stage=out/'Power Beta'
 if stage.exists():shutil.rmtree(stage)
 shutil.copytree(ROOT/'pack',stage)
 shutil.copytree(ROOT/'docs/screenshots',stage/'screenshots')
 shutil.copy2(ROOT/'docs/logo.svg',stage/'logo.svg')
 mods=stage/'.minecraft/mods';mods.mkdir(parents=True)
 manifest=json.loads((ROOT/'vendor/manifest.json').read_text());installed=[]
 platform={'smoothbeta','stationapi','entityculling','glassnetworking','retroauth','stapi-fast-intro'}
 for entry in manifest:
  if entry['id'] not in platform:continue
  assert entry['enabled'],f'Platform dependency disabled: {entry["id"]}'
  src=ROOT/entry['file'];assert hashlib.sha256(src.read_bytes()).hexdigest()==entry['sha256'],f'Artifact changed: {src.name}'
  shutil.copy2(src,mods/src.name)
 jar_name=f'power-beta-{version}.jar'
 shutil.copy2(ROOT/'build/libs'/jar_name,mods/jar_name)
 defaults=ROOT/'src/main/resources/assets/powerbeta/defaults/power-beta.json'
 target=stage/'.minecraft/config/power-beta.json';target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(defaults,target)
 music=stage/'.minecraft/power-beta/music.json';music.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(defaults.with_name('music.json'),music)
 assert len(list(mods.glob('*.jar')))==7
 shutil.copy2(ROOT/'LICENSE',stage/'LICENSE.txt');export_markdown('README.md',stage/'README.md')
 shutil.copy2(ROOT/'vendor/manifest.json',stage/'COMPONENTS.json')
 export_markdown('CHANGELOG.md',stage/'CHANGELOG.md')
 for p in sorted(mods.iterdir()):installed.append({'file':p.name,'sha256':hashlib.sha256(p.read_bytes()).hexdigest(),'enabled':p.suffix=='.jar'})
 (stage/'PACK-MANIFEST.json').write_text(json.dumps({'name':'Power Beta','version':version,'mods':installed},indent=2)+'\n')
 forbidden={'accounts.json','level.dat','session.lock','servers.dat','power-beta-validation.command'}
 assert not any(p.name in forbidden for p in stage.rglob('*'))
 assert not any('validation' in p.name or 'modmenu' in p.name.lower() for p in mods.iterdir())
 archive=out/f'Power-Beta-{version}-Prism.zip'
 with zipfile.ZipFile(archive,'w',zipfile.ZIP_DEFLATED) as z:
  for p in sorted(stage.rglob('*')):
   if p.is_file():info=zipfile.ZipInfo(str(p.relative_to(out)),(1980,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,p.read_bytes())
 verify_archive(archive,version)
 digest=hashlib.sha256(archive.read_bytes()).hexdigest();(out/(archive.name+'.sha256')).write_text(digest+'  '+archive.name+'\n');print(archive,digest)
 if not args.skip_build:
  receipt={'commit':build_commit,
           'clean':build_clean and build_commit==subprocess.check_output(['git','rev-parse','HEAD'],cwd=ROOT,text=True).strip()
                   and not subprocess.check_output(['git','status','--porcelain'],cwd=ROOT,text=True).strip(),
           'version':version,'sha256':digest}
  (out/'build-receipt.json').write_text(json.dumps(receipt,indent=2)+'\n')
if __name__=='__main__':main()
