package android.net;
import java.io.*; import java.lang.reflect.*; import java.util.*;
public class LinkPropertiesRouteTest {
 static String route(String s) throws Exception { try { Method m=LinkProperties.class.getDeclaredMethod("selectDefaultInterface",BufferedReader.class);m.setAccessible(true);return (String)m.invoke(null,new BufferedReader(new StringReader(s))); } catch(NoSuchMethodException e){return new LinkProperties().getInterfaceName();}}
 static void check(String name,String expected,String actual){if(!Objects.equals(expected,actual))throw new AssertionError(name+": expected "+expected+" but got "+actual);System.out.println("PASS "+name);}
 static final String H="Iface Destination Gateway Flags RefCnt Use Metric Mask MTU Window IRTT\n";
 public static void main(String[] args)throws Exception{
  check("wifi selected","wlan0",route(H+"wlan0 00000000 01000000 0003 0 0 600 00000000 0 0 0\n"));
  check("prefer lowest metric","eth0",route(H+"wlan0 00000000 01000000 0003 0 0 600 00000000 0 0 0\neth0 00000000 02000000 0003 0 0 100 00000000 0 0 0\n"));
  check("skip down and rejected routes","wlan0",route(H+"eth0 00000000 00000000 0000 0 0 0 00000000 0 0 0\nlo 00000000 00000000 0201 0 0 0 00000000 0 0 0\nwlan0 00000000 01000000 0003 0 0 600 00000000 0 0 0\n"));
  check("skip invalid row","wlan0",route(H+"malformed\neth1 00000000 01000000 XY 0 0 BAD 00000000 0 0 0\nwlan0 00000000 01000000 0003 0 0 600 00000000 0 0 0\n"));
  check("no default route",null,route(H+"eth0 00000001 00000000 0001 0 0 0 00FFFFFF 0 0 0\n"));
  check("no invented route",null,route(H));
 }
}