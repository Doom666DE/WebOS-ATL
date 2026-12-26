#!/bin/sh
set -eu
R=$(cd "$(dirname "$0")/.." && pwd)
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
git -C "$T" init -q
git -C "$T" apply --whitespace=nowarn --exclude='src/api-impl/android/media/MediaCrypto.java' --include='src/api-impl/android/media/*' "$R/patchset/atl/0910-media-drm.patch"
git -C "$T" apply "$R/patchset/atl/1540-actual-drm-provider-capabilities.patch"
git -C "$T" apply "$R/patchset/atl/1550-drm-owned-session-lifecycle.patch"
git -C "$T" apply "$R/patchset/atl/1620-drm-provider-session-quota.patch"
mkdir "$T/out"
javac -nowarn -d "$T/out" "$T"/src/api-impl/android/media/*.java "$R"/tests/drm-provider-capabilities/android/os/*.java "$R"/tests/drm-provider-capabilities/android/media/*.java
env -u ATL_DRM_STUB ATL_DRM_CAPABILITIES=actual java -cp "$T/out" android.media.ProviderCapabilityTest actual
ATL_DRM_STUB=0 ATL_DRM_CAPABILITIES=actual java -cp "$T/out" android.media.ProviderCapabilityTest disabled
env -u ATL_DRM_STUB -u ATL_DRM_CAPABILITIES java -cp "$T/out" android.media.ProviderCapabilityTest legacy

env -u ATL_DRM_STUB -u ATL_DRM_CAPABILITIES java -cp "$T/out" android.media.DrmSessionLifecycleTest

env -u ATL_DRM_STUB ATL_DRM_CAPABILITIES=actual java -cp "$T/out" android.media.ProviderSessionQuotaTest
