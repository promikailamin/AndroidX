/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.Gx
 *  pro.androidx.core.Rs
 *  pro.androidx.core.Ss
 *  pro.androidx.core.Ts
 *  pro.androidx.core.mq
 *  pro.androidx.core.wB
 *  android.content.Context
 *  android.graphics.Point
 *  android.view.View
 *  android.widget.RelativeLayout
 *  com.besome.sketch.beans.BlockBean
 */
package com.besome.sketch.editor.logic;

import pro.androidx.core.Gx;
import pro.androidx.core.Rs;
import pro.androidx.core.Ss;
import pro.androidx.core.Ts;
import pro.androidx.core.mq;
import pro.androidx.core.wB;
import android.content.Context;
import android.graphics.Point;
import android.view.View;
import android.widget.RelativeLayout;
import com.besome.sketch.beans.BlockBean;
import java.util.ArrayList;

public class BlockPane
extends RelativeLayout {
    public Context a;
    public int[] b = new int[2];
    public Ts c;
    public Rs d;
    public ArrayList<Object[]> e = new ArrayList();
    public Object[] f = null;
    public int g = 10;
    public float h = wB.a((Context)this.getContext(), (float)1.0f);

    public BlockPane(Context context) {
        super(context);
        this.a(context);
    }

    public Rs a(int n) {
        return (Rs)this.findViewWithTag(n);
    }

    public Rs a(Rs rs, int n, int n2) {
        this.getLocationOnScreen(this.b);
        Rs rs2 = rs;
        if (rs.getBlockType() == 1) {
            rs2 = this.getContext();
            int n3 = this.g;
            this.g = n3 + 1;
            rs2 = new Rs((Context)rs2, n3, rs.T, rs.b, rs.c, rs.U);
        }
        rs2.pa = this;
        this.addView((View)rs2);
        rs2.setX((float)(n - this.b[0] - this.getPaddingLeft()));
        rs2.setY((float)(n2 - this.b[1] - this.getPaddingTop()));
        return rs2;
    }

    public Rs a(Rs rs, int n, int n2, boolean bl) {
        Rs rs2;
        if (!bl) {
            rs2 = this.a(rs, n, n2);
        } else {
            rs.setX((float)(n - this.b[0] - this.getPaddingLeft()));
            rs.setY((float)(n2 - this.b[1] - this.getPaddingTop()));
            rs2 = rs;
        }
        Object[] objectArray = this.f;
        if (objectArray == null) {
            rs2.p().k();
            this.b();
            return rs2;
        }
        if (rs.fa) {
            ((Ts)objectArray[1]).E.a((Ts)objectArray[1], rs2);
        } else {
            rs = (Rs)objectArray[1];
            n = (Integer)objectArray[2];
            if (n != 0) {
                if (n != 1) {
                    if (n != 2) {
                        if (n != 3) {
                            if (n == 4) {
                                rs.d(rs2);
                            }
                        } else {
                            rs.f(rs2);
                        }
                    } else {
                        rs.e(rs2);
                    }
                } else {
                    rs.c(rs2);
                }
            } else {
                rs.b(rs2);
            }
        }
        rs2.p().k();
        this.b();
        return rs2;
    }

    public Rs a(String string) {
        return (Rs)this.findViewWithTag(Integer.valueOf(string));
    }

    public final void a() {
        if (this.c == null) {
            this.c = new Ts(this.a, " ", true);
        }
        this.c.a(10.0f, 10.0f, false);
        this.addView((View)this.c);
        this.d();
    }

    public void a(Rs rs) {
        boolean bl = rs.h().ga;
        boolean bl2 = rs.b() && -1 == rs.ia;
        boolean bl3 = rs.fa;
        this.a(rs.getTag().toString(), bl, bl2, bl3, rs.getHeight(), rs.f());
        this.f = null;
    }

    public void a(Rs rs, int n) {
        while (rs != null) {
            int n2;
            rs.setVisibility(n);
            for (View view : rs.V) {
                if (!(view instanceof Rs)) continue;
                this.a((Rs)view, n);
            }
            if (rs.b() && (n2 = rs.ia) != -1) {
                this.a((Rs)this.findViewWithTag(n2), n);
            }
            if (rs.c() && (n2 = rs.ja) != -1) {
                this.a((Rs)this.findViewWithTag(n2), n);
            }
            if ((n2 = rs.ha) == -1) break;
            rs = (Rs)this.findViewWithTag(n2);
        }
    }

    public final void a(Rs rs, String string) {
        while (rs != null) {
            int n;
            if (!rs.ea) {
                for (n = 0; n < rs.V.size(); ++n) {
                    View view = (View)rs.V.get(n);
                    boolean bl = view instanceof Rs;
                    if (!bl && !(view instanceof Ss) || bl && view.getTag().toString().equals(string)) continue;
                    int[] nArray = new int[2];
                    view.getLocationOnScreen(nArray);
                    this.a(nArray, view, 0);
                    if (!bl) continue;
                    this.a((Rs)view, string);
                }
            }
            if ((n = rs.ia) != -1) {
                this.a((Rs)this.findViewWithTag(n), string);
            }
            if ((n = rs.ja) != -1) {
                this.a((Rs)this.findViewWithTag(n), string);
            }
            if ((n = rs.ha) == -1) break;
            rs = (Rs)this.findViewWithTag(n);
        }
    }

    public void a(Rs rs, ArrayList<BlockBean> blocks) {
        if (blocks.size() <= 0) {
            this.a(rs);
            return;
        }
        BlockBean first = blocks.get(0);
        BlockBean last = blocks.get(blocks.size() - 1);
        boolean isValueBlock;
        switch (first.type) {
            case "b":
            case "s":
            case "d":
            case "v":
            case "p":
            case "l":
            case "a":
                isValueBlock = true;
                break;
            default:
                isValueBlock = false;
                break;
        }
        boolean isFinal = last.type.equals("f");
        boolean isEmptyCBlock = (first.type.equals("c") || first.type.equals("e")) && first.subStack1 <= 0;
        this.a(first.id, isFinal, isEmptyCBlock, isValueBlock, rs.getHeight(), rs.f());
        this.f = null;
    }

    public final void a(Rs rs, boolean bl) {
        while (rs.getVisibility() != 8) {
            int n;
            int[] nArray;
            if (!(rs.ga || bl && -1 != rs.ha)) {
                nArray = new int[2];
                rs.getLocationOnScreen(nArray);
                nArray[1] = nArray[1] + rs.d();
                this.a(nArray, (View)rs, 0);
            }
            if (rs.b() && (!bl || rs.ia == -1)) {
                nArray = new int[2];
                rs.getLocationOnScreen(nArray);
                nArray[0] = nArray[0] + rs.j;
                nArray[1] = nArray[1] + rs.f();
                this.a(nArray, (View)rs, 2);
            }
            if (rs.c() && (!bl || rs.ja == -1)) {
                nArray = new int[2];
                rs.getLocationOnScreen(nArray);
                nArray[0] = nArray[0] + rs.j;
                nArray[1] = nArray[1] + rs.g();
                this.a(nArray, (View)rs, 3);
            }
            if ((n = rs.ia) != -1) {
                this.a((Rs)this.findViewWithTag(n), bl);
            }
            if ((n = rs.ja) != -1) {
                this.a((Rs)this.findViewWithTag(n), bl);
            }
            if ((n = rs.ha) == -1) break;
            rs = (Rs)this.findViewWithTag(n);
        }
    }

    public final void a(Context context) {
        this.a = context;
        this.a();
    }

    public void a(BlockBean blockBean, boolean bl) {
        String string = blockBean.id;
        if (string != null && !string.equals("") && !blockBean.id.equals("0")) {
            blockBean = (Rs)this.findViewWithTag(Integer.valueOf(blockBean.id));
            if (blockBean == null) {
                return;
            }
            string = blockBean.E;
            if (blockBean != string) {
                this.c((Rs)blockBean);
                this.removeView((View)blockBean);
            } else {
                this.removeView((View)blockBean);
            }
            if (bl && string != null) {
                string.p().k();
            }
        }
    }

    public void a(String string, String string2) {
        this.d = new Rs(this.getContext(), 0, string, "h", string2);
        string = this.d;
        ((Rs)string).pa = this;
        this.addView((View)string);
        float f = wB.a((Context)this.getContext(), (float)1.0f);
        string = this.d;
        string.setX(f *= 8.0f);
        this.d.setY(f);
    }

    public void a(String string, boolean bl, boolean bl2, boolean bl3, int n, int n2) {
        this.e = new ArrayList();
        int n3 = (int)(this.h * 3.0f);
        for (int i = 0; i < this.getChildCount(); ++i) {
            int[] nArray;
            View view = this.getChildAt(i);
            if (!(view instanceof Rs) || (view = (Rs)view).getVisibility() == 8 || view.E != null) continue;
            if (bl3) {
                this.a((Rs)view, string);
                continue;
            }
            if (view.fa) continue;
            boolean bl4 = true;
            if (!bl && !view.ea) {
                nArray = new int[2];
                view.getLocationOnScreen(nArray);
                nArray[1] = nArray[1] - (n - n3);
                this.a(nArray, view, 1);
            }
            if (bl2 && !view.ea) {
                nArray = new int[2];
                view.getLocationOnScreen(nArray);
                nArray[0] = nArray[0] - view.j;
                nArray[1] = nArray[1] - (n2 - n3);
                this.a(nArray, view, 4);
            }
            if (!bl || bl2) {
                bl4 = false;
            }
            this.a((Rs)view, bl4);
        }
    }

    public final void a(int[] nArray, View view, int n) {
        this.e.add(new Object[]{nArray, view, n});
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public final boolean a(Rs rs, View view) {
        if (!rs.fa) {
            return true;
        }
        if (!(view instanceof Ts)) return false;
        if (((Ts)view).c.equals("!")) {
            return true;
        }
        if ((rs = rs.getClassInfo()) == null) {
            return false;
        }
        Gx gx = ((Ts)view).getClassInfo();
        if (gx == null) {
            return false;
        }
        if (rs.a(gx)) {
            return true;
        }
        if (!(view instanceof Rs)) return false;
        if (!rs.a(mq.b((String)((Rs)view).ra))) return false;
        return true;
    }

    public void b() {
        int n = this.getChildCount();
        int n2 = this.getLayoutParams().width;
        int n3 = this.getLayoutParams().width;
        for (int i = 0; i < n; ++i) {
            View view = this.getChildAt(i);
            int n4 = n2;
            int n5 = n3;
            if (view instanceof Rs) {
                float f = view.getX();
                Rs rs = (Rs)view;
                n4 = Math.max((int)(f + (float)rs.getWidthSum()) + 150, n2);
                n5 = Math.max((int)(view.getY() + (float)rs.getHeightSum()) + 150, n3);
            }
            n2 = n4;
            n3 = n5;
        }
        this.getLayoutParams().width = n2;
        this.getLayoutParams().height = n3;
    }

    public void b(Rs object) {
        this.c((Rs)object);
        object = object.getAllChildren().iterator();
        while (object.hasNext()) {
            this.removeView((View)((Rs)object.next()));
        }
    }

    public boolean b(String string) {
        int n = this.getChildCount();
        block33: for (int i = 0; i < n; ++i) {
            int n2;
            BlockBean blockBean;
            block34: {
                Object object = this.getChildAt(i);
                if (!(object instanceof Rs)) continue;
                blockBean = ((Rs)object).getBean();
                object = blockBean.opCode;
                switch (((String)object).hashCode()) {
                    default: {
                        break;
                    }
                    case 2090189010: {
                        if (!((String)object).equals("addListStr")) break;
                        n2 = 8;
                        break block34;
                    }
                    case 2090182653: {
                        if (!((String)object).equals("addListMap")) break;
                        n2 = 20;
                        break block34;
                    }
                    case 2090179216: {
                        if (!((String)object).equals("addListInt")) break;
                        n2 = 7;
                        break block34;
                    }
                    case 1764351209: {
                        if (!((String)object).equals("deleteList")) break;
                        n2 = 13;
                        break block34;
                    }
                    case 1252547704: {
                        if (!((String)object).equals("listMapToStr")) break;
                        n2 = 6;
                        break block34;
                    }
                    case 1160674468: {
                        if (!((String)object).equals("lengthList")) break;
                        n2 = 1;
                        break block34;
                    }
                    case 762292097: {
                        if (!((String)object).equals("indexListStr")) break;
                        n2 = 12;
                        break block34;
                    }
                    case 762282303: {
                        if (!((String)object).equals("indexListInt")) break;
                        n2 = 11;
                        break block34;
                    }
                    case 389111867: {
                        if (!((String)object).equals("spnSetData")) break;
                        n2 = 14;
                        break block34;
                    }
                    case 134874756: {
                        if (!((String)object).equals("listSetCustomViewData")) break;
                        n2 = 16;
                        break block34;
                    }
                    case -96303809: {
                        if (!((String)object).equals("containListStr")) break;
                        n2 = 3;
                        break block34;
                    }
                    case -96310166: {
                        if (!((String)object).equals("containListMap")) break;
                        n2 = 4;
                        break block34;
                    }
                    case -96313603: {
                        if (!((String)object).equals("containListInt")) break;
                        n2 = 2;
                        break block34;
                    }
                    case -329552966: {
                        if (!((String)object).equals("insertListStr")) break;
                        n2 = 19;
                        break block34;
                    }
                    case -329559323: {
                        if (!((String)object).equals("insertListMap")) break;
                        n2 = 22;
                        break block34;
                    }
                    case -329562760: {
                        if (!((String)object).equals("insertListInt")) break;
                        n2 = 18;
                        break block34;
                    }
                    case -733318734: {
                        if (!((String)object).equals("strToListMap")) break;
                        n2 = 17;
                        break block34;
                    }
                    case -1139353316: {
                        if (!((String)object).equals("setListMap")) break;
                        n2 = 23;
                        break block34;
                    }
                    case -1249347599: {
                        if (!((String)object).equals("getVar")) break;
                        n2 = 0;
                        break block34;
                    }
                    case -1271141237: {
                        if (!((String)object).equals("clearList")) break;
                        n2 = 5;
                        break block34;
                    }
                    case -1384851894: {
                        if (!((String)object).equals("getAtListStr")) break;
                        n2 = 10;
                        break block34;
                    }
                    case -1384858251: {
                        if (!((String)object).equals("getAtListMap")) break;
                        n2 = 21;
                        break block34;
                    }
                    case -1384861688: {
                        if (!((String)object).equals("getAtListInt")) break;
                        n2 = 9;
                        break block34;
                    }
                    case -1998407506: {
                        if (!((String)object).equals("listSetData")) break;
                        n2 = 15;
                        break block34;
                    }
                }
                n2 = -1;
            }
            switch (n2) {
                default: {
                    continue block33;
                }
                case 22: 
                case 23: {
                    if (!((String)blockBean.parameters.get(3)).equals(string)) continue block33;
                    return true;
                }
                case 18: 
                case 19: 
                case 20: 
                case 21: {
                    if (!((String)blockBean.parameters.get(2)).equals(string)) continue block33;
                    return true;
                }
                case 7: 
                case 8: 
                case 9: 
                case 10: 
                case 11: 
                case 12: 
                case 13: 
                case 14: 
                case 15: 
                case 16: 
                case 17: {
                    if (!((String)blockBean.parameters.get(1)).equals(string)) continue block33;
                    return true;
                }
                case 1: 
                case 2: 
                case 3: 
                case 4: 
                case 5: 
                case 6: {
                    if (!((String)blockBean.parameters.get(0)).equals(string)) continue block33;
                    return true;
                }
                case 0: {
                    if (!blockBean.spec.equals(string)) continue block33;
                    return true;
                }
            }
        }
        return false;
    }

    public Object[] b(Rs rs, int n, int n2) {
        int n3 = rs.fa ? 40 : 60;
        int n4 = 100000;
        Object object = null;
        Point point = new Point(n, n2);
        n2 = n4;
        for (n = 0; n < this.e.size(); ++n) {
            Object[] objectArray = this.e.get(n);
            Object object2 = (int[])objectArray[0];
            object2 = new Point(point.x - object2[0], point.y - object2[1]);
            int n5 = Math.abs(object2.x / 2) + Math.abs(object2.y);
            n4 = n2;
            object2 = object;
            if (n5 < n2) {
                n4 = n2;
                object2 = object;
                if (n5 < n3) {
                    n4 = n2;
                    object2 = object;
                    if (this.a(rs, (View)objectArray[1])) {
                        object2 = objectArray;
                        n4 = n5;
                    }
                }
            }
            n2 = n4;
            object = object2;
        }
        return object;
    }

    public void c() {
        this.d();
        this.e = new ArrayList();
        this.f = null;
    }

    public void c(Rs rs) {
        Rs rs2 = rs.E;
        if (rs2 == null) {
            return;
        }
        if (rs2 != null) {
            rs2.g(rs);
            rs.E = null;
        }
    }

    public void c(Rs rs, int n, int n2) {
        Object object;
        View view;
        this.getLocationOnScreen(this.b);
        this.f = this.b(rs, n, n2);
        boolean bl = rs.b();
        boolean bl2 = true;
        if (bl && -1 == rs.ia && (view = this.f) != null) {
            object = (Rs)view[1];
            n = (Integer)view[2];
            if (n != 0) {
                if (n != 2) {
                    if (n == 3) {
                        object = (Rs)this.findViewWithTag(object.ja);
                    }
                } else {
                    object = (Rs)this.findViewWithTag(object.ia);
                }
            } else {
                object = (Rs)this.findViewWithTag(object.ha);
            }
        }
        if ((view = this.f) != null) {
            object = (int[])view[0];
            view = (View)view[1];
            this.c.setX((float)(object[0] - this.b[0]));
            this.c.setY((float)(object[1] - this.b[1]));
            this.c.bringToFront();
            this.c.setVisibility(0);
            if (rs.fa) {
                if (view instanceof Rs) {
                    this.c.a((Ts)((Rs)view), true, false, 0);
                }
                if (view instanceof Ss) {
                    this.c.a((Ts)((Ss)view), true, false, 0);
                }
            } else {
                n2 = (Integer)this.f[2];
                n = n2 == 4 ? ((Rs)view).getHeightSum() : 0;
                if (n2 == 1 || n2 == 4) {
                    bl2 = false;
                }
                this.c.a((Ts)rs, false, bl2, n);
            }
        } else {
            this.d();
        }
    }

    public boolean c(String string) {
        int n = this.getChildCount();
        block28: for (int i = 0; i < n; ++i) {
            int n2;
            View view;
            block29: {
                view = this.getChildAt(i);
                if (!(view instanceof Rs)) continue;
                view = ((Rs)view).getBean();
                String string2 = view.opCode;
                switch (string2.hashCode()) {
                    default: {
                        break;
                    }
                    case 2090182653: {
                        if (!string2.equals("addListMap")) break;
                        n2 = 15;
                        break block29;
                    }
                    case 1775620400: {
                        if (!string2.equals("strToMap")) break;
                        n2 = 18;
                        break block29;
                    }
                    case 1431171391: {
                        if (!string2.equals("mapRemoveKey")) break;
                        n2 = 10;
                        break block29;
                    }
                    case 845089750: {
                        if (!string2.equals("setVarString")) break;
                        n2 = 3;
                        break block29;
                    }
                    case 836692861: {
                        if (!string2.equals("mapSize")) break;
                        n2 = 11;
                        break block29;
                    }
                    case 754442829: {
                        if (!string2.equals("increaseInt")) break;
                        n2 = 4;
                        break block29;
                    }
                    case 747168008: {
                        if (!string2.equals("mapCreateNew")) break;
                        n2 = 6;
                        break block29;
                    }
                    case 657721930: {
                        if (!string2.equals("setVarInt")) break;
                        n2 = 2;
                        break block29;
                    }
                    case 463560551: {
                        if (!string2.equals("mapContainKey")) break;
                        n2 = 9;
                        break block29;
                    }
                    case 442768763: {
                        if (!string2.equals("mapGetAllKeys")) break;
                        n2 = 14;
                        break block29;
                    }
                    case 168740282: {
                        if (!string2.equals("mapToStr")) break;
                        n2 = 17;
                        break block29;
                    }
                    case 152967761: {
                        if (!string2.equals("mapClear")) break;
                        n2 = 12;
                        break block29;
                    }
                    case -329559323: {
                        if (!string2.equals("insertListMap")) break;
                        n2 = 16;
                        break block29;
                    }
                    case -1081391085: {
                        if (!string2.equals("mapPut")) break;
                        n2 = 7;
                        break block29;
                    }
                    case -1081400230: {
                        if (!string2.equals("mapGet")) break;
                        n2 = 8;
                        break block29;
                    }
                    case -1249347599: {
                        if (!string2.equals("getVar")) break;
                        n2 = 0;
                        break block29;
                    }
                    case -1377080719: {
                        if (!string2.equals("decreaseInt")) break;
                        n2 = 5;
                        break block29;
                    }
                    case -1384858251: {
                        if (!string2.equals("getAtListMap")) break;
                        n2 = 19;
                        break block29;
                    }
                    case -1920517885: {
                        if (!string2.equals("setVarBoolean")) break;
                        n2 = 1;
                        break block29;
                    }
                    case -2120571577: {
                        if (!string2.equals("mapIsEmpty")) break;
                        n2 = 13;
                        break block29;
                    }
                }
                n2 = -1;
            }
            switch (n2) {
                default: {
                    continue block28;
                }
                case 19: {
                    if (!((String)view.parameters.get(2)).equals(string)) continue block28;
                    return true;
                }
                case 18: {
                    if (!((String)view.parameters.get(1)).equals(string)) continue block28;
                    return true;
                }
                case 1: 
                case 2: 
                case 3: 
                case 4: 
                case 5: 
                case 6: 
                case 7: 
                case 8: 
                case 9: 
                case 10: 
                case 11: 
                case 12: 
                case 13: 
                case 14: 
                case 15: 
                case 16: 
                case 17: {
                    if (!((String)view.parameters.get(0)).equals(string)) continue block28;
                    return true;
                }
                case 0: {
                    if (!view.spec.equals(string)) continue block28;
                    return true;
                }
            }
        }
        return false;
    }

    public void d() {
        this.c.setVisibility(8);
    }

    public int getAddTargetId() {
        int n;
        block6: {
            int n2;
            Object[] objectArray;
            block7: {
                objectArray = this.getNearestTarget();
                n = n2 = -1;
                if (objectArray == null) break block6;
                n = n2;
                if (objectArray[2] == null) break block6;
                int n3 = (Integer)objectArray[2];
                if (n3 == 0 || n3 == 2 || n3 == 3) break block7;
                n = n2;
                if (n3 != 5) break block6;
            }
            n = n2;
            if (objectArray[1] != null) {
                View view = (View)objectArray[1];
                n = n2;
                if (view instanceof Rs) {
                    Rs rs = (Rs)view;
                    n = rs.fa ? ((Integer)rs.E.getTag()).intValue() : ((Integer)((Rs)objectArray[1]).getTag()).intValue();
                }
                if (view instanceof Ss) {
                    n = (Integer)((Ss)view).E.getTag();
                }
            }
        }
        return n;
    }

    public ArrayList<BlockBean> getBlocks() {
        ArrayList<BlockBean> arrayList = new ArrayList<BlockBean>();
        Object object = (Rs)this.findViewWithTag(this.d.ha);
        if (object != null) {
            object = object.getAllChildren().iterator();
            while (object.hasNext()) {
                arrayList.add(((Rs)object.next()).getBean());
            }
        }
        return arrayList;
    }

    public Object[] getNearestTarget() {
        return this.f;
    }

    public Rs getRoot() {
        return this.d;
    }
}

