/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.graphics.Bitmap
 *  android.graphics.Bitmap$Config
 *  android.graphics.Canvas
 *  android.graphics.Paint
 *  android.graphics.PorterDuff$Mode
 *  android.graphics.PorterDuffXfermode
 *  android.graphics.Rect
 *  android.graphics.Xfermode
 *  android.graphics.drawable.BitmapDrawable
 *  android.util.AttributeSet
 *  androidx.appcompat.widget.AppCompatImageView
 */
package com.besome.sketch.lib.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Xfermode;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;

public class CircleImageView
extends AppCompatImageView {
    public CircleImageView(Context context) {
        super(context);
    }

    public CircleImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public Bitmap a(Bitmap bitmap) {
        Bitmap bitmap2 = Bitmap.createBitmap((int)bitmap.getWidth(), (int)bitmap.getHeight(), (Bitmap.Config)Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap2);
        Paint paint = new Paint();
        Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(-16776961);
        canvas.drawCircle((float)(bitmap.getWidth() / 2), (float)(bitmap.getHeight() / 2), (float)(bitmap.getHeight() / 2), paint);
        paint.setXfermode((Xfermode)new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        return bitmap2;
    }

    public void onDraw(Canvas canvas) {
        BitmapDrawable bitmapDrawable = (BitmapDrawable)this.getDrawable();
        if (bitmapDrawable == null) {
            return;
        }
        if (this.getWidth() != 0 && this.getHeight() != 0) {
            bitmapDrawable = bitmapDrawable.getBitmap();
            int n = this.getMeasuredWidth();
            int n2 = this.getMeasuredHeight();
            if (bitmapDrawable != null) {
                if (n != bitmapDrawable.getWidth() || n2 != bitmapDrawable.getHeight()) {
                    bitmapDrawable = Bitmap.createScaledBitmap((Bitmap)bitmapDrawable, (int)n, (int)n2, (boolean)true);
                }
                canvas.drawBitmap(this.a((Bitmap)bitmapDrawable), 0.0f, 0.0f, null);
            }
        }
    }
}

