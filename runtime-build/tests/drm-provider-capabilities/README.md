# Real DRM provider integration boundary (prototype, not a CDM)

This change separates legacy UI-only MediaDrm compatibility responses from the actual
installed-provider inventory. The opt-in mode ATL_DRM_CAPABILITIES=actual exposes only
the existing ClearKey implementation, not Widevine or PlayReady. The previous default
is unchanged to avoid regressing applications that query DRM while showing clear UI.

## Future authorized native provider

The LG webOS DRM service and Android MediaDrm/MediaCrypto are different interfaces.
A native license response alone cannot establish Android-compatible secure decoding.

A future vendor-authorized adapter must be supplied by an authorized platform or DRM
partner, initialized through their documented SDK, and wired to BOTH the license
session lifecycle and the protected media rendering path. Provisioning, credential
storage, policy, output protection, and decryption stay inside that implementation.
ATL should only hold opaque session/secure render handles; it must not export keys,
claim a vendor identity, lower the requested security level, or send decoded protected
samples to the ordinary software decoder. A backend is not advertised before both
parts are validated. No vendor backend is present or registered by this patch.

## Integration milestones

1. Obtain vendor-supported SDK/interface and explicit authorization for the target C7.
2. Implement the authorized adapter and its capability discovery. No provider when
   initialization, security level or protected rendering path is unsupported.
3. Implement lifecycle using opaque handles and close sessions on player teardown.
4. Bind the actual protected rendering destination supported by the vendor SDK.
5. Verify provider-approved reference material and restrictions including failures.
6. Only then enable the actual provider capability and test an entitled streaming app.

The current ClearKey provider uses only the existing ATL implementation and is not
a substitute for another DRM scheme. The registry does not expose a runtime injection
or provider registration interface. A future adapter must be integrated and tested
before activation; no placeholder or test double can grant protected playback.

References:
- https://source.android.com/docs/core/media/drm
- https://webostv.developer.lge.com/develop/guides/drm-content-playback
- https://developers.google.com/widevine/access

## Verification
- New host tests: actual mode, disabled override, legacy mode.
- Existing upstream ClearKey test unchanged.
- Not yet installed on a TV; does not implement Widevine/PlayReady.

## Session lifecycle follow-up

The second patch tracks session ownership and releases all owned sessions on close/release. Unknown or closed sessions cannot silently alter counters or accept a license response. The existing per-instance limit is enforced. Host tests use synthetic ClearKey material only; no real media license or credential is accessed.
