#!/bin/sh
set -eu
T=tree/src/api-impl/android
java -m jdk.compiler/com.sun.tools.javac.Main -d out stubs/android/os/*.java stubs/android/media/*.java "$T"/atl/drm/*.java $(find "$T"/media -maxdepth 1 -name '*.java' ! -name AtlHwCaps.java) PR80DispatchTest.java
# Explicitly disable the external provider. Only synthetic ClearKey data and harmless stubs.
env -u ATL_DRM_PROVIDER -u ATL_DRM_STUB ATL_DRM=0 java -cp out android.media.PR80DispatchTest
