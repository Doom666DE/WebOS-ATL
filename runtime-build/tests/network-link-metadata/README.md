# Link metadata regression checks

Build the patched ATL source with `runtime-build/patch-tree.sh atl <dir>`. Compile its `android/net/{LinkProperties,LinkAddress,IpPrefix,RouteInfo}.java` together with the two test files against an Android SDK `android.jar` using a JDK (Java 8 bytecode). Run `android.net.LinkMetadataTest` and `android.net.RouteMetadataTest` with the compiled classes first on the classpath.

The first test uses an actual up, non-loopback host interface and compares reported address count to Java's host interface data; it prints only counts. The second uses reserved documentation address ranges in IPv4 and IPv6 fixture tables. It checks valid and malformed rows, rejected routes, interface isolation, address normalization, gateway byte order and prefix matching. These host checks do not claim a TV playback fix or exercise the Android Parcel implementation.
