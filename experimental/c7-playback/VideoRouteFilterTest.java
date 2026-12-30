// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

public final class VideoRouteFilterTest {
    public static void main(String[] args) {
        String[] dv = {"hevc","video/dolby-vision"}, hevc = {"hevc","video/hevc"};
        String[] avc = {"h264","video/avc"}, av1 = {"av1","video/av01"};
        String[] audio = {"aac","audio/mp4a-latm"};
        String[][] list = {hevc, av1, dv, audio, avc};
        assert VideoRouteFilter.subset(list, null) == list;
        assert VideoRouteFilter.subset(list, "auto") == list;
        assert VideoRouteFilter.subset(list, "other") == list;
        assert VideoRouteFilter.subset(null, "avc") == null;
        String[][] a = VideoRouteFilter.subset(list, "avc");
        assert a.length == 3 && a[0] == av1 && a[1] == audio && a[2] == avc;
        String[][] b = VideoRouteFilter.subset(list, "nodv");
        assert b.length == 4 && b[0] == hevc && b[1] == av1 && b[2] == audio && b[3] == avc;
        assert list[0] == hevc && list[2] == dv && list.length == 5;
        assert VideoRouteFilter.subset(a, "avc") == a;
        assert VideoRouteFilter.subset(b, "nodv") == b;
        assert VideoRouteFilter.subset(new String[][]{dv, hevc}, "avc").length == 0;
        String[][] unusual = {null, {}, {"missing"}, {"name",null}};
        assert VideoRouteFilter.subset(unusual, "avc") == unusual;
        assert VideoRouteFilter.subset(new String[][]{{"x","VIDEO/HEVC"},dv,dv}, "avc").length == 0;
        System.out.println("PASS 12 alternate video inventory checks");
    }
}
