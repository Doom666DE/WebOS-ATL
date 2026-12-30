// SPDX-License-Identifier: GPL-3.0-only
package org.webosatl.c7;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;

/** Read-only queries on Android API 24+. No codec allocation, session or media input. */
public final class DecoderSurvey {
    private static final String DV = "video/dolby-vision";
    private final MediaCodecList codecs = new MediaCodecList(MediaCodecList.ALL_CODECS);

    public static final class Result {
        public final boolean eligible;
        public final boolean secure;
        public final boolean adaptive;
        public final boolean profile;
        public final boolean bitrate;
        public final boolean sizeAndRate;
        public final boolean combined;
        public final int decoders;

        private Result(boolean eligible, boolean secure, boolean adaptive, boolean profile,
                boolean bitrate, boolean sizeAndRate, boolean combined, int decoders) {
            this.eligible = eligible;
            this.secure = secure;
            this.adaptive = adaptive;
            this.profile = profile;
            this.bitrate = bitrate;
            this.sizeAndRate = sizeAndRate;
            this.combined = combined;
            this.decoders = decoders;
        }
    }

    private boolean find(MediaFormat f, String feature) {
        if (feature != null) f.setFeatureEnabled(feature, true);
        return codecs.findDecoderForFormat(f) != null;
    }

    private static MediaFormat format(int w, int h, int fpsMilli, int bps, int level) {
        MediaFormat f = MediaFormat.createVideoFormat(DV, w, h);
        f.setFloat("frame-rate", fpsMilli / 1000f);
        f.setInteger("bitrate", bps);
        f.setInteger("profile", 32); // DolbyVisionProfileDvheStn
        f.setInteger("level", level);
        return f;
    }

    /** Codec string dvhe.05.xx, with xx in the range 01..09. */
    public Result profile5(int w, int h, int fpsMilli, int bps, int levelNumber) {
        if (w < 1 || h < 1 || w > 16384 || h > 16384 || fpsMilli < 1 || fpsMilli > 240000
                || bps <= 0 || levelNumber < 1 || levelNumber > 9) {
            throw new IllegalArgumentException("Invalid video descriptor");
        }
        int level = 1 << (levelNumber - 1);
        boolean plain = find(format(w, h, fpsMilli, bps, level), null);
        boolean secure = find(format(w, h, fpsMilli, bps, level), "secure-playback");
        boolean adaptive = find(format(w, h, fpsMilli, bps, level), "adaptive-playback");
        boolean profile = false, bitrate = false, size = false, combined = false;
        int n = 0;
        for (MediaCodecInfo decoder : codecs.getCodecInfos()) {
            if (decoder.isEncoder()) continue;
            for (String mime : decoder.getSupportedTypes()) {
                if (!DV.equalsIgnoreCase(mime)) continue;
                n++;
                MediaCodecInfo.CodecCapabilities caps = decoder.getCapabilitiesForType(mime);
                MediaCodecInfo.VideoCapabilities video = caps.getVideoCapabilities();
                boolean p = false;
                for (MediaCodecInfo.CodecProfileLevel item : caps.profileLevels) {
                    if (item.profile == 32 && item.level >= level) p = true;
                }
                boolean b = video.getBitrateRange().contains(bps);
                boolean s = video.areSizeAndRateSupported(w, h, fpsMilli / 1000.0);
                profile |= p;
                bitrate |= b;
                size |= s;
                combined |= p && b && s && caps.isFormatSupported(format(w, h, fpsMilli, bps, level));
            }
        }
        return new Result(plain, secure, adaptive, profile, bitrate, size, combined, n);
    }

    /** A synthetic input check, independent of output speakers or available audio tracks. */
    public boolean audio(String mime, int channels) {
        if (!("audio/mp4a-latm".equals(mime) || "audio/ac3".equals(mime) || "audio/eac3".equals(mime))
                || (channels != 2 && channels != 6)) throw new IllegalArgumentException("Invalid audio descriptor");
        return find(MediaFormat.createAudioFormat(mime, 48000, channels), null);
    }
}
