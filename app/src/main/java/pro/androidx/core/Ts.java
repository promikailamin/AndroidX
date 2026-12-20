/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.Gx
 *  pro.androidx.core.Rs
 *  pro.androidx.core.mq
 *  pro.androidx.core.wB
 *  android.content.Context
 *  android.graphics.Canvas
 *  android.graphics.Paint
 *  android.graphics.Paint$Style
 *  android.graphics.Path
 *  android.graphics.Rect
 *  android.graphics.RectF
 *  android.view.View$MeasureSpec
 *  android.widget.RelativeLayout
 */
package pro.androidx.core;

import pro.androidx.core.Gx;
import pro.androidx.core.Rs;
import pro.androidx.core.mq;
import pro.androidx.core.wB;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.widget.RelativeLayout;

public class Ts
extends RelativeLayout {
    public int A;
    public int B;
    public int C;
    public float D;
    public Rs E;
    public int F;
    public int G;
    public int H;
    public int I;
    public int J;
    public boolean K;
    public boolean L;
    public Paint M;
    public Paint N;
    public Paint O;
    public int P;
    public int Q;
    public int R;
    public Gx S;
    public Context a;
    public String b;
    public String c;
    public int d;
    public int e;
    public Paint f;
    public boolean g;
    public int h;
    public int i;
    public int j;
    public int k;
    public int l;
    public int m;
    public int n;
    public int o;
    public int p;
    public int q;
    public int r;
    public int s;
    public int t;
    public int u;
    public int v;
    public int w;
    public int x;
    public int y;
    public int z;

    public Ts(Context var1_1, String var2_2, String var3_3, boolean var4_4) {
        super(var1_1);
        this.h = 3;
        this.i = 12;
        this.j = 15;
        this.k = 3;
        this.l = 2;
        this.m = 15;
        this.n = 15;
        int var5_5 = this.o = 15;
        int var6_6 = this.h;
        this.p = var5_5 + var6_6;
        this.q = this.p + 10;
        this.r = this.q + var6_6;
        this.s = 6;
        this.t = 60;
        this.u = 2;
        this.v = 2;
        this.w = 3;
        this.x = 0;
        this.y = 2;
        this.B = var6_6 = this.i;
        this.C = var6_6;
        this.E = null;
        this.F = 100;
        this.G = 14;
        this.H = 15;
        this.I = 6;
        this.J = 4;
        this.K = false;
        this.L = false;
        this.P = 1;
        this.Q = 1;
        this.R = 0x30000000;
        this.S = null;
        this.a = var1_1;
        this.b = var2_2;
        this.c = var3_3 != null && var3_3.indexOf(".") > 0 ? var3_3.substring(0, var3_3.indexOf(".")) : var3_3;
        this.a();
        switch (this.b) {
            case "s":
            case "v":
            case "p":
            case "l":
            case "a":
                this.d = 1;
                break;
            case "m":
                this.d = 9;
                break;
            case "h":
                this.u = 8;
                this.d = 7;
                break;
            case "f":
                this.u = 4;
                this.d = 5;
                break;
            case "e":
                this.u = 4;
                this.d = 12;
                break;
            case "c":
                this.u = 4;
                this.d = 10;
                break;
            case "n":
                this.d = 3;
                break;
            case "d":
                this.d = 3;
                this.w = 4;
                break;
            case "b":
                this.w = 8;
                this.x = 5;
                this.d = 2;
                break;
            case " ":
                this.u = 4;
                this.d = 4;
                break;
        }
        this.e = this.R;
        this.g = var4_4;
        this.setWillNotDraw(false);
        this.a(var1_1);
    }

    public Ts(Context context, String string, boolean bl) {
        this(context, string, "", bl);
    }

    private float[] getBooleanReflections() {
        int n = this.A / 2;
        int n2 = this.P;
        float f = n2 / 2 + 0;
        float f2 = n;
        return new float[]{f, f2, f2, n2 / 2 + 0, f2, n2 / 2 + 0, this.z - n, n2 / 2 + 0};
    }

    private float[] getBooleanShadows() {
        int n = this.A;
        int n2 = n / 2;
        int n3 = this.z;
        int n4 = this.P;
        float f = n3 - n4 / 2;
        float f2 = n2;
        return new float[]{f, f2, n3 - n2, n - n4 / 2, n3 - n2, n - n4 / 2, f2, n - n4 / 2};
    }

    private float[] getNumberBottomShadows() {
        int n = this.A;
        int n2 = n / 2;
        float f = this.z - n2;
        int n3 = this.P;
        return new float[]{f, n - n3 / 2, n2, n - n3 / 2};
    }

    private float[] getNumberTopReflections() {
        int n = this.A / 2;
        float f = n;
        int n2 = this.P;
        return new float[]{f, n2 / 2 + 0, this.z - n, n2 / 2 + 0};
    }

    private float[] getRectReflections() {
        int n = this.P;
        return new float[]{0.0f, n / 2 + 0, this.z - n / 2, n / 2 + 0, n / 2 + 0, 0.0f, n / 2 + 0, this.A - n / 2};
    }

    private float[] getRectShadows() {
        int n = this.z;
        int n2 = this.P;
        float f = n - n2 / 2;
        float f2 = n - n2 / 2;
        int n3 = this.A;
        return new float[]{f, 0.0f, f2, n3 - n2 / 2, n - n2 / 2, n3 - n2 / 2, 0.0f, n3 - n2 / 2};
    }

    public void a() {
        this.S = mq.a((String)this.b, (String)this.c);
    }

    public void a(float f, float f2, boolean bl) {
        this.z = this.d == 9 ? (int)f + this.H : (int)f;
        this.A = (int)f2;
        if (bl) {
            this.e();
        }
    }

    public void a(Ts ts, boolean bl, boolean bl2, int n) {
        this.e = -16777216;
        this.d = ts.d;
        this.z = ts.z;
        this.A = ts.A;
        this.B = ts.B;
        this.C = ts.C;
        if (!bl) {
            if (bl2) {
                this.d = 4;
                this.A = (int)(this.D * 6.0f);
            } else if (n > 0) {
                this.B = n - this.h;
            }
        }
        this.e();
    }

    public final void a(Context context) {
        this.D = wB.a((Context)context, (float)1.0f);
        float f = this.h;
        float f2 = this.D;
        this.h = (int)(f * f2);
        this.i = (int)((float)this.i * f2);
        this.j = (int)((float)this.j * f2);
        this.m = (int)((float)this.m * f2);
        this.n = (int)((float)this.n * f2);
        this.k = (int)((float)this.k * f2);
        this.l = (int)((float)this.l * f2);
        this.o = (int)((float)this.o * f2);
        this.p = (int)((float)this.p * f2);
        this.q = (int)((float)this.q * f2);
        this.r = (int)((float)this.r * f2);
        this.s = (int)((float)this.s * f2);
        this.t = (int)((float)this.t * f2);
        this.B = (int)((float)this.B * f2);
        this.C = (int)((float)this.C * f2);
        this.w = (int)((float)this.w * f2);
        this.u = (int)((float)this.u * f2);
        this.x = (int)((float)this.x * f2);
        this.v = (int)((float)this.v * f2);
        this.y = (int)((float)this.y * f2);
        this.F = (int)((float)this.F * f2);
        this.G = (int)((float)this.G * f2);
        this.I = (int)((float)this.I * f2);
        this.J = (int)((float)this.J * f2);
        this.H = (int)((float)this.H * f2);
        this.P = (int)((float)this.P * f2);
        this.Q = (int)((float)this.Q * f2);
        if (this.P < 2) {
            this.P = 2;
        }
        if (this.Q < 2) {
            this.Q = 2;
        }
        this.f = new Paint();
        if (!this.g) {
            this.K = true;
            this.L = true;
        }
        this.M = new Paint();
        this.M.setColor(-536870912);
        this.M.setStrokeWidth((float)this.P);
        this.N = new Paint();
        this.N.setColor(-1610612736);
        this.N.setStyle(Paint.Style.STROKE);
        this.N.setStrokeWidth((float)this.P);
        this.O = new Paint();
        this.O.setColor(-1593835521);
        this.O.setStyle(Paint.Style.STROKE);
        this.O.setStrokeWidth((float)this.Q);
        this.setLayerType(0, null);
        this.a((float)this.F, this.G + this.u + this.v, false);
    }

    public final void a(Canvas canvas) {
        Path path = new Path();
        int n = this.A;
        int n2 = n / 2;
        float f = n2;
        path.moveTo(f, (float)n);
        path.lineTo(0.0f, f);
        path.lineTo(f, 0.0f);
        path.lineTo((float)(this.z - n2), 0.0f);
        path.lineTo((float)this.z, f);
        path.lineTo((float)(this.z - n2), (float)this.A);
        canvas.drawPath(path, this.f);
        if (this.K) {
            canvas.drawLines(this.getBooleanShadows(), this.N);
        }
        if (this.L) {
            canvas.drawLines(this.getBooleanReflections(), this.O);
        }
    }

    public final void a(Path path) {
        path.moveTo(0.0f, (float)this.k);
        path.lineTo((float)this.k, 0.0f);
        path.lineTo((float)this.o, 0.0f);
        path.lineTo((float)this.p, (float)this.h);
        path.lineTo((float)this.q, (float)this.h);
        path.lineTo((float)this.r, 0.0f);
        path.lineTo((float)(this.z - this.k), 0.0f);
        path.lineTo((float)this.z, (float)this.k);
    }

    public final void a(Path path, int n) {
        path.lineTo((float)this.j, (float)(n - this.l));
        float f = this.j + this.l;
        float f2 = n;
        path.lineTo(f, f2);
        path.lineTo((float)(this.z - this.k), f2);
        path.lineTo((float)this.z, (float)(n + this.k));
    }

    public final void a(Path path, int n, boolean bl, int n2) {
        path.lineTo((float)this.z, (float)(n - this.k));
        float f = this.z - this.k;
        float f2 = n;
        path.lineTo(f, f2);
        if (bl) {
            path.lineTo((float)(this.r + n2), f2);
            path.lineTo((float)(this.q + n2), (float)(this.h + n));
            path.lineTo((float)(this.p + n2), (float)(this.h + n));
            path.lineTo((float)(this.o + n2), f2);
        }
        if (n2 > 0) {
            path.lineTo((float)(this.l + n2), f2);
            path.lineTo((float)n2, (float)(n + this.l));
        } else {
            path.lineTo((float)(n2 + this.k), f2);
            path.lineTo(0.0f, (float)(n - this.k));
        }
    }

    public final float[] a(int n) {
        int n2 = this.P;
        float f = n2 / 2 + 0;
        int n3 = this.k;
        float f2 = n - n3;
        float f3 = n2 / 2 + 0;
        float f4 = n3;
        float f5 = n2 / 2 + 0;
        float f6 = n3;
        float f7 = n3;
        float f8 = n2 / 2 + 0;
        float f9 = n3;
        float f10 = n2 / 2 + 0;
        float f11 = this.o;
        float f12 = n2 / 2 + 0;
        float f13 = this.p;
        n = this.h;
        float f14 = n2 / 2 + n;
        int n4 = this.q;
        float f15 = n4;
        float f16 = n2 / 2 + n;
        float f17 = n4;
        float f18 = n + n2 / 2;
        n = this.r;
        return new float[]{f, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13, f14, f15, f16, f17, f18, n, n2 / 2 + 0, n, n2 / 2 + 0, this.z - n3, n2 / 2 + 0};
    }

    public final float[] a(int n, int n2) {
        int n3 = this.j;
        int n4 = this.l;
        float f = n3 + n4;
        int n5 = this.P;
        return new float[]{f, n - n5 / 2, n3 - n5 / 2, n + n4, n3 - n5 / 2, n + n4, n3 - n5 / 2, n2 - n4};
    }

    public final float[] a(int n, boolean bl, int n2) {
        float[] fArray = bl ? new float[24] : new float[8];
        int n3 = this.z;
        fArray[0] = n3;
        int n4 = this.k;
        int n5 = this.P;
        fArray[1] = n - n4 - n5 / 2;
        fArray[2] = n3 - n4;
        fArray[3] = n - n5 / 2;
        if (bl) {
            fArray[4] = n3 - n4;
            fArray[5] = n - n5 / 2;
            n3 = this.r;
            fArray[6] = n2 + n3;
            fArray[7] = n - n5 / 2;
            fArray[8] = n3 + n2;
            fArray[9] = n - n5 / 2;
            int n6 = this.q;
            fArray[10] = n2 + n6;
            n3 = this.h;
            fArray[11] = n + n3 - n5 / 2;
            fArray[12] = n6 + n2;
            fArray[13] = n + n3 - n5 / 2;
            n6 = this.p;
            fArray[14] = n2 + n6;
            fArray[15] = n + n3 - n5 / 2;
            fArray[16] = n6 + n2;
            fArray[17] = n3 + n - n5 / 2;
            n3 = this.o;
            fArray[18] = n2 + n3;
            fArray[19] = n - n5 / 2;
            if (n2 > 0) {
                fArray[20] = n3 + n2;
                fArray[21] = n - n5 / 2;
                fArray[22] = n2 + this.l;
                fArray[23] = n - n5 / 2;
            } else {
                fArray[20] = n3 + n2;
                fArray[21] = n - n5 / 2;
                fArray[22] = n2 + n4;
                fArray[23] = n - n5 / 2;
            }
        } else if (n2 > 0) {
            fArray[4] = n3 - n4;
            fArray[5] = n - n5 / 2;
            fArray[6] = n2 + this.l;
            fArray[7] = n - n5 / 2;
        } else {
            fArray[4] = n3 - n4;
            fArray[5] = n - n5 / 2;
            fArray[6] = n2 + n4;
            fArray[7] = n - n5 / 2;
        }
        return fArray;
    }

    public final void b(Canvas canvas) {
        Path path = new Path();
        this.a(path);
        int n = this.A;
        int n2 = this.d;
        boolean bl = true;
        boolean bl2 = n2 != 5;
        this.a(path, n, bl2, 0);
        canvas.drawPath(path, this.f);
        if (this.K) {
            canvas.drawLines(this.b(0, this.A), this.N);
            n = this.A;
            bl2 = this.d != 5 ? bl : false;
            canvas.drawLines(this.a(n, bl2, 0), this.N);
        }
        if (this.L) {
            canvas.drawLines(this.a(this.A), this.O);
        }
    }

    public boolean b() {
        boolean bl = this.d >= 10;
        return bl;
    }

    public final float[] b(int n, int n2) {
        int n3 = this.z;
        int n4 = this.P;
        float f = n3 - n4 / 2;
        int n5 = this.k;
        return new float[]{f, n + n5, n3 - n4 / 2, n2 - n5};
    }

    public final void c(Canvas canvas) {
        canvas.drawRect(new Rect(0, 0, this.z, this.A), this.f);
        Path path = new Path();
        int n = this.z;
        int n2 = this.J;
        path.moveTo((float)(n - n2), (float)n2);
        n2 = this.z;
        n = this.J;
        int n3 = this.I;
        path.lineTo((float)(n2 - n - n3 / 2), (float)(n + n3));
        n2 = this.z;
        n = this.J;
        path.lineTo((float)(n2 - n - this.I), (float)n);
        canvas.drawPath(path, this.M);
    }

    public boolean c() {
        boolean bl = this.d == 12;
        return bl;
    }

    public final float[] c(int n, int n2) {
        float f = n2 + this.l;
        n2 = this.P;
        return new float[]{f, n2 / 2 + n, this.z - this.k, n + n2 / 2};
    }

    public int d() {
        return this.getTotalHeight() - this.h;
    }

    public final void d(Canvas canvas) {
        Path path = new Path();
        path.moveTo(0.0f, (float)this.s);
        path.arcTo(new RectF(0.0f, 0.0f, (float)this.t, (float)(this.s * 2)), 180.0f, 180.0f);
        path.lineTo((float)(this.z - this.k), (float)this.s);
        path.lineTo((float)this.z, (float)(this.s + this.k));
        this.a(path, this.A, true, 0);
        canvas.drawPath(path, this.f);
        if (this.K) {
            canvas.drawLines(this.b(this.s, this.A), this.N);
            canvas.drawLines(this.a(this.A, true, 0), this.N);
        }
    }

    public void e() {
        this.requestLayout();
    }

    public final void e(Canvas canvas) {
        Path path = new Path();
        int n = this.A;
        int n2 = this.B;
        int n3 = this.h;
        n = n + n2 - n3;
        n3 = this.n + n + this.C - n3;
        this.a(path);
        this.a(path, this.A, true, this.j);
        this.a(path, n);
        this.a(path, this.n + n, true, this.j);
        this.a(path, n3);
        this.a(path, this.m + n3, true, 0);
        canvas.drawPath(path, this.f);
        if (this.K) {
            canvas.drawLines(this.b(0, this.A), this.N);
            canvas.drawLines(this.a(this.A, true, this.j), this.N);
            canvas.drawLines(this.a(this.A, n), this.N);
            canvas.drawLines(this.b(n, this.n + n), this.N);
            canvas.drawLines(this.a(this.n + n, true, this.j), this.N);
            canvas.drawLines(this.a(this.n + n, n3), this.N);
            canvas.drawLines(this.b(n3, this.m + n3), this.N);
            canvas.drawLines(this.a(this.m + n3, true, 0), this.N);
        }
        if (this.L) {
            canvas.drawLines(this.a(this.m + n3), this.O);
            canvas.drawLines(this.c(n, this.j), this.O);
            canvas.drawLines(this.c(n3, this.j), this.O);
        }
    }

    public int f() {
        return this.A;
    }

    public final void f(Canvas canvas) {
        Path path = new Path();
        int n = this.A + this.B - this.h;
        this.a(path);
        int n2 = this.A;
        int n3 = this.j;
        boolean bl = true;
        this.a(path, n2, true, n3);
        this.a(path, n);
        n2 = this.m;
        boolean bl2 = this.d == 10;
        this.a(path, n2 + n, bl2, 0);
        canvas.drawPath(path, this.f);
        if (this.K) {
            canvas.drawLines(this.b(0, this.A), this.N);
            canvas.drawLines(this.a(this.A, true, this.j), this.N);
            canvas.drawLines(this.a(this.A, n), this.N);
            canvas.drawLines(this.b(n, this.m + n), this.N);
            n2 = this.m;
            bl2 = this.d == 10 ? bl : false;
            canvas.drawLines(this.a(n2 + n, bl2, 0), this.N);
        }
        if (this.L) {
            canvas.drawLines(this.a(this.m + n), this.O);
            canvas.drawLines(this.c(n, this.j), this.O);
        }
    }

    public int g() {
        return this.A + this.B + this.n - this.h;
    }

    public final void g(Canvas canvas) {
        int n;
        float f;
        Path path = new Path();
        int n2 = this.A;
        int n3 = n2 / 2;
        path.moveTo((float)n3, (float)n2);
        n2 = this.A;
        path.arcTo(new RectF(0.0f, 0.0f, (float)n2, (float)n2), 90.0f, 180.0f);
        path.lineTo((float)(this.z - n3), 0.0f);
        n3 = this.z;
        n2 = this.A;
        path.arcTo(new RectF((float)(n3 - n2), 0.0f, (float)n3, (float)n2), 270.0f, 180.0f);
        canvas.drawPath(path, this.f);
        if (this.K) {
            n2 = this.z;
            n3 = this.A;
            f = n2 - n3;
            n = this.P;
            canvas.drawArc(new RectF(f, 0.0f, (float)(n2 - n / 2), (float)(n3 - n / 2)), 330.0f, 120.0f, false, this.N);
            canvas.drawLines(this.getNumberBottomShadows(), this.N);
            n2 = this.P;
            f = n2 / 2 + 0;
            n3 = this.A;
            canvas.drawArc(new RectF(f, 0.0f, (float)n3, (float)(n3 - n2 / 2)), 90.0f, 30.0f, false, this.N);
        }
        if (this.L) {
            n3 = this.P;
            f = n3 / 2 + 0;
            float f2 = n3 / 2 + 0;
            n3 = this.A;
            canvas.drawArc(new RectF(f, f2, (float)n3, (float)n3), 150.0f, 120.0f, false, this.O);
            canvas.drawLines(this.getNumberTopReflections(), this.O);
            n2 = this.z;
            n3 = this.A;
            f = n2 - n3;
            n = this.P;
            canvas.drawArc(new RectF(f, (float)(n / 2 + 0), (float)(n2 - n / 2), (float)n3), 270.0f, 30.0f, false, this.O);
        }
    }

    public Gx getClassInfo() {
        if (this.S == null) {
            this.a();
        }
        return this.S;
    }

    public int getTopH() {
        return this.A;
    }

    public int getTotalHeight() {
        int n;
        block6: {
            int n2;
            block5: {
                int n3;
                n = n2 = this.A;
                if (this.b()) {
                    n = n2 + (this.n + this.B - this.h);
                }
                n2 = n;
                if (this.c()) {
                    n2 = n + (this.m + this.C - this.h);
                }
                if ((n3 = this.d) == 4 || n3 == 7 || n3 == 10) break block5;
                n = n2;
                if (n3 != 12) break block6;
            }
            n = n2 + this.h;
        }
        return n;
    }

    public int getTotalWidth() {
        return this.z;
    }

    public int getW() {
        return this.z;
    }

    public final void h(Canvas canvas) {
        canvas.drawRect(new Rect(0, 0, this.z, this.A), this.f);
        if (this.K) {
            canvas.drawLines(this.getRectShadows(), this.N);
        }
        if (this.L) {
            canvas.drawLines(this.getRectReflections(), this.O);
        }
    }

    public void onDraw(Canvas canvas) {
        this.f.setColor(this.e);
        switch (this.d) {
            default: {
                break;
            }
            case 12: {
                this.e(canvas);
                break;
            }
            case 10: 
            case 11: {
                this.f(canvas);
                break;
            }
            case 9: {
                this.c(canvas);
                break;
            }
            case 7: {
                this.d(canvas);
                break;
            }
            case 4: 
            case 5: {
                this.b(canvas);
                break;
            }
            case 3: {
                this.g(canvas);
                break;
            }
            case 2: {
                this.a(canvas);
                break;
            }
            case 1: {
                this.h(canvas);
            }
        }
        super.onDraw(canvas);
    }

    public void onMeasure(int n, int n2) {
        super.onMeasure(View.MeasureSpec.makeMeasureSpec((int)this.getTotalWidth(), (int)0x40000000), View.MeasureSpec.makeMeasureSpec((int)this.getTotalHeight(), (int)0x40000000));
    }

    public void setSubstack1Height(int n) {
        if ((n = Math.max(n, this.i)) != this.B) {
            this.B = n;
        }
    }

    public void setSubstack2Height(int n) {
        if ((n = Math.max(n, this.i)) != this.C) {
            this.C = n;
        }
    }
}

