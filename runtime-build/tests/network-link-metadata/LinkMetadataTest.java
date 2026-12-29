package android.net;
import java.net.*;
import java.util.*;
public class LinkMetadataTest {
 public static void main(String[] args) throws Exception {
  NetworkInterface ni=null;
  for(Enumeration<NetworkInterface> e=NetworkInterface.getNetworkInterfaces();e.hasMoreElements();) { NetworkInterface n=e.nextElement(); if(n.isUp()&&!n.isLoopback()&&!n.getInterfaceAddresses().isEmpty()){ni=n;break;} }
  if(ni==null) throw new AssertionError("No testable host network");
  final NetworkInterface chosen=ni;
  LinkProperties props=new LinkProperties(){ @Override public String getInterfaceName(){ return chosen.getName(); }};
  int expected=0; for(InterfaceAddress a:chosen.getInterfaceAddresses()) if(a.getAddress()!=null && !a.getAddress().isAnyLocalAddress() && !a.getAddress().isMulticastAddress() && a.getNetworkPrefixLength()>=0) expected++;
  int actual=props.getLinkAddresses().size();
  System.out.println("Expected real host link addresses: "+expected+"; reported: "+actual);
  boolean addresses=expected>0&&actual==expected;
  boolean routes; try { LinkProperties.class.getDeclaredMethod("readIpv4Routes",java.io.BufferedReader.class,String.class); routes=true; } catch(NoSuchMethodException e){routes=false;}
  System.out.println("Addresses: "+(addresses?"PASS":"FAIL")+"; route parser exists: "+(routes?"PASS":"FAIL"));
  if(!addresses||!routes) throw new AssertionError("Incomplete link metadata");
 }
}
