package android.media;
import java.nio.charset.StandardCharsets;
public final class PR80DispatchTest {
 static int n,fail;
 static void check(boolean b,String label){n++;if(!b){fail++;System.out.println("FAIL "+label);}}
 interface Throwing {void run() throws Exception;}
 static void reject(Throwing f,String label){try{f.run();check(false,label);}catch(MediaDrmException e){check(true,label);}catch(Exception e){throw new RuntimeException(e);}}
 public static void main(String[] args)throws Exception{
  // Synthetic ClearKey material belongs entirely to this test.
  byte[] response="{\"keys\":[{\"kty\":\"oct\",\"k\":\"AAAAAAAAAAAAAAAAAAAAAA\",\"kid\":\"AQEBAQEBAQEBAQEBAQEBAQ\"}]}".getBytes(StandardCharsets.UTF_8);
  MediaDrm a=new MediaDrm(MediaDrm.CLEARKEY_UUID), b=new MediaDrm(MediaDrm.CLEARKEY_UUID);
  byte[] sa=a.openSession(), sb=b.openSession();
  a.provideKeyResponse(sa,response);
  b.provideKeyResponse(sb,response);
  check(a.queryKeyStatus(sa).size()==1,"own licensed test session visible");
  check(b.queryKeyStatus(sa).isEmpty(),"foreign session status hidden");
  reject(()->b.getKeyRequest(sa,null,"video/mp4",1,null),"foreign key request rejected");
  reject(()->b.provideKeyResponse(sa,response),"foreign response rejected");
  b.removeKeys(sa);
  check(a.queryKeyStatus(sa).size()==1,"foreign removal ignored");
  b.closeSession(sa);
  check(a.queryKeyStatus(sa).size()==1 && b.getOpenSessionCount()==1,"foreign close ignored");
  a.closeSession(sa);
  check(a.getOpenSessionCount()==0 && a.queryKeyStatus(sa).isEmpty(),"close releases owner session");
  reject(()->a.provideKeyResponse(sa,response),"closed session not resurrected");
  a.closeSession(sa);
  check(a.getOpenSessionCount()==0,"double close ignored");
  b.release();
  check(b.getOpenSessionCount()==0 && b.queryKeyStatus(sb).isEmpty(),"release closes owned sessions");
  reject(()->b.provideKeyResponse(sb,response),"released session rejected");
  if(true){
    MediaDrm w=new MediaDrm(MediaDrm.WIDEVINE_UUID);
    byte[] sc=w.openSession();
    reject(()->w.getKeyRequest(sc,null,"video/mp4",1,null),"widevine still fails honestly");
    check(w.queryKeyStatus(sb).isEmpty(),"no cross-provider status");
    w.release();
  }
  MediaDrm x=new MediaDrm(MediaDrm.CLEARKEY_UUID);
  byte[] first=x.openSession(), second=x.openSession();
  x.closeSession(first.clone());
  x.closeSession(first.clone());
  check(x.getOpenSessionCount()==1,"duplicate close preserves second session");
  byte[] preserved=second.clone(); second[0]^=1;
  x.release();
  reject(()->x.provideKeyResponse(preserved,response),"released original session rejected");
  reject(()->x.openSession(),"released instance cannot open session");
  System.out.println("checks="+n+" failures="+fail);
  if(fail!=0)System.exit(1);
 }
}
