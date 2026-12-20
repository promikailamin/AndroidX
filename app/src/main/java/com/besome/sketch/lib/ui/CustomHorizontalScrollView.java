/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.util.AttributeSet
 *  android.view.MotionEvent
 *  android.widget.HorizontalScrollView
 */
package com.besome.sketch.lib.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.HorizontalScrollView;

public class CustomHorizontalScrollView
extends HorizontalScrollView {
    public a a;
    public boolean b = true;
    public boolean c = true;

    public CustomHorizontalScrollView(Context context) {
        super(context);
    }

    public CustomHorizontalScrollView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public void a() {
        this.b = false;
    }

    public void b() {
        this.b = true;
    }

    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (this.c && this.b) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        return false;
    }

    public void onScrollChanged(int n, int n2, int n3, int n4) {
        super.onScrollChanged(n, n2, n3, n4);
        a a2 = this.a;
        if (a2 != null) {
            a2.a(n, n2, n3, n4);
        }
    }

    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.c && this.b) {
            return super.onTouchEvent(motionEvent);
        }
        return false;
    }

    public void setOnScrollChangedListener(a a2) {
        this.a = a2;
    }

    public void setUseScroll(boolean bl) {
        this.c = bl;
    }

    public static interface a {
        public void a(int var1, int var2, int var3, int var4);
    }
}

