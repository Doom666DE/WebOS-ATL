import android.net.Network;
import java.io.*;
import java.net.*;
import java.lang.reflect.InvocationTargetException;
public class NetworkApiTest {
 static int pass,fail;
 static Network n=new Network();
 interface Case { void run() throws Throwable; }
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void test(String name,Case c){try{c.run();pass++;System.out.println("PASS "+name);}catch(Throwable e){fail++;System.out.println("FAIL "+name+": "+e.getClass().getSimpleName());}}
 static Object call(String name,Class<?>[] sig,Object... args)throws Throwable{try{return Network.class.getMethod(name,sig).invoke(n,args);}catch(InvocationTargetException e){throw e.getCause();}}
 static final Class<?>[] DNS={String.class},URL_ONLY={URL.class},URL_PROXY={URL.class,Proxy.class};
 static URLConnection open(URL u)throws Throwable{return (URLConnection)call("openConnection",URL_ONLY,u);}
 static URLConnection open(URL u,Proxy p)throws Throwable{return (URLConnection)call("openConnection",URL_PROXY,u,p);}
 static void local(boolean proxy)throws Throwable{
  try(ServerSocket s=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
   s.setSoTimeout(2000);final String[] first={null};
   Thread t=new Thread(()->{try(Socket c=s.accept()){c.setSoTimeout(2000);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"US-ASCII"));first[0]=r.readLine();String l;while((l=r.readLine())!=null&&!l.isEmpty()){}c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nOK".getBytes("US-ASCII"));c.getOutputStream().flush();}catch(Exception e){}}); t.setDaemon(true);t.start();
   URLConnection c=proxy?open(new URL("http://example.invalid/probe"),new Proxy(Proxy.Type.HTTP,new InetSocketAddress("127.0.0.1",s.getLocalPort()))):open(new URL("http://127.0.0.1:"+s.getLocalPort()+"/probe"));
   check(c!=null,"connection");c.setConnectTimeout(1500);c.setReadTimeout(1500);
   try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()))){check("OK".equals(r.readLine()),"body");}
   t.join(2000);check(first[0]!=null&&first[0].contains(proxy?"http://example.invalid/probe":"/probe"),"request route");
  }
 }
 public static void main(String[] args)throws Throwable{
  test("numeric getByName",()->check(((InetAddress)call("getByName",DNS,"127.0.0.1")).isLoopbackAddress(),"loopback"));
  test("numeric getAllByName",()->{InetAddress[] a=(InetAddress[])call("getAllByName",DNS,"127.0.0.1");check(a.length>0&&a[0].isLoopbackAddress(),"loopback");});
  test("localhost resolver",()->check(((InetAddress)call("getByName",DNS,"localhost")).isLoopbackAddress(),"localhost"));
  test("normal HTTP exchange",()->local(false));
  test("explicit local HTTP proxy respected",()->local(true));
  test("non-HTTP rejected",()->{try{open(new URL("file:/tmp/not-read"));throw new AssertionError("protocol accepted");}catch(MalformedURLException good){}});
  test("null proxy rejected",()->{try{open(new URL("http://127.0.0.1/"),null);throw new AssertionError("null accepted");}catch(IllegalArgumentException good){}});
  test("HTTPS remains standard HTTPS connection",()->check(open(new URL("https://127.0.0.1/")) instanceof javax.net.ssl.HttpsURLConnection,"TLS type"));
  System.out.println("PASS="+pass+" FAIL="+fail);if(fail>0)System.exit(1);
 }
}
