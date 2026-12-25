package com.neonglass.player;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;

public final class IntroAudioController {
    private MediaPlayer player;

    public void playIntro(Context context, boolean enabled) {
        if (!enabled) return;
        release();
        try {
            player = MediaPlayer.create(context, R.raw.intro_sound);
            if (player != null) {
                player.setAudioAttributes(
                    new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                );
                player.setVolume(0.85f, 0.85f);
                player.setOnCompletionListener(mp -> release());
                player.start();
            }
        } catch (Exception ignored) {
            release();
        }
    }

    public void release() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
            } catch (Exception ignored) {
            }
            try {
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }
    }
}
