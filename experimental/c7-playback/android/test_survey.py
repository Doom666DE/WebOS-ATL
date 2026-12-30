# SPDX-License-Identifier: GPL-3.0-only
"""Run the Android query helper against two artificial decoders on a JDK."""
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory

root = Path(__file__).resolve().parent
sources = {
    "MediaFormat": """
public class MediaFormat {
    int w,h,n,level;
    float fps;
    String feature;
    public static MediaFormat createVideoFormat(String m,int w,int h) {
        MediaFormat f=new MediaFormat(); f.w=w; f.h=h; return f;
    }
    public static MediaFormat createAudioFormat(String m,int hz,int n) {
        assert hz==48000; MediaFormat f=new MediaFormat(); f.n=n; return f;
    }
    public void setFeatureEnabled(String k,boolean b){assert b&&feature==null; feature=k;}
    public void setInteger(String k,int x){if(k.equals("level"))level=x;}
    public void setFloat(String k,float x){fps=x;}
}""",
    "MediaCodecList": """
public class MediaCodecList {
    public static final int ALL_CODECS=1;
    public MediaCodecList(int kind){assert kind==ALL_CODECS;}
    public MediaCodecInfo[] getCodecInfos(){
        return new MediaCodecInfo[]{new MediaCodecInfo(1),new MediaCodecInfo(32)};
    }
    public String findDecoderForFormat(MediaFormat f){
        if(f.n!=0)return f.n==2?"audio":null;
        assert f.level==32 && f.fps==23.976f;
        return f.feature==null||f.feature.equals("adaptive-playback")?"video":null;
    }
}""",
    "MediaCodecInfo": """
public class MediaCodecInfo {
    final int level;
    MediaCodecInfo(int n){level=n;}
    public boolean isEncoder(){return false;}
    public String[] getSupportedTypes(){return new String[]{"video/dolby-vision"};}
    public CodecCapabilities getCapabilitiesForType(String m){return new CodecCapabilities(level);}
    public static class CodecProfileLevel {public int profile=32,level;}
    public static class CodecCapabilities {
        public CodecProfileLevel[] profileLevels={new CodecProfileLevel()};
        CodecCapabilities(int n){profileLevels[0].level=n;}
        public VideoCapabilities getVideoCapabilities(){return new VideoCapabilities(profileLevels[0].level);}
        public boolean isFormatSupported(MediaFormat f){return f.feature==null;}
    }
    public static class VideoCapabilities {
        int n;
        VideoCapabilities(int n){this.n=n;}
        public VideoCapabilities getBitrateRange(){return this;}
        public boolean contains(int b){return b<=20000000;}
        public boolean areSizeAndRateSupported(int w,int h,double rate){
            return rate<=24 && (n==1||w<=1920);
        }
    }
}""",
}
with TemporaryDirectory() as folder:
    tmp = Path(folder)
    for name, body in sources.items():
        (tmp / (name + ".java")).write_text("package android.media;\n" + body)
    (tmp / "Probe.java").write_text("""
import org.webosatl.c7.DecoderSurvey;
public class Probe {
    public static void main(String[] args) {
        DecoderSurvey q=new DecoderSurvey();
        DecoderSurvey.Result r=q.profile5(3840,2160,23976,16000000,6);
        assert r.decoders==2 && r.eligible && !r.secure && r.adaptive;
        assert r.profile && r.bitrate && r.sizeAndRate;
        assert !r.combined;
        assert q.profile5(1920,1080,23976,16000000,6).combined;
        assert !q.profile5(1920,1080,23976,21000000,6).combined;
        assert q.audio("audio/ac3",2) && !q.audio("audio/ac3",6);
        try {q.profile5(1920,1080,23976,16000000,0);throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        try {q.audio("video/avc",6);throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        System.out.println("PASS distinct feature queries, per-decoder intersection, limits and audio");
    }
}
""")
    run(["javac", "--release", "8", "-d", tmp, *tmp.glob("*.java"),
         root / "DecoderSurvey.java"], check=True)
    run(["java", "-ea", "-cp", tmp, "Probe"], check=True)
