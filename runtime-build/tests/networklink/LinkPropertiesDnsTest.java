package android.net;
import java.lang.reflect.*; import java.net.*; import java.util.*;
public class LinkPropertiesDnsTest {
 static List<String> dns(String json,String iface)throws Exception{List<InetAddress>a;try{Method m=LinkProperties.class.getDeclaredMethod("parseStatusDns",String.class,String.class);m.setAccessible(true);a=(List<InetAddress>)m.invoke(null,json,iface);}catch(NoSuchMethodException e){a=new LinkProperties().getDnsServers();}List<String>out=new ArrayList<>();for(InetAddress x:a)out.add(x.getHostAddress());return out;}
 static void check(String n,List<String> exp,List<String> got){if(!exp.equals(got))throw new AssertionError(n+": expected "+exp+" but got "+got);System.out.println("PASS "+n);}
 static final String BOTH="{\"returnValue\":true,\"wifi\":{\"state\":\"connected\",\"dns1\":\"192.0.2.1\",\"dns2\":\"192.0.2.2\"},\"wired\":{\"state\":\"connected\",\"dns1\":\"198.51.100.1\"}}";
 public static void main(String[] args)throws Exception{
 check("wifi selected",Arrays.asList("192.0.2.1","192.0.2.2"),dns(BOTH,"wlan0"));
 check("wired selected",Arrays.asList("198.51.100.1"),dns(BOTH,"eth0"));
 check("unknown route",Collections.emptyList(),dns(BOTH,"tun0"));
 check("denied",Collections.emptyList(),dns("{\"returnValue\":false}", "wlan0"));
 check("disconnected",Collections.emptyList(),dns("{\"returnValue\":true,\"wifi\":{\"state\":\"disconnected\",\"dns1\":\"192.0.2.1\"}}","wlan0"));
 check("numeric duplicate invalid",Arrays.asList("192.0.2.3"),dns("{\"returnValue\":true,\"wifi\":{\"state\":\"connected\",\"dns1\":\"192.0.2.3\",\"dns2\":\"192.0.2.3\",\"dns3\":\"not-a-host.invalid\"}}","wlan0"));
 check("invalid IPv4",Collections.emptyList(),dns("{\"returnValue\":true,\"wifi\":{\"state\":\"connected\",\"dns1\":\"999.2.3.4\"}}","wlan0"));
 check("malformed response",Collections.emptyList(),dns("not json","wlan0"));
 }
}