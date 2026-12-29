package android.net;
import java.io.*;
import java.net.*;
import java.util.*;
public class RouteMetadataTest {
 static int checks;
 static void check(boolean yes,String label){if(!yes)throw new AssertionError(label);checks++;System.out.println("PASS "+label);}
 static BufferedReader input(String s){return new BufferedReader(new StringReader(s));}
 public static void main(String[] args)throws Exception{
  String v4="Iface Destination Gateway Flags RefCnt Use Metric Mask\n"+
   "wlan0 00000000 010200C0 0003 0 0 10 00000000\n"+
   "wlan0 000200C0 00000000 0001 0 0 10 00FFFFFF\n"+
   "eth0 00000000 010300C0 0003 0 0 1 00000000\n"+
   "wlan0 00000000 010200C0 0203 0 0 10 00000000\n"+
   "wlan0 00000000 010200C0 0002 0 0 10 00000000\n"+
   "wlan0 000200C0 00000000 0001 0 0 10 00FF00FF\n"+
   "wlan0 ZZ000000 00000000 0001 0 0 10 00000000\n";
  List<RouteInfo> routes=LinkProperties.readIpv4Routes(input(v4),"wlan0");
  check(routes.size()==2,"only active link and valid routes");
  RouteInfo def=routes.get(0), direct=routes.get(1);
  check(def.isDefaultRoute()&&def.isIPv4Default(),"IPv4 default route");
  check(def.hasGateway()&&def.getGateway().getHostAddress().equals("192.0.2.1"),"IPv4 gateway endian");
  check(direct.getDestination().toString().equals("192.0.2.0/24")&&!direct.hasGateway(),"direct network and prefix");
  check(direct.matches(InetAddress.getByName("192.0.2.99"))&&!direct.matches(InetAddress.getByName("192.0.3.1")),"prefix containment");
  check(LinkProperties.readIpv4Routes(input(v4),null).isEmpty(),"unknown interface remains unknown");
  String zero="00000000000000000000000000000000";
  String gw="fe800000000000000000000000000001";
  String v6=zero+" 00 "+zero+" 00 "+gw+" 00000010 00000000 00000000 00000003 wlan0\n"+
   "20010db8000000000000000000000000 40 "+zero+" 00 "+zero+" 00000010 00000000 00000000 00000001 wlan0\n"+
   zero+" 00 20010db8000000000000000000000000 40 "+gw+" 00000010 00000000 00000000 00000003 wlan0\n"+
   zero+" 00 "+zero+" 00 "+gw+" 00000010 00000000 00000000 00000203 wlan0\n";
  List<RouteInfo> six=LinkProperties.readIpv6Routes(input(v6),"wlan0");
  check(six.size()==2,"IPv6 excludes source-specific and reject routes");
  check(six.get(0).isIPv6Default()&&six.get(0).getGateway().equals(InetAddress.getByName("fe80::1")),"IPv6 default and gateway");
  check(six.get(1).matches(InetAddress.getByName("2001:db8::ab"))&&!six.get(1).hasGateway(),"IPv6 direct prefix");
  IpPrefix prefix=new IpPrefix("192.0.2.123/24");
  check(prefix.getAddress().getHostAddress().equals("192.0.2.0"),"canonical prefix masks host bits");
  byte[] raw=prefix.getRawAddress();raw[0]=1;check(prefix.getRawAddress()[0]==(byte)192,"immutable prefix bytes");
  LinkAddress la=new LinkAddress("192.0.2.99/24");check(la.getPrefixLength()==24&&la.getAddress().getHostAddress().equals("192.0.2.99"),"link address preserves host bits");
  boolean denied=false;try{new IpPrefix("example.com/24");}catch(IllegalArgumentException ex){denied=true;}check(denied,"hostname never looked up");
  boolean rejected=false;try{new IpPrefix("192.0.2.1/33");}catch(IllegalArgumentException ex){rejected=true;}check(rejected,"invalid prefix rejected");
  System.out.println("Passed "+checks+" route metadata checks.");
 }
}
