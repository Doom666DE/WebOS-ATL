// SPDX-License-Identifier: GPL-3.0-only
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer;
import androidx.media3.exoplayer.mediacodec.*;
import java.util.*;
import androidx.media3.exoplayer.trackselection.*;
import androidx.media3.exoplayer.source.*;
import androidx.media3.exoplayer.upstream.BandwidthMeter;
import androidx.media3.datasource.TransferListener;
import android.os.Handler;
import org.webosatl.c7.RendererProbe;

public class RouteComparison {
 public static void main(String[] args)throws Exception{
    for (int[] invalid : new int[][]{{0,1,1,1,1},{10,1,1,1,1},{1,0,1,1,1},
        {1,8193,1,1,1},{1,1,4321,1,1},{1,1,0,1,1},{1,1,1,0,1},{1,1,1,240001,1},{1,1,1,1,0}}) {
      try {
        RendererProbe.descriptor(invalid[0],invalid[1],invalid[2],invalid[3],invalid[4],false);
        throw new AssertionError("invalid format");
      } catch(IllegalArgumentException expected) {}
    }
    for (boolean accelerated : new boolean[]{false,true}) {
      for (boolean optionalDecoder : new boolean[]{false,true}) compare(args,optionalDecoder,accelerated);
    }
 }
 // Host-only. No application, license, media or Android service is contacted.
 static void compare(String[] args,boolean optionalDecoder,boolean accelerated)throws Exception{
    System.out.println("model secure decoder="+optionalDecoder+" accelerated="+accelerated);
    String mime=MimeTypes.VIDEO_DOLBY_VISION;
    android.media.MediaCodecInfo.CodecCapabilities caps=new android.media.MediaCodecInfo.CodecCapabilities(false);
    androidx.media3.exoplayer.mediacodec.MediaCodecInfo info=androidx.media3.exoplayer.mediacodec.MediaCodecInfo.newInstance(
      "c7.model",mime,mime,caps,accelerated,!accelerated,true,false,false);
    androidx.media3.exoplayer.mediacodec.MediaCodecInfo protectedInfo=androidx.media3.exoplayer.mediacodec.MediaCodecInfo.newInstance(
      "synthetic.secure",mime,mime,new android.media.MediaCodecInfo.CodecCapabilities(true),accelerated,!accelerated,true,false,false);
    if(!protectedInfo.secure||info.secure)throw new AssertionError("independent fixtures");
    int[] secureLookups={0},plainLookups={0};
    MediaCodecSelector codecs=(m,secure,tunnel)->{
      if(secure&&mime.equals(m))secureLookups[0]++;
      if(mime.equals(m)&&!secure&&!tunnel)plainLookups[0]++;
      if(optionalDecoder&&secure&&!tunnel&&mime.equals(m))return Collections.singletonList(protectedInfo);
      return mime.equals(m)&&!secure&&!tunnel?
      Collections.singletonList(info):Collections.emptyList();};
    List<Format> formats=new ArrayList<>();
    for(String a:args){
      String[] x=a.split(":");
      int level=Integer.parseInt(x[0]), w=Integer.parseInt(x[1]), h=Integer.parseInt(x[2]);
      int bitrate=Integer.parseInt(x[3]);
      Format f=RendererProbe.descriptor(level,w,h,23976,bitrate,false);
      Format marked=RendererProbe.descriptor(level,w,h,23976,bitrate,true);
      if (!("dvhe.05."+x[0]).equals(f.codecs) || f.drmInitData!=null ||
          marked.drmInitData==null || marked.drmInitData.schemeDataCount!=0 ||
          marked.width!=w || marked.height!=h || marked.bitrate!=bitrate ||
          marked.frameRate!=23.976f) throw new AssertionError("descriptor mismatch");
      int before=secureLookups[0],plainBefore=plainLookups[0];
      int markedFlags=MediaCodecVideoRenderer.supportsFormat(null,codecs,marked);
      if(secureLookups[0]<=before)throw new AssertionError("query missing");
      if((plainLookups[0]==plainBefore)!=optionalDecoder)throw new AssertionError("unexpected path");
      formats.add(marked);
      int result=MediaCodecVideoRenderer.supportsFormat(null,codecs,f);
      if(markedFlags!=result)throw new AssertionError("different flags "+markedFlags);
      String expectedFlags = accelerated ? "4_8_64_128_0" : "4_8_0_128_0";
      if(!RendererProbe.flags(result).equals(expectedFlags))throw new AssertionError(RendererProbe.flags(result));
      System.out.println(x[1]+" format="+RendererCapabilities.getFormatSupport(result)+" adaptive="+RendererCapabilities.getAdaptiveSupport(result));
      if(RendererCapabilities.getFormatSupport(result)!=C.FORMAT_HANDLED)throw new AssertionError();
    }
    System.out.println("PASS matched marked and plain format flags for "+formats.size()+" variants");
    RendererCapabilities r=new RendererCapabilities(){
      public String getName(){return "Reference";}
      public int getTrackType(){return C.TRACK_TYPE_VIDEO;}
      public int supportsMixedMimeTypeAdaptation(){return ADAPTIVE_NOT_SUPPORTED;}
      public int supportsFormat(Format f){
        try{return MediaCodecVideoRenderer.supportsFormat(null,codecs,f);}
        catch(Exception e){throw new AssertionError(e);}
      }
    };
    // The last three cases test a hypothetical viewport provided by an app.
    // Layout dp have no effect unless the caller uses them as video pixels.
    int[][] viewports={{3840,2160},{3840,2160},{3840,2160},{960,540},{1280,720},{1920,1080},
                       {3840,2160},{3840,2160},{3840,2160},{3840,2160}};
    String[] expected={"3840,2560,1920,1280,960,640,416","960,640,416","960,640,416",
                       "960,640,416","1280,960,640,416","1920,1280,960,640,416",
                       "960,1280,640,416","960,640,416","960,640,416","960,640,416"};
    for(int test=0;test<viewports.length;test++){
      DefaultTrackSelector.Parameters.Builder p=new DefaultTrackSelector.Parameters.Builder();
      p.setViewportSize(viewports[test][0],viewports[test][1],false);
      if(test==1 || test==6 || test==8)p.setMaxVideoBitrate(2000000);
      if(test==2 || test==7 || test==9)p.setMaxVideoSize(960,544);
      // Synthetic, host-only discriminator. A low average can have a high peak.
      List<Format> input = new ArrayList<>();
      for (Format f : formats) {
        if (test >= 6 && f.width == 1280) {
          f = f.buildUpon().setAverageBitrate(1500000)
              .setPeakBitrate(test >= 8 ? 3200000 : Format.NO_VALUE).build();
        }
        input.add(f);
      }
      DefaultTrackSelector s=new DefaultTrackSelector(p.build(),new AdaptiveTrackSelection.Factory());
      s.init(()->{},new BandwidthMeter(){
       public long getBitrateEstimate(){return 100000000;}
       public TransferListener getTransferListener(){return null;}
       public void addEventListener(Handler h,EventListener l){}

       public void removeEventListener(EventListener l){}
      });
      ExoTrackSelection selection=s.selectTracks(new RendererCapabilities[]{r},
        new TrackGroupArray(new TrackGroup("model",input.toArray(new Format[0]))),
        new MediaSource.MediaPeriodId("model"),Timeline.EMPTY).selections[0];
      List<String> widths=new ArrayList<>();
      for(int i=0;i<selection.length();i++)widths.add(""+selection.getFormat(i).width);
      String got=String.join(",",widths);
      System.out.println("selector "+test+" widths="+got);
      if(!got.equals(expected[test]))throw new AssertionError("case "+test+" expected "+expected[test]+" got "+got);
      s.release();
    }
 }
}
