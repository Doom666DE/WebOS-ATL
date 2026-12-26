package android.media;
import java.util.UUID;
public class ProviderCapabilityTest {
 static int pass,fail;static void check(boolean ok,String name){if(ok){pass++;System.out.println("PASS "+name);}else{fail++;System.out.println("FAIL "+name);}}
 public static void main(String[] args)throws Exception {
 UUID clear=MediaDrm.CLEARKEY_UUID,wide=MediaDrm.WIDEVINE_UUID,pr=MediaDrm.PLAYREADY_UUID,unknown=new UUID(0,0);
 String mode=args[0];
 if(mode.equals("actual")){
 check(MediaDrm.isCryptoSchemeSupported(clear),"real ClearKey remains supported");
 check(!MediaDrm.isCryptoSchemeSupported(wide),"missing Widevine provider is not supported");
 check(!MediaDrm.isCryptoSchemeSupported(pr),"missing PlayReady provider is not supported");
 check(!MediaDrm.isCryptoSchemeSupported(unknown),"unknown scheme rejected");
 check(MediaDrm.isCryptoSchemeSupported(clear,"video/mp4",1),"ClearKey CENC software capability");
 check(!MediaDrm.isCryptoSchemeSupported(clear,"video/mp4",5),"hardware-secure decoder not claimed");
 check(!MediaDrm.isCryptoSchemeSupported(clear,"video/mp4",-1),"invalid security level rejected");
 check(!MediaDrm.getSupportedCryptoSchemes().contains(wide)&&MediaDrm.getSupportedCryptoSchemes().contains(clear),"provider enumeration only actual schemes");
 try {new MediaDrm(wide);check(false,"missing provider constructor rejected");}catch(UnsupportedSchemeException e){check(true,"missing provider constructor rejected");}
 try {new MediaDrm(pr);check(false,"missing PlayReady constructor rejected");}catch(UnsupportedSchemeException e){check(true,"missing PlayReady constructor rejected");}
 try(MediaDrm c=new MediaDrm(clear)){check(!"Google".equals(c.getPropertyString("vendor")),"ClearKey vendor not misidentified"); check(c.getPropertyByteArray("deviceUniqueId").length==0,"actual mode provides no fabricated device identity"); try{c.openSession(5);check(false,"unsupported hardware session denied");}catch(MediaDrmException e){check(true,"unsupported hardware session denied");} byte[] sess=c.openSession(1); check(sess.length>0,"supported software session opens");c.closeSession(sess);}
 }else if(mode.equals("disabled")){
 check(!MediaDrm.isCryptoSchemeSupported(clear)&&!MediaDrm.isCryptoSchemeSupported(wide),"disable override remains authoritative");
 check(MediaDrm.getSupportedCryptoSchemes().isEmpty(),"disabled enumeration empty");
 }else{
 check(MediaDrm.isCryptoSchemeSupported(wide)&&MediaDrm.isCryptoSchemeSupported(pr),"legacy startup compatibility retained");
 check(MediaDrm.isCryptoSchemeSupported(clear),"legacy ClearKey retained");
 try(MediaDrm c=new MediaDrm(wide)){try{c.getKeyRequest(c.openSession(),new byte[0],"video/mp4",1,null);check(false,"no fake Widevine license");}catch(MediaDrmException e){check(true,"no fake Widevine license");}}
 }
 System.out.println("passed="+pass+" failed="+fail);if(fail>0)System.exit(1);
 }
}
