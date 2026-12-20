/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.util.AttributeSet
 *  android.view.MotionEvent
 *  android.widget.ScrollView
 */
package com.besome.sketch.lib.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ScrollView;

public class CustomScrollView
extends ScrollView {
    public boolean a = true;
    public boolean b = true;

    public CustomScrollView(Context context) {
        super(context);
    }

    public CustomScrollView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public void a() {
        this.a = false;
    }

    public void b() {
        this.a = true;
    }

    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (this.b && this.a) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        return false;
    }

    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.b && this.a) {
            return super.onTouchEvent(motionEvent);
        }
        return false;
    }

    public void setUseScroll(boolean bl) {
        this.b = bl;
    }
}

