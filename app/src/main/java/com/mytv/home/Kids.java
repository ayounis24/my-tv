package com.mytv.home;

import android.content.Context;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.widget.ImageView;

/**
 * The girls as little 3D figures: pre-rendered clips with a see-through background,
 * in assets/kids/kidN_clip.webp. N follows the order of the names on the phone page.
 * If the files are missing (or the TV is older than Android 9) nothing is shown.
 */
final class Kids {
    static final String WALK = "walk", WAVE = "wave", CHEER = "cheer", JUMP = "jump", DANCE = "dance";
    /** relative heights (the figures are rendered at the same size). */
    private static final float[] SCALE = {1f, 0.88f, 0.8f};
    private static int count = -1;

    private Kids() { }

    static int count(Context c) {
        if (count >= 0) return count;
        int n = 0;
        if (Build.VERSION.SDK_INT >= 28) {
            while (n < 5) {
                try { c.getAssets().open(path(n, WALK)).close(); n++; } catch (Exception e) { break; }
            }
        }
        return count = n;
    }

    static float scale(int kid) { return kid < SCALE.length ? SCALE[kid] : 0.8f; }

    /** The figure of this girl, or -1. */
    static int of(Context c, String girl) {
        int i = girl == null ? -1 : Stars.girls(c).indexOf(girl);
        return i >= 0 && i < count(c) ? i : -1;
    }

    private static String path(int kid, String clip) { return "kids/kid" + (kid + 1) + "_" + clip + ".webp"; }

    static ImageView view(Context c) {
        ImageView v = new ImageView(c);
        v.setScaleType(ImageView.ScaleType.FIT_END);
        v.setFocusable(false);
        return v;
    }

    /** Plays a clip `times` times (-1 = forever), then runs `after`. */
    static boolean play(ImageView v, int kid, String clip, int times, Runnable after) {
        if (Build.VERSION.SDK_INT < 28) return false;
        try {
            Drawable d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(v.getContext().getAssets(), path(kid, clip)));
            stop(v);
            v.setImageDrawable(d);
            if (d instanceof AnimatedImageDrawable) {
                AnimatedImageDrawable a = (AnimatedImageDrawable) d;
                a.setRepeatCount(times < 0 ? AnimatedImageDrawable.REPEAT_INFINITE : Math.max(0, times - 1));
                if (after != null) a.registerAnimationCallback(new Animatable2.AnimationCallback() {
                    @Override public void onAnimationEnd(Drawable dr) { v.post(after); }
                });
                a.start();
            } else if (after != null) v.postDelayed(after, 3000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static void stop(ImageView v) {
        if (Build.VERSION.SDK_INT < 28 || v == null) return;
        Drawable old = v.getDrawable();
        if (old instanceof AnimatedImageDrawable) {
            ((AnimatedImageDrawable) old).clearAnimationCallbacks();
            ((AnimatedImageDrawable) old).stop();
        }
        v.setImageDrawable(null);
    }
}
