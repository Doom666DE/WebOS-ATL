// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import android.content.Context;
import androidx.media3.common.C;
import androidx.media3.common.DrmInitData;
import androidx.media3.common.Format;
import androidx.media3.common.MimeTypes;
import androidx.media3.exoplayer.RendererCapabilities;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil;
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer;
import java.util.Collections;

/** Query the installed Android decoder list via Media3. No player or DRM session. */
public final class RendererProbe {
    private RendererProbe() {}

    public static Format descriptor(int level, int width, int height, int milliFps,
                                    int bitrate, boolean marked) {
        if (level < 1 || level > 9 || width <= 0 || width > 8192 ||
                height <= 0 || height > 4320 || milliFps <= 0 ||
                milliFps > 240000 || bitrate <= 0) {
            throw new IllegalArgumentException("Invalid numeric video descriptor");
        }
        Format.Builder b = new Format.Builder().setSampleMimeType(MimeTypes.VIDEO_DOLBY_VISION)
                .setCodecs("dvhe.05.0" + level).setWidth(width).setHeight(height)
                .setFrameRate(milliFps / 1000f).setAverageBitrate(bitrate);
        // An empty marker exercises the format support branch only.
        if (marked) b.setDrmInitData(new DrmInitData(Collections.emptyList()))
                     .setCryptoType(C.CRYPTO_TYPE_FRAMEWORK);
        return b.build();
    }

    public static int assess(Context context, Format f) throws MediaCodecUtil.DecoderQueryException {
        return MediaCodecVideoRenderer.supportsFormat(context, MediaCodecSelector.DEFAULT, f);
    }

    public static String flags(int value) {
        return RendererCapabilities.getFormatSupport(value) + "_"
                + RendererCapabilities.getAdaptiveSupport(value) + "_"
                + RendererCapabilities.getHardwareAccelerationSupport(value) + "_"
                + RendererCapabilities.getDecoderSupport(value) + "_"
                + RendererCapabilities.getTunnelingSupport(value);
    }
}
