import importlib.util, json, os, pathlib, sys, tempfile
from unittest.mock import patch
from types import SimpleNamespace

def load(path):
    spec=importlib.util.spec_from_file_location('candidate',path)
    m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m

module=load(sys.argv[1])
checks=[]
def check(title, predicate):
    checks.append(bool(predicate));print('PASS' if predicate else 'FAIL',title)

def fixture(root,name,manifest):
    d=root/name;d.mkdir();(d/'manifest.json').write_text(json.dumps(manifest));(d/'entry.so').write_bytes(b'synthetic fixture');(d/'probe').write_text('not executed');(d/'probe').chmod(0o700)

valid={'name':'test','arch':'arm','abi':1,'entry':'entry.so','probe':'probe','priority':1}
with tempfile.TemporaryDirectory() as tmp:
    base=pathlib.Path(tmp);manager=base/'manager';run=base/'run';root=run/'drm';root.mkdir(parents=True)
    fixture(root,'z-good',valid)
    fixture(root,'a-bad',[])
    with patch.object(module.subprocess,'Popen',return_value=SimpleNamespace(poll=lambda:0)) as fake:
        try: found=module.refresh(str(manager),str(run));check('non-object manifest does not block valid plugin',found==['test'] and fake.call_count==1)
        except Exception: check('non-object manifest does not block valid plugin',False)
    # Separate test: clear stale activation if only an invalid manifest exists.
    (root/'z-good'/'manifest.json').write_text('null');(root/'active.conf').write_text('ENV_ATL_DRM_PROVIDER=obsolete\n')
    with patch.object(module.subprocess,'Popen',return_value=SimpleNamespace(poll=lambda:0)) as fake:
        try: found=module.refresh(str(manager),str(run));check('invalid manifests never retain an obsolete activation',found==[] and 'obsolete' not in (root/'active.conf').read_text() and fake.call_count==0)
        except Exception: check('invalid manifests never retain an obsolete activation',False)
    (root/'a-bad'/'manifest.json').write_text(json.dumps(dict(valid,abi=True)))
    (root/'z-good'/'manifest.json').write_text(json.dumps(valid))
    with patch.object(module.subprocess,'Popen',return_value=SimpleNamespace(poll=lambda:0)) as fake:
        try: found=module.refresh(str(manager),str(run));check('schema rejects boolean ABI and keeps correct numeric ABI',found==['test'] and fake.call_count==1)
        except Exception: check('schema rejects boolean ABI and keeps correct numeric ABI',False)
    (root/'a-bad'/'manifest.json').write_text(json.dumps(dict(valid,abi=1.0)))
    with patch.object(module.subprocess,'Popen',return_value=SimpleNamespace(poll=lambda:0)) as fake:
        found=module.refresh(str(manager),str(run));check('schema rejects float ABI and keeps correct numeric ABI',found==['test'] and fake.call_count==1)
    (root/'a-bad'/'manifest.json').write_text(json.dumps(dict(valid,abi=2)))
    with patch.object(module.subprocess,'Popen',return_value=SimpleNamespace(poll=lambda:0)) as fake:
        found=module.refresh(str(manager),str(run));check('schema rejects unsupported ABI and keeps correct numeric ABI',found==['test'] and fake.call_count==1)
print(f'{sum(checks)}/{len(checks)} passed')
sys.exit(0 if all(checks) else 1)
