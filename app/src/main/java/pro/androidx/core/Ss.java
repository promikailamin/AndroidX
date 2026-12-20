/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.kq
 *  android.content.Context
 *  android.graphics.Rect
 *  android.text.TextPaint
 *  android.view.View
 *  android.view.ViewGroup$LayoutParams
 *  android.widget.RelativeLayout$LayoutParams
 *  android.widget.TextView
 */
package pro.androidx.core;

import pro.androidx.core.Ts;
import pro.androidx.core.kq;
import android.content.Context;
import android.graphics.Rect;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class Ss
extends Ts {
    public Context T;
    public Object U = "";
    public TextView V;
    public TextView W;
    public int aa = 20;
    public int ba = 4;
    public int ca = 2;
    public int da = 0;
    public int ea = 0;

    public Ss(Context context, String string, String string2) {
        super(context, string, string2, true);
        this.T = context;
        this.a(context);
    }

    private void a(Context context) {
        switch (this.b) {
            case "b":
                this.e = 0x50000000;
                this.aa = 25;
                break;
            case "d":
                this.e = -657931;
                break;
            case "n":
                this.e = -3155748;
                break;
            case "s":
                this.e = -1;
                break;
            case "m":
                this.e = 0x30000000;
                break;
            default:
                break;
        }
        float density = this.D;
        this.aa = (int)((float)this.aa * density);
        this.ba = (int)((float)this.ba * density);
        this.da = this.ca = (int)((float)this.ca * density);
        if (this.b.equals("m") && this.a(this.c).length() >= 0) {
            this.W = this.b(this.c);
            this.addView((View)this.W);
            this.da = this.getDropdownTypeWidth();
        }
        if (this.b.equals("m") || this.b.equals("d") || this.b.equals("n") || this.b.equals("s")) {
            this.V = this.c("");
            this.addView((View)this.V);
        }
        this.a((float)(this.aa + this.da), this.G, false);
    }

    private int getDropdownTypeWidth() {
        Rect rect = new Rect();
        TextPaint textPaint = this.W.getPaint();
        String string = this.a(this.c);
        textPaint.getTextBounds(string, 0, string.length(), rect);
        return rect.width() + this.ca * 2;
    }

    private int getLabelWidth() {
        Rect rect = new Rect();
        this.V.getPaint().getTextBounds(this.V.getText().toString(), 0, this.V.getText().length(), rect);
        return rect.width() + this.ba;
    }

    public final String a(String charSequence) {
        String string = kq.b((String)charSequence);
        charSequence = string;
        if (string.length() > 0) {
            charSequence = new StringBuilder();
            ((StringBuilder)charSequence).append(string);
            ((StringBuilder)charSequence).append(" : ");
            charSequence = ((StringBuilder)charSequence).toString();
        }
        return charSequence;
    }

    public final TextView b(String string) {
        TextView textView = new TextView(this.T);
        textView.setText((CharSequence)this.a(string));
        textView.setTextSize(8.0f);
        textView.setTypeface(null, 1);
        string = new RelativeLayout.LayoutParams(-2, this.G);
        int n = this.ca;
        string.setMargins(n, 0, n, 0);
        textView.setPadding(0, 0, 0, 0);
        textView.setLayoutParams((ViewGroup.LayoutParams)string);
        textView.setBackgroundColor(0);
        textView.setSingleLine();
        textView.setGravity(17);
        textView.setTextColor(-1);
        return textView;
    }

    public final TextView c(String string) {
        TextView textView = new TextView(this.T);
        textView.setText((CharSequence)string);
        textView.setTextSize(9.0f);
        string = new RelativeLayout.LayoutParams(this.aa, this.G);
        string.setMargins(this.da, 0, this.ea, 0);
        textView.setPadding(0, 0, 0, 0);
        textView.setLayoutParams((ViewGroup.LayoutParams)string);
        textView.setBackgroundColor(0);
        textView.setSingleLine();
        textView.setGravity(17);
        if (!this.b.equals("m")) {
            textView.setTextColor(-268435456);
        } else {
            textView.setTextColor(-251658241);
        }
        return textView;
    }

    public Object getArgValue() {
        if (!(this.b.equals("d") || this.b.equals("m") || this.b.equals("s"))) {
            return this.U;
        }
        return this.V.getText();
    }

    public String getMenuName() {
        return this.c;
    }

    public void setArgValue(Object object) {
        this.U = object;
        if (this.b.equals("d") || this.b.equals("m") || this.b.equals("s")) {
            int n;
            this.V.setText((CharSequence)object.toString());
            this.V.getLayoutParams().width = n = Math.max(this.aa, this.getLabelWidth());
            this.a((float)(n + this.da), this.G, true);
        }
    }
}

