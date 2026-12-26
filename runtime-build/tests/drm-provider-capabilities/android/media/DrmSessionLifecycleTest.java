package android.media;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
public final class DrmSessionLifecycleTest {
 static int pass,fail;
 static void check(boolean ok,String name){if(ok){pass++;System.out.println("PASS "+name);}else{fail++;System.out.println("FAIL "+name);}}
 static final byte[] OWN_TEST_RESPONSE=("{\"keys\":[{\"kty\":\"oct\",\"kid\":\"AAAAAAAAAAAAAAAAAAAAAA\",\"k\":\"AQEBAQEBAQEBAQEBAQEBAQ\"}],\"type\":\"temporary\"}").getBytes(StandardCharsets.UTF_8);
 public static void main(String[] args)throws Exception{
  MediaDrm a=new MediaDrm(MediaDrm.CLEARKEY_UUID),b=new MediaDrm(MediaDrm.CLEARKEY_UUID);
  byte[] a1=a.openSession(),a2=a.openSession(),b1=b.openSession();
  a.provideKeyResponse(a1,OWN_TEST_RESPONSE);b.provideKeyResponse(b1,OWN_TEST_RESPONSE);
  check(a.getOpenSessionCount()==2,"two sessions owned by first instance");
  a.closeSession(b1);check(a.getOpenSessionCount()==2,"foreign close cannot decrement count");
  check(!b.queryKeyStatus(b1).isEmpty(),"foreign close cannot release other instance key");
  check(a.queryKeyStatus(b1).isEmpty(),"foreign session status not exposed");
  a.closeSession(a2);a.closeSession(a2);check(a.getOpenSessionCount()==1,"repeated close cannot decrement another session");
  try{a.provideKeyResponse(a2,OWN_TEST_RESPONSE);check(false,"closed session cannot be recreated through response");}catch(MediaDrmException e){check(true,"closed session cannot be recreated through response");}
  check(AtlClearKey.keyStatus(a2).isEmpty(),"closed session has no retained test keys");
  a.release();check(a.getOpenSessionCount()==0,"release closes all owned sessions");
  check(AtlClearKey.keyStatus(a1).isEmpty(),"release removes own test keys");
  check(!b.queryKeyStatus(b1).isEmpty(),"release leaves other instance intact");
  try{a.openSession();check(false,"released instance cannot open session");}catch(MediaDrmException e){check(true,"released instance cannot open session");}
  b.close();b.close();check(b.getOpenSessionCount()==0,"close idempotently releases sessions");
  check(AtlClearKey.keyStatus(b1).isEmpty(),"close removes own test keys");
  MediaDrm c=new MediaDrm(MediaDrm.CLEARKEY_UUID);for(int i=0;i<c.getMaxSessionCount();i++)c.openSession();
  try{c.openSession();check(false,"declared per-instance session limit enforced");}catch(MediaDrmException e){check(true,"declared per-instance session limit enforced");}
  c.release();check(c.getOpenSessionCount()==0,"release after many sessions");
  System.out.println("passed="+pass+" failed="+fail);if(fail>0)System.exit(1);
 }
}
