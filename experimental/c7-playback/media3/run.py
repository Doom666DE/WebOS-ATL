# SPDX-License-Identifier: GPL-3.0-only
"""Compare the stock Media3 selector on two synthetic host decoder lists."""
from pathlib import Path as P
import os, tempfile, subprocess as sp, sys

if len(sys.argv) != 3:
    raise SystemExit("Pass the Media3 SDK dependency root and android.jar")
media=P(sys.argv[1]).resolve()
sdk=P(sys.argv[2]).resolve()
src=P(__file__).resolve().parent
if not sdk.is_file() or not (media/'aar/media3-exoplayer-1.5.1/classes.jar').is_file():
    raise SystemExit("Expected Android SDK and extracted Media3 1.5.1 AAR files")
rows=["03:1920:1080:5500000","01:1280:720:3100000","01:416:240:250000",
      "01:640:360:690000","01:960:544:1650000","05:2560:1440:8000000","06:3840:2160:16700000"]
# Plain JVM shims for Android framework calls. Media3 classes are unmodified.
stubs={
'content.res.Resources':'public static Resources getSystem(){return new Resources();} public Configuration getConfiguration(){return new Configuration();}',
'content.res.Configuration':'public android.os.LocaleList getLocales(){return new android.os.LocaleList();}',
'os.LocaleList':'public int size(){return 1;} public java.util.Locale get(int n){return java.util.Locale.ENGLISH;} public String toLanguageTags(){return "en";}',
'util.SparseArray':'public SparseArray(){} public SparseArray(int n){} public int size(){return 0;} public Object get(int i){return null;} public int indexOfKey(int i){return -1;} public SparseArray clone(){return new SparseArray();}',
'util.SparseBooleanArray':'public SparseBooleanArray(){} public SparseBooleanArray(int n){} public int size(){return 0;} public boolean get(int i){return false;} public int indexOfKey(int i){return -1;} public SparseBooleanArray clone(){return new SparseBooleanArray();}',
'os.Build':'public static final String DEVICE="test",MODEL="test",MANUFACTURER="test";public static class VERSION {public static int SDK_INT=24;public static String RELEASE="7";}',
'os.SystemClock':'public static long elapsedRealtime(){return 0;} public static long uptimeMillis(){return 0;}',
'text.TextUtils':'public static boolean isEmpty(CharSequence c){return c==null||c.length()==0;}public static boolean equals(CharSequence a,CharSequence b){return java.util.Objects.equals(a,b);}',
'util.Log':'public static int w(String k,String s){return 0;} public static int e(String k,String s){return 0;}',
'util.Pair':'public final Object first,second; public Pair(Object a,Object b){first=a;second=b;} public static Pair create(Object a,Object b){return new Pair(a,b);}',
}
with tempfile.TemporaryDirectory() as d:
 t=P(d)
 cp=os.pathsep.join(map(str,[t,media/'deps/*',*sorted((media/'aar').glob('*/classes.jar')),sdk]))
 for k,body in stubs.items():
  package,name=k.rsplit('.',1)
  (t/(name+'.java')).write_text('package android.'+package+';public class '+name+'{'+body+'}')

 (t/'MediaCodecInfo.java').write_text('''package android.media;
 public class MediaCodecInfo {
 public static class CodecProfileLevel {public int profile=32,level=256;}
 public static class CodecCapabilities{
 private final boolean protectedModel;
 public CodecCapabilities(boolean supports){protectedModel=supports;}
 public CodecProfileLevel[] profileLevels={new CodecProfileLevel()};
 public VideoCapabilities getVideoCapabilities(){return new VideoCapabilities();}
 public boolean isFeatureSupported(String k){return protectedModel && k.equals("secure-playback");}
 }
 public static class VideoCapabilities{
 public int getWidthAlignment(){return 1;}
 public int getHeightAlignment(){return 1;}
 public boolean areSizeAndRateSupported(int w,int h,double rate){
 return w>0&&h>0&&w<=3840&&h<=2160&&rate>0&&rate<=24;
 }
 }}''')
 (t/'Point.java').write_text('''package android.graphics;public class Point{
 public int x,y;public Point(int x,int y){this.x=x;this.y=y;}}''')
 sp.run(['javac','-nowarn','-d',t,'-cp',cp,*t.glob('*.java'),src/'RouteComparison.java',
         src.parent/'android/RendererProbe.java'],check=True)
 sp.run(['java','-cp',cp,'RouteComparison',*rows],check=True)
