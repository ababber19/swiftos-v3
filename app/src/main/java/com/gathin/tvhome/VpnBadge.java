package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;

/**
 * A coloured capsule drawn inside the network pill while a VPN is up (green with a lock) or down
 * (red with a lock). In icon-only mode the text is omitted and only the lock inside the capsule is drawn.
 */
final class VpnBadge extends ReplacementSpan {

    private static final int GREEN = 0xFF30D158;
    private static final int INK = 0xFF06290F;
    private static final int RED = 0xFFFF453A;
    private static final int INK_OFF = 0xFFFFFFFF;

    private final Drawable lock;
    private final float density;
    private final int fill, ink;
    private final boolean iconOnly;
    private final RectF rect = new RectF();

    VpnBadge(Drawable lock, float density, boolean up, boolean iconOnly) {
        this.fill = up ? GREEN : RED;
        this.ink = up ? INK : INK_OFF;
        this.lock = lock != null ? lock.mutate() : null;
        if (this.lock != null) this.lock.setTint(this.ink);
        this.density = density;
        this.iconOnly = iconOnly;
    }

    private float textSize(Paint p) {
        return p.getTextSize() * 0.78f;
    }

    private float lockSize(Paint p) {
        return lock != null ? p.getTextSize() * 0.8f : 0;
    }

    private float lockGap() {
        return lock != null ? 4 * density : 2 * density;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        if (iconOnly) {
            return (int) (8 * density + 7 * density + lockSize(paint) + 7 * density);
        }
        float old = paint.getTextSize();
        paint.setTextSize(textSize(paint));
        float w = paint.measureText(text, start, end);
        paint.setTextSize(old);
        return (int) (8 * density + 7 * density + lockSize(paint) + lockGap() + w + 9 * density);
    }

    @Override
    public void draw(@NonNull Canvas c, CharSequence text, int start, int end, float x, int top, int y, int bottom,
                     @NonNull Paint paint) {
        float base = paint.getTextSize();
        float lockPx = lockSize(paint);
        float h = base * 1.3f;
        float cy = (top + bottom) / 2f;
        float left = x + 8 * density;
        float right = x + getSize(paint, text, start, end, null);
        rect.set(left, cy - h / 2f, right, cy + h / 2f);

        int oldColor = paint.getColor();
        paint.setColor(fill);
        c.drawRoundRect(rect, h / 2f, h / 2f, paint);

        int lx = (int) (left + 7 * density);
        if (lock != null) {
            lock.setBounds(lx, (int) (cy - lockPx / 2f), (int) (lx + lockPx), (int) (cy + lockPx / 2f));
            lock.draw(c);
        }

        if (!iconOnly) {
            paint.setColor(ink);
            paint.setTextSize(textSize(paint));
            Paint.FontMetrics fm = paint.getFontMetrics();
            float ty = cy - (fm.ascent + fm.descent) / 2f;
            c.drawText(text, start, end, lx + lockPx + lockGap(), ty, paint);
            paint.setTextSize(base);
        }
        paint.setColor(oldColor);
    }
}
