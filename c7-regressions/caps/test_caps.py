import json,pathlib,subprocess,sys,tempfile
exe=pathlib.Path(sys.argv[1]).resolve()
cases=[("4.10.2","m16p3",1,"starfish",True),("3.9.0","m16p",1,"starfish",False),("3.9.3","m16p3",1,"starfish",False),("4.10.2","m16p",1,"starfish",False),("4.10.3","m16p3",1,"starfish",False),("5.5.0","m16p3",1,"starfish",False),("4.10.2","m16p3",0,"starfish",False),("4.10.2","m16p3",1,"ndl",False),("0.0.0","unknown",1,"starfish",False)]
passed=0
with tempfile.TemporaryDirectory() as td:
 for fw,m,j,b,w in cases:
  out=pathlib.Path(td)/"caps.json"
  subprocess.run([str(exe),fw,m,str(j),b,str(out)],check=True)
  result=json.loads(out.read_text())
  expected={"securePipeline":True,"types":["WIDEVINE_MODULAR"],"svpVersion":30} if w else None
  ok=result.get("drm")==expected
  if j and b=="starfish":ok=ok and result.get("video",{}).get("h264",{}).get("w")==1920
  passed+=ok;print("PASS" if ok else "FAIL",fw,m,j,b,"DRM =",result.get("drm"))
print(f"{passed}/{len(cases)} passed");sys.exit(0 if passed==len(cases) else 1)
