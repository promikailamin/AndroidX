/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.Gx
 *  pro.androidx.core.dC
 *  pro.androidx.core.gC
 *  pro.androidx.core.hC
 *  pro.androidx.core.jq
 *  pro.androidx.core.kC
 *  pro.androidx.core.oB
 *  pro.androidx.core.wq
 *  android.util.Pair
 *  com.besome.sketch.beans.BlockBean
 *  com.besome.sketch.beans.ComponentBean
 *  com.besome.sketch.beans.EventBean
 *  com.besome.sketch.beans.LayoutBean
 *  com.besome.sketch.beans.ProjectFileBean
 *  com.besome.sketch.beans.ProjectLibraryBean
 *  com.besome.sketch.beans.ViewBean
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package pro.androidx.core;

import pro.androidx.core.Gx;
import pro.androidx.core.gC;
import pro.androidx.core.hC;
import pro.androidx.core.jq;
import pro.androidx.core.kC;
import pro.androidx.core.oB;
import pro.androidx.core.wq;
import android.util.Pair;
import com.besome.sketch.beans.BlockBean;
import com.besome.sketch.beans.ComponentBean;
import com.besome.sketch.beans.EventBean;
import com.besome.sketch.beans.LayoutBean;
import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ProjectLibraryBean;
import com.besome.sketch.beans.ViewBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class eC {
    public String a;
    public oB b;
    public HashMap<String, ArrayList<ViewBean>> c;
    public HashMap<String, HashMap<String, ArrayList<BlockBean>>> d;
    public HashMap<String, ArrayList<Pair<Integer, String>>> e;
    public HashMap<String, ArrayList<Pair<Integer, String>>> f;
    public HashMap<String, ArrayList<Pair<String, String>>> g;
    public HashMap<String, ArrayList<ComponentBean>> h;
    public HashMap<String, ArrayList<EventBean>> i;
    public HashMap<String, ViewBean> j;
    public Gson k;
    public jq l;

    public eC(String string) {
        this.b();
        this.a = string;
        this.b = new oB();
        this.k = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        this.l = new jq();
    }

    public static ArrayList<ViewBean> a(ArrayList<ViewBean> arrayList) {
        int n;
        ArrayList<ViewBean> arrayList2 = new ArrayList<ViewBean>();
        for (ViewBean viewBean : arrayList) {
            if (!viewBean.parent.equals("root")) continue;
            arrayList2.add(viewBean);
        }
        int n2 = arrayList2.size();
        for (n = 0; n < n2 - 1; ++n) {
            int n3 = 0;
            while (n3 < n2 - n - 1) {
                int n4 = arrayList2.get((int)n3).index;
                int n5 = n3 + 1;
                if (n4 > arrayList2.get((int)n5).index) {
                    ViewBean viewBean = arrayList2.get(n3);
                    arrayList2.set(n3, arrayList2.get(n5));
                    arrayList2.set(n5, viewBean);
                }
                n3 = n5;
            }
        }
        for (ViewBean viewBean : arrayList) {
            n = viewBean.type;
            if (n != 2 && n != 1 && n != 36 && n != 37 && n != 38 && n != 39 && n != 40 && n != 0 && n != 12 || !viewBean.parent.equals("root")) continue;
            arrayList2.addAll(eC.a(arrayList, viewBean));
        }
        return arrayList2;
    }

    public static ArrayList<ViewBean> a(ArrayList<ViewBean> arrayList, ViewBean viewBean) {
        int n;
        ArrayList<ViewBean> arrayList2 = new ArrayList<ViewBean>();
        for (ViewBean viewBean2 : arrayList) {
            if (!viewBean2.parent.equals(viewBean.id)) continue;
            arrayList2.add(viewBean2);
        }
        int n2 = arrayList2.size();
        for (n = 0; n < n2 - 1; ++n) {
            int n3 = 0;
            while (n3 < n2 - n - 1) {
                int n4 = arrayList2.get((int)n3).index;
                int n5 = n3 + 1;
                if (n4 > arrayList2.get((int)n5).index) {
                    ViewBean viewBean3 = arrayList2.get(n3);
                    arrayList2.set(n3, arrayList2.get(n5));
                    arrayList2.set(n5, viewBean3);
                }
                n3 = n5;
            }
        }
        for (ViewBean viewBean2 : arrayList) {
            if (!viewBean2.parent.equals(viewBean.id) || (n = viewBean2.type) != 0 && n != 2 && n != 1 && n != 36 && n != 37 && n != 38 && n != 39 && n != 40 && n != 12) continue;
            arrayList2.addAll(eC.a(arrayList, viewBean2));
        }
        return arrayList2;
    }

    public ComponentBean a(String string, int n) {
        if (!this.h.containsKey(string)) {
            return null;
        }
        return this.h.get(string).get(n);
    }

    public ArrayList<String> a(ProjectFileBean object) {
        Iterator<ComponentBean> iterator = object.getXmlName();
        String string = object.getJavaName();
        object = new ArrayList();
        Iterator<Object> iterator2 = this.k(string).iterator();
        while (iterator2.hasNext()) {
            ((ArrayList)object).add(iterator2.next().second);
        }
        iterator2 = this.j(string).iterator();
        while (iterator2.hasNext()) {
            ((ArrayList)object).add(iterator2.next().second);
        }
        iterator2 = this.i(string).iterator();
        while (iterator2.hasNext()) {
            ((ArrayList)object).add(((Pair)iterator2.next()).first);
        }
        iterator = this.d((String)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ((ArrayList)object).add(((ViewBean)iterator.next()).id);
        }
        iterator = this.e(string).iterator();
        while (iterator.hasNext()) {
            ((ArrayList)object).add(iterator.next().componentId);
        }
        return object;
    }

    /*
     * WARNING - void declaration
     */
    public ArrayList<EventBean> a(String string2, ComponentBean componentBean) {
        if (!this.i.containsKey(string2)) {
            return new ArrayList<EventBean>();
        }
        ArrayList<EventBean> arrayList = new ArrayList<EventBean>();
        for (EventBean eventBean : this.i.get(string2)) {
            void var2_4;
            if (eventBean.targetType != var2_4.type || !eventBean.targetId.equals(var2_4.componentId)) continue;
            arrayList.add(eventBean);
        }
        return arrayList;
    }

    public ArrayList<BlockBean> a(String object, String string) {
        if (!this.d.containsKey(object)) {
            return new ArrayList<BlockBean>();
        }
        if ((object = (Map)this.d.get(object)) == null) {
            return new ArrayList<BlockBean>();
        }
        if (!object.containsKey(string)) {
            return new ArrayList<BlockBean>();
        }
        return (ArrayList)object.get(string);
    }

    public void a() {
        String string = wq.a((String)this.a);
        CharSequence charSequence = new StringBuilder();
        ((StringBuilder)charSequence).append(string);
        ((StringBuilder)charSequence).append(File.separator);
        ((StringBuilder)charSequence).append("view");
        charSequence = ((StringBuilder)charSequence).toString();
        this.b.c((String)charSequence);
        charSequence = new StringBuilder();
        ((StringBuilder)charSequence).append(string);
        ((StringBuilder)charSequence).append(File.separator);
        ((StringBuilder)charSequence).append("logic");
        string = ((StringBuilder)charSequence).toString();
        this.b.c(string);
    }

    public void a(hC object) {
        Iterator<Map.Entry<String, ArrayList<BlockBean>>> iterator;
        Object object22;
        Object object322;
        for (Object object322 : object.b()) {
            if (!object322.hasActivityOption(8)) {
                this.b((ProjectFileBean)object322);
            }
            if (object322.hasActivityOption(4)) continue;
            this.l(object322.getJavaName());
        }
        Object object4 = new ArrayList();
        for (Map.Entry entry : this.c.entrySet()) {
            object22 = (String)entry.getKey();
            if (!object.d((String)object22)) {
                ((ArrayList)object4).add(object22);
                continue;
            }
            for (Object object22 : (ArrayList)entry.getValue()) {
                if (((ViewBean)object22).type != 9 && ((ViewBean)object22).type != 10 && ((ViewBean)object22).type != 25 && ((ViewBean)object22).type != 48 && ((ViewBean)object22).type != 31 || (iterator = ((ViewBean)object22).customView) == null || ((String)((Object)iterator)).length() <= 0 || ((ViewBean)object22).customView.equals("none")) continue;
                iterator = object.c().iterator();
                boolean bl = false;
                while (iterator.hasNext()) {
                    if (!((ProjectFileBean)iterator.next()).fileName.equals(((ViewBean)object22).customView)) continue;
                    bl = true;
                }
                if (bl) continue;
                ((ViewBean)object22).customView = "";
            }
        }
        object322 = ((ArrayList)object4).iterator();
        while (object322.hasNext()) {
            object4 = (String)object322.next();
            this.c.remove(object4);
        }
        object22 = new ArrayList();
        object4 = this.e.entrySet().iterator();
        while (object4.hasNext()) {
            object322 = object4.next().getKey();
            if (object.c((String)object322)) continue;
            ((ArrayList)object22).add(object322);
        }
        object4 = ((ArrayList)object22).iterator();
        while (object4.hasNext()) {
            object322 = (String)((Object)object4.next());
            this.e.remove(object322);
        }
        object322 = new ArrayList();
        object22 = this.f.entrySet().iterator();
        while (object22.hasNext()) {
            object4 = object22.next().getKey();
            if (object.c((String)object4)) continue;
            ((ArrayList)object322).add(object4);
        }
        object322 = ((ArrayList)object322).iterator();
        while (object322.hasNext()) {
            object4 = (String)object322.next();
            this.f.remove(object4);
        }
        object322 = new ArrayList();
        object4 = this.g.entrySet().iterator();
        while (object4.hasNext()) {
            object22 = object4.next().getKey();
            if (object.c((String)object22)) continue;
            ((ArrayList)object322).add(object22);
        }
        object322 = ((ArrayList)object322).iterator();
        while (object322.hasNext()) {
            object4 = (String)object322.next();
            this.g.remove(object4);
        }
        object4 = new ArrayList();
        object322 = this.h.entrySet().iterator();
        while (object322.hasNext()) {
            object22 = (String)((Map.Entry)object322.next()).getKey();
            if (object.c((String)object22)) continue;
            ((ArrayList)object4).add(object22);
        }
        object322 = ((ArrayList)object4).iterator();
        while (object322.hasNext()) {
            object4 = (String)object322.next();
            this.h.remove(object4);
        }
        object22 = new ArrayList<Iterator<Map.Entry<String, HashMap<String, ArrayList<BlockBean>>>>>();
        object322 = this.i.entrySet().iterator();
        while (object322.hasNext()) {
            object4 = (String)((Map.Entry)object322.next()).getKey();
            if (object.c((String)object4)) continue;
            ((ArrayList)object22).add(object4);
        }
        object4 = ((ArrayList)object22).iterator();
        while (object4.hasNext()) {
            object322 = (String)object4.next();
            this.i.remove(object322);
        }
        object322 = new ArrayList();
        for (Map.Entry<String, HashMap<String, ArrayList<BlockBean>>> entry : this.d.entrySet()) {
            object22 = entry.getKey();
            if (!object.c((String)object22)) {
                ((ArrayList)object322).add(object22);
                continue;
            }
            iterator = entry.getValue().entrySet().iterator();
            while (iterator.hasNext()) {
                block17: for (BlockBean blockBean : iterator.next().getValue()) {
                    if (!blockBean.opCode.equals("intentSetScreen")) continue;
                    object22 = object.b().iterator();
                    while (object22.hasNext()) {
                        if (!((ProjectFileBean)object22.next()).getActivityName().equals(blockBean.parameters.get(1))) continue;
                        continue block17;
                    }
                    blockBean.parameters.set(1, "");
                }
            }
        }
        object4 = ((ArrayList)object322).iterator();
        while (object4.hasNext()) {
            object = (String)((Object)object4.next());
            this.d.remove(object);
        }
    }

    public void a(kC object) {
        ArrayList arrayList = object.k();
        Iterator<Map.Entry<String, HashMap<String, ArrayList<BlockBean>>>> iterator = this.d.entrySet().iterator();
        while (iterator.hasNext()) {
            object = iterator.next().getValue().entrySet().iterator();
            while (object.hasNext()) {
                for (BlockBean blockBean : (ArrayList)((Map.Entry)object.next()).getValue()) {
                    if (!"setTypeface".equals(blockBean.opCode) || arrayList.indexOf(blockBean.parameters.get(1)) >= 0) continue;
                    blockBean.parameters.set(1, "default_font");
                }
            }
        }
    }

    public void a(ProjectFileBean object, ViewBean viewBean) {
        int n;
        if (!this.c.containsKey(object.getXmlName())) {
            return;
        }
        Object object2 = this.c.get(object.getXmlName());
        int n2 = ((ArrayList)object2).size();
        while ((n = n2 - 1) >= 0) {
            n2 = n;
            if (!((ArrayList)object2).get((int)n).id.equals(viewBean.id)) continue;
            ((ArrayList)object2).remove(n);
            break;
        }
        if ((n2 = ((ProjectFileBean)object).fileType) == 0) {
            this.m(object.getJavaName(), viewBean.id);
            this.a(object.getJavaName(), viewBean.getClassInfo(), viewBean.id, true);
        } else if (n2 == 1) {
            Object object3 = new ArrayList();
            for (Map.Entry object4 : this.c.entrySet()) {
                for (Object object5 : (ArrayList)object4.getValue()) {
                    if (object5.type != 9 && object5.type != 10 && object5.type != 25 && object5.type != 48 && object5.type != 31 || !object5.customView.equals(((ProjectFileBean)object).fileName)) continue;
                    CharSequence charSequence = new StringBuilder();
                    ((StringBuilder)charSequence).append(object5.id);
                    ((StringBuilder)charSequence).append("_");
                    ((StringBuilder)charSequence).append("onBindCustomView");
                    object5 = ((StringBuilder)charSequence).toString();
                    charSequence = (String)object4.getKey();
                    ((ArrayList)object3).add(new Pair((Object)ProjectFileBean.getJavaName((String)((String)charSequence).substring(0, ((String)charSequence).lastIndexOf(".xml"))), object5));
                }
            }
            object = ((ArrayList)object3).iterator();
            while (object.hasNext()) {
                int n3;
                ArrayList arrayList;
                Map map;
                object2 = (Pair)object.next();
                if (!this.d.containsKey(((Pair)object2).first) || !(map = (Map)this.d.get(((Pair)object2).first)).containsKey(((Pair)object2).second) || (arrayList = (ArrayList)map.get(((Pair)object2).second)) == null || arrayList.size() <= 0) continue;
                n2 = arrayList.size();
                block4: while ((n3 = n2 - 1) >= 0) {
                    object2 = (BlockBean)arrayList.get(n3);
                    object3 = object2.getClassInfo();
                    if (object3 != null && object3.b(viewBean.getClassInfo().a()) && ((BlockBean)object2).spec.equals(viewBean.id)) {
                        arrayList.remove(n3);
                        n2 = n3;
                        continue;
                    }
                    object3 = object2.getParamClassInfo();
                    n2 = n3;
                    if (object3 == null) continue;
                    n2 = n3;
                    if (((ArrayList)object3).size() <= 0) continue;
                    n = 0;
                    while (true) {
                        n2 = n3;
                        if (n >= ((ArrayList)object3).size()) continue block4;
                        Gx gx = (Gx)((ArrayList)object3).get(n);
                        if (gx != null && viewBean.getClassInfo().a(gx) && ((String)((BlockBean)object2).parameters.get(n)).equals(viewBean.id)) {
                            ((BlockBean)object2).parameters.set(n, "");
                        }
                        ++n;
                    }
                }
            }
        } else if (n2 == 2) {
            this.l(object.getDrawersJavaName(), viewBean.id);
        }
    }

    public void a(ProjectLibraryBean object) {
        if (((ProjectLibraryBean)object).useYn.equals("Y")) {
            return;
        }
        object = this.h.entrySet().iterator();
        while (object.hasNext()) {
            String string = (String)((Map.Entry)object.next()).getKey();
            this.g(string, 6);
            this.g(string, 12);
            this.g(string, 14);
        }
    }

    public void a(ProjectLibraryBean object4, hC object2) {
        if (((ProjectLibraryBean)object4).useYn.equals("Y")) {
            return;
        }
        for (Object object3 : object2.b()) {
            for (ViewBean viewBean : this.d(object3.getXmlName())) {
                if (viewBean.type != 17) continue;
                this.a((ProjectFileBean)object3, viewBean);
            }
        }
        for (Object object4 : object2.c()) {
            for (ViewBean viewBean : this.d(object4.getXmlName())) {
                if (viewBean.type != 17) continue;
                this.a((ProjectFileBean)object4, viewBean);
            }
        }
        object4 = this.h.entrySet().iterator();
        while (object4.hasNext()) {
            this.g((String)((Map.Entry)object4.next()).getKey(), 13);
        }
    }

    public void a(BufferedReader bufferedReader) {
        String string;
        Serializable serializable = this.e;
        if (serializable != null) {
            serializable.clear();
        }
        if ((serializable = this.f) != null) {
            serializable.clear();
        }
        if ((serializable = this.g) != null) {
            serializable.clear();
        }
        if ((serializable = this.h) != null) {
            serializable.clear();
        }
        if ((serializable = this.i) != null) {
            serializable.clear();
        }
        if ((serializable = this.d) != null) {
            serializable.clear();
        }
        Serializable serializable2 = new StringBuffer();
        String string2 = "";
        while ((string = bufferedReader.readLine()) != null) {
            if (string.length() <= 0) continue;
            if (string.charAt(0) == '@') {
                serializable = serializable2;
                if (string2.length() > 0) {
                    this.i(string2, serializable2.toString());
                    serializable = new StringBuffer();
                }
                string2 = string.substring(1);
                serializable2 = serializable;
                continue;
            }
            serializable2.append(string);
            serializable2.append("\n");
        }
        if (string2.length() > 0 && serializable2.length() > 0) {
            this.i(string2, serializable2.toString());
        }
    }

    public void a(String string) {
        if (this.j.containsKey(string)) {
            return;
        }
        ViewBean viewBean = new ViewBean("_fab", 16);
        LayoutBean layoutBean = viewBean.layout;
        layoutBean.marginLeft = 16;
        layoutBean.marginTop = 16;
        layoutBean.marginRight = 16;
        layoutBean.marginBottom = 16;
        layoutBean.layoutGravity = 85;
        this.j.put(string, viewBean);
    }

    public void a(String string, int n, int n2, String string2, String string3) {
        if (!this.i.containsKey(string)) {
            this.i.put(string, new ArrayList());
        }
        this.i.get(string).add(new EventBean(n, n2, string2, string3));
    }

    public void a(String string, int n, String string2) {
        if (!this.h.containsKey(string)) {
            this.h.put(string, new ArrayList());
        }
        this.h.get(string).add(new ComponentBean(n, string2));
    }

    public void a(String string, int n, String string2, String string3) {
        if (!this.h.containsKey(string)) {
            this.h.put(string, new ArrayList());
        }
        this.h.get(string).add(new ComponentBean(n, string2, string3));
    }

    public void a(String iterator, Gx gx, String string, boolean bl) {
        if (!this.d.containsKey(iterator)) {
            return;
        }
        if ((iterator = (Map)this.d.get(iterator)) == null) {
            return;
        }
        for (Map.Entry entry : iterator.entrySet()) {
            int n;
            ArrayList arrayList;
            if (bl && ((String)entry.getKey()).substring(((String)entry.getKey()).lastIndexOf("_") + 1).equals("onBindCustomView") || (arrayList = (ArrayList)entry.getValue()) == null || arrayList.size() <= 0) continue;
            int n2 = arrayList.size();
            block1: while ((n = n2 - 1) >= 0) {
                BlockBean blockBean = (BlockBean)arrayList.get(n);
                Object object = blockBean.getClassInfo();
                if (object != null && object.b(gx.a()) && blockBean.spec.equals(string)) {
                    arrayList.remove(n);
                    n2 = n;
                    continue;
                }
                object = blockBean.getParamClassInfo();
                n2 = n;
                if (object == null) continue;
                n2 = n;
                if (((ArrayList)object).size() <= 0) continue;
                int n3 = 0;
                while (true) {
                    n2 = n;
                    if (n3 >= ((ArrayList)object).size()) continue block1;
                    Gx gx2 = (Gx)((ArrayList)object).get(n3);
                    if (gx2 != null && gx.a(gx2) && ((String)blockBean.parameters.get(n3)).equals(string)) {
                        blockBean.parameters.set(n3, "");
                    }
                    ++n3;
                }
            }
        }
    }

    public void a(String string, EventBean eventBean) {
        if (!this.i.containsKey(string)) {
            this.i.put(string, new ArrayList());
        }
        this.i.get(string).add(eventBean);
    }

    public void a(String string, ViewBean viewBean) {
        if (!this.c.containsKey(string)) {
            this.c.put(string, new ArrayList());
        }
        this.c.get(string).add(viewBean);
    }

    public void a(String string, String string2, String string3) {
        string2 = new Pair((Object)string2, (Object)string3);
        if (!this.g.containsKey(string)) {
            this.g.put(string, new ArrayList());
        }
        this.g.get(string).add((Pair<String, String>)string2);
    }

    public void a(String string, String string2, ArrayList<BlockBean> arrayList) {
        if (!this.d.containsKey(string)) {
            this.d.put(string, new HashMap());
        }
        ((Map)this.d.get(string)).put(string2, arrayList);
    }

    /*
     * WARNING - void declaration
     */
    public final void a(StringBuffer stringBuffer) {
        HashMap<String, HashMap<String, ArrayList<BlockBean>>> hashMap;
        HashMap<String, ArrayList<EventBean>> hashMap2;
        HashMap<String, ArrayList<ComponentBean>> hashMap3;
        HashMap<String, ArrayList<Pair<String, String>>> hashMap4;
        HashMap<String, ArrayList<Pair<Integer, String>>> hashMap5;
        Object object;
        Object object2;
        HashMap<String, ArrayList<Pair<Integer, String>>> cloneable2 = this.e;
        if (cloneable2 != null && cloneable2.size() > 0) {
            for (Map.Entry<String, ArrayList<Pair<Integer, String>>> entry : this.e.entrySet()) {
                void var2_6;
                ArrayList<Pair<Integer, String>> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                object2 = arrayList.iterator();
                String string = "";
                while (object2.hasNext()) {
                    object = object2.next();
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append((String)var2_6);
                    stringBuilder.append(((Pair)object).first);
                    stringBuilder.append(":");
                    stringBuilder.append((String)((Pair)object).second);
                    stringBuilder.append("\n");
                    String string2 = stringBuilder.toString();
                }
                stringBuffer.append("@");
                object2 = new StringBuilder();
                ((StringBuilder)object2).append(entry.getKey());
                ((StringBuilder)object2).append("_");
                ((StringBuilder)object2).append("var");
                stringBuffer.append(((StringBuilder)object2).toString());
                stringBuffer.append("\n");
                stringBuffer.append((String)var2_6);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap5 = this.f) != null && hashMap5.size() > 0) {
            for (Map.Entry<String, ArrayList<Pair<Integer, String>>> entry : this.f.entrySet()) {
                void var2_12;
                ArrayList<Pair<Integer, String>> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                object2 = arrayList.iterator();
                String string = "";
                while (object2.hasNext()) {
                    Pair pair = (Pair)object2.next();
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)var2_12);
                    ((StringBuilder)object).append(pair.first);
                    ((StringBuilder)object).append(":");
                    ((StringBuilder)object).append((String)pair.second);
                    ((StringBuilder)object).append("\n");
                    String string3 = ((StringBuilder)object).toString();
                }
                stringBuffer.append("@");
                object2 = new StringBuilder();
                ((StringBuilder)object2).append(entry.getKey());
                ((StringBuilder)object2).append("_");
                ((StringBuilder)object2).append("list");
                stringBuffer.append(((StringBuilder)object2).toString());
                stringBuffer.append("\n");
                stringBuffer.append((String)var2_12);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap4 = this.g) != null && hashMap4.size() > 0) {
            for (Map.Entry<String, ArrayList<Pair<String, String>>> entry : this.g.entrySet()) {
                void var2_18;
                ArrayList<Pair<String, String>> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                object2 = arrayList.iterator();
                String string = "";
                while (object2.hasNext()) {
                    object = (Pair)object2.next();
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append((String)var2_18);
                    stringBuilder.append((String)((Pair)object).first);
                    stringBuilder.append(":");
                    stringBuilder.append((String)((Pair)object).second);
                    stringBuilder.append("\n");
                    String string4 = stringBuilder.toString();
                }
                stringBuffer.append("@");
                object2 = new StringBuilder();
                ((StringBuilder)object2).append(entry.getKey());
                ((StringBuilder)object2).append("_");
                ((StringBuilder)object2).append("func");
                stringBuffer.append(((StringBuilder)object2).toString());
                stringBuffer.append("\n");
                stringBuffer.append((String)var2_18);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap3 = this.h) != null && hashMap3.size() > 0) {
            for (Map.Entry<String, ArrayList<ComponentBean>> entry : this.h.entrySet()) {
                void var2_24;
                ArrayList<ComponentBean> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                object2 = arrayList.iterator();
                String string = "";
                while (object2.hasNext()) {
                    ComponentBean componentBean = (ComponentBean)object2.next();
                    componentBean.clearClassInfo();
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)var2_24);
                    ((StringBuilder)object).append(this.k.toJson((Object)componentBean));
                    ((StringBuilder)object).append("\n");
                    String string5 = ((StringBuilder)object).toString();
                }
                stringBuffer.append("@");
                object2 = new StringBuilder();
                ((StringBuilder)object2).append(entry.getKey());
                ((StringBuilder)object2).append("_");
                ((StringBuilder)object2).append("components");
                stringBuffer.append(((StringBuilder)object2).toString());
                stringBuffer.append("\n");
                stringBuffer.append((String)var2_24);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap2 = this.i) != null && hashMap2.size() > 0) {
            for (Map.Entry<String, ArrayList<EventBean>> entry : this.i.entrySet()) {
                void var2_30;
                ArrayList<EventBean> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                object2 = arrayList.iterator();
                String string = "";
                while (object2.hasNext()) {
                    EventBean eventBean = (EventBean)object2.next();
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)var2_30);
                    ((StringBuilder)object).append(this.k.toJson((Object)eventBean));
                    ((StringBuilder)object).append("\n");
                    String string6 = ((StringBuilder)object).toString();
                }
                stringBuffer.append("@");
                object2 = new StringBuilder();
                ((StringBuilder)object2).append(entry.getKey());
                ((StringBuilder)object2).append("_");
                ((StringBuilder)object2).append("events");
                stringBuffer.append(((StringBuilder)object2).toString());
                stringBuffer.append("\n");
                stringBuffer.append((String)var2_30);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap = this.d) != null && hashMap.size() > 0) {
            for (Map.Entry<String, HashMap<String, ArrayList<BlockBean>>> entry : this.d.entrySet()) {
                String string = entry.getKey();
                HashMap<String, ArrayList<BlockBean>> hashMap6 = entry.getValue();
                if (hashMap6 == null || hashMap6.size() <= 0) continue;
                for (Map.Entry entry2 : hashMap6.entrySet()) {
                    void var2_39;
                    ArrayList arrayList = (ArrayList)entry2.getValue();
                    if (arrayList == null || arrayList.size() <= 0) continue;
                    object = arrayList.iterator();
                    String string7 = "";
                    while (object.hasNext()) {
                        BlockBean blockBean = (BlockBean)object.next();
                        StringBuilder stringBuilder = new StringBuilder();
                        stringBuilder.append((String)var2_39);
                        stringBuilder.append(this.k.toJson((Object)blockBean));
                        stringBuilder.append("\n");
                        String string8 = stringBuilder.toString();
                    }
                    stringBuffer.append("@");
                    object = new StringBuilder();
                    ((StringBuilder)object).append(string);
                    ((StringBuilder)object).append("_");
                    ((StringBuilder)object).append((String)entry2.getKey());
                    stringBuffer.append(((StringBuilder)object).toString());
                    stringBuffer.append("\n");
                    stringBuffer.append((String)var2_39);
                    stringBuffer.append("\n");
                }
            }
        }
    }

    public String b(String object, String string) {
        if (!this.g.containsKey(object)) {
            return "";
        }
        if ((object = this.g.get(object)) == null) {
            return "";
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            object = (Pair)iterator.next();
            if (!((String)((Pair)object).first).equals(string)) continue;
            return (String)((Pair)object).second;
        }
        return "";
    }

    public ArrayList<String> b(String iterator, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.h.containsKey(iterator)) {
            return arrayList;
        }
        if ((iterator = this.h.get(iterator)) == null) {
            return arrayList;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ComponentBean componentBean = (ComponentBean)iterator.next();
            if (componentBean.type != n) continue;
            arrayList.add(componentBean.componentId);
        }
        return arrayList;
    }

    public ArrayList<ViewBean> b(String string, ViewBean viewBean) {
        ArrayList<ViewBean> arrayList = new ArrayList<ViewBean>();
        arrayList.add(viewBean);
        arrayList.addAll(eC.a(this.c.get(string), viewBean));
        return arrayList;
    }

    public HashMap<String, ArrayList<BlockBean>> b(String string) {
        if (!this.d.containsKey(string)) {
            return new HashMap<String, ArrayList<BlockBean>>();
        }
        return this.d.get(string);
    }

    public void b() {
        HashMap<String, Cloneable> hashMap = this.c;
        if (hashMap != null) {
            hashMap.clear();
        }
        if ((hashMap = this.d) != null) {
            hashMap.clear();
        }
        if ((hashMap = this.e) != null) {
            hashMap.clear();
        }
        if ((hashMap = this.f) != null) {
            hashMap.clear();
        }
        if ((hashMap = this.h) != null) {
            hashMap.clear();
        }
        if ((hashMap = this.i) != null) {
            hashMap.clear();
        }
        this.c = new HashMap();
        this.d = new HashMap();
        this.e = new HashMap();
        this.f = new HashMap();
        this.g = new HashMap();
        this.h = new HashMap();
        this.i = new HashMap();
        this.j = new HashMap();
    }

    public void b(kC object) {
        ViewBean viewBean;
        object = object.m();
        Iterator<Map.Entry<String, ArrayList<Object>>> iterator = this.c.entrySet().iterator();
        while (iterator.hasNext()) {
            for (ViewBean viewBean2 : iterator.next().getValue()) {
                if (((ArrayList)object).indexOf(viewBean2.layout.backgroundResource) < 0) {
                    viewBean2.layout.backgroundResource = null;
                }
                if (((ArrayList)object).indexOf(viewBean2.image.resName) >= 0) continue;
                viewBean2.image.resName = "default_image";
            }
        }
        iterator = this.j.entrySet().iterator();
        while (iterator.hasNext()) {
            viewBean = (ViewBean)iterator.next().getValue();
            if (((ArrayList)object).indexOf(viewBean.image.resName) >= 0) continue;
            viewBean.image.resName = "NONE";
        }
        viewBean = this.d.entrySet().iterator();
        while (viewBean.hasNext()) {
            Iterator iterator2 = ((HashMap)((Map.Entry)viewBean.next()).getValue()).entrySet().iterator();
            while (iterator2.hasNext()) {
                for (ViewBean viewBean2 : (ArrayList)iterator2.next().getValue()) {
                    if ("setImage".equals(viewBean2.opCode)) {
                        if (((ArrayList)object).indexOf(viewBean2.parameters.get(1)) >= 0) continue;
                        viewBean2.parameters.set(1, "default_image");
                        continue;
                    }
                    if (!"setBgResource".equals(viewBean2.opCode) || ((ArrayList)object).indexOf(viewBean2.parameters.get(1)) >= 0) continue;
                    viewBean2.parameters.set(1, "NONE");
                }
            }
        }
    }

    public void b(ProjectFileBean projectFileBean) {
        if (this.j.containsKey(projectFileBean.getXmlName())) {
            this.j.remove(projectFileBean.getXmlName());
        }
        this.m(projectFileBean.getJavaName(), "_fab");
    }

    public void b(ProjectLibraryBean projectLibraryBean22, hC hC22) {
        if (projectLibraryBean22.useYn.equals("Y")) {
            return;
        }
        for (ProjectLibraryBean projectLibraryBean22 : hC22.b()) {
            for (ViewBean viewBean : this.d(projectLibraryBean22.getXmlName())) {
                if (viewBean.type != 18) continue;
                this.a((ProjectFileBean)projectLibraryBean22, viewBean);
            }
        }
    }

    public void b(BufferedReader bufferedReader) {
        String string;
        HashMap<String, ArrayList<ViewBean>> hashMap = this.c;
        if (hashMap != null) {
            hashMap.clear();
        }
        if ((hashMap = this.j) != null) {
            hashMap.clear();
        }
        StringBuffer stringBuffer = new StringBuffer();
        hashMap = "";
        while ((string = bufferedReader.readLine()) != null) {
            if (string.length() <= 0) continue;
            if (string.charAt(0) == '@') {
                StringBuffer stringBuffer2 = stringBuffer;
                if (((String)((Object)hashMap)).length() > 0) {
                    this.j((String)((Object)hashMap), stringBuffer.toString());
                    stringBuffer2 = new StringBuffer();
                }
                hashMap = string.substring(1);
                stringBuffer = stringBuffer2;
                continue;
            }
            stringBuffer.append(string);
            stringBuffer.append("\n");
        }
        if (((String)((Object)hashMap)).length() > 0 && stringBuffer.length() > 0) {
            this.j((String)((Object)hashMap), stringBuffer.toString());
        }
    }

    public void b(String string, int n, String string2) {
        string2 = new Pair((Object)n, (Object)string2);
        if (!this.f.containsKey(string)) {
            this.f.put(string, new ArrayList());
        }
        this.f.get(string).add((Pair<Integer, String>)string2);
    }

    public void b(String string, ComponentBean componentBean) {
        if (!this.h.containsKey(string)) {
            return;
        }
        ArrayList<ComponentBean> arrayList = this.h.get(string);
        if (arrayList.indexOf(componentBean) < 0) {
            return;
        }
        arrayList.remove(componentBean);
        this.m(string, componentBean.componentId);
        this.a(string, componentBean.getClassInfo(), componentBean.componentId, false);
        this.l.x.handleDeleteComponent(componentBean.componentId);
    }

    /*
     * WARNING - void declaration
     */
    public final void b(StringBuffer stringBuffer) {
        HashMap<String, ViewBean> hashMap;
        HashMap<String, ArrayList<ViewBean>> object4 = this.c;
        if (object4 != null && object4.size() > 0) {
            for (Map.Entry<String, ArrayList<ViewBean>> entry : this.c.entrySet()) {
                Object object;
                ArrayList<ViewBean> arrayList = entry.getValue();
                if (arrayList == null || arrayList.size() <= 0) continue;
                ArrayList<ViewBean> arrayList2 = eC.a(entry.getValue());
                if (arrayList2 != null && arrayList2.size() > 0) {
                    int n = 0;
                    String string = "";
                    while (true) {
                        void var3_6;
                        object = var3_6;
                        if (n < arrayList2.size()) {
                            object = arrayList2.get(n);
                            object.clearClassInfo();
                            StringBuilder stringBuilder = new StringBuilder();
                            stringBuilder.append((String)var3_6);
                            stringBuilder.append(this.k.toJson(object));
                            stringBuilder.append("\n");
                            String string2 = stringBuilder.toString();
                            ++n;
                            continue;
                        }
                        break;
                    }
                } else {
                    object = "";
                }
                stringBuffer.append("@");
                stringBuffer.append(entry.getKey());
                stringBuffer.append("\n");
                stringBuffer.append((String)object);
                stringBuffer.append("\n");
            }
        }
        if ((hashMap = this.j) != null && hashMap.size() > 0) {
            for (Map.Entry<String, ViewBean> entry : this.j.entrySet()) {
                ViewBean viewBean = entry.getValue();
                if (viewBean == null) continue;
                Object object = new StringBuilder();
                ((StringBuilder)object).append("");
                ((StringBuilder)object).append(this.k.toJson((Object)viewBean));
                ((StringBuilder)object).append("\n");
                String string = ((StringBuilder)object).toString();
                stringBuffer.append("@");
                object = new StringBuilder();
                ((StringBuilder)object).append(entry.getKey());
                ((StringBuilder)object).append("_fab");
                stringBuffer.append(((StringBuilder)object).toString());
                stringBuffer.append("\n");
                stringBuffer.append(string);
                stringBuffer.append("\n");
            }
        }
    }

    public boolean b(String iterator, String string, String string2) {
        if ((iterator = (Map)this.d.get(iterator)) == null) {
            return false;
        }
        for (Map.Entry entry : iterator.entrySet()) {
            if (((String)entry.getKey()).equals(string2)) continue;
            entry = ((ArrayList)entry.getValue()).iterator();
            while (entry.hasNext()) {
                BlockBean blockBean = (BlockBean)entry.next();
                Object object = blockBean.getClassInfo();
                if (object != null && object.b() && blockBean.spec.equals(string)) {
                    return true;
                }
                object = blockBean.getParamClassInfo();
                if (object == null || ((ArrayList)object).size() <= 0) continue;
                for (int i = 0; i < ((ArrayList)object).size(); ++i) {
                    Gx gx = (Gx)((ArrayList)object).get(i);
                    if (gx == null || !gx.b() || !((String)blockBean.parameters.get(i)).equals(string)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public ViewBean c(String object, String string) {
        if ((object = this.c.get(object)) == null) {
            return null;
        }
        for (int i = 0; i < ((ArrayList)object).size(); ++i) {
            ViewBean viewBean = (ViewBean)((ArrayList)object).get(i);
            if (!string.equals(viewBean.id)) continue;
            return viewBean;
        }
        return null;
    }

    public ArrayList<String> c(String iterator) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.f.containsKey(iterator)) {
            return arrayList;
        }
        if ((iterator = this.f.get(iterator)) == null) {
            return arrayList;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            arrayList.add((String)((Pair)iterator.next()).second);
        }
        return arrayList;
    }

    public ArrayList<ComponentBean> c(String iterator, int n) {
        ArrayList<ComponentBean> arrayList = new ArrayList<ComponentBean>();
        if (!this.h.containsKey(iterator)) {
            return arrayList;
        }
        if ((iterator = this.h.get(iterator)) == null) {
            return arrayList;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ComponentBean componentBean = (ComponentBean)iterator.next();
            if (componentBean.type != n) continue;
            arrayList.add(componentBean);
        }
        return arrayList;
    }

    public void c(kC object) {
        ArrayList arrayList = object.p();
        Iterator<Map.Entry<String, HashMap<String, ArrayList<BlockBean>>>> iterator = this.d.entrySet().iterator();
        while (iterator.hasNext()) {
            object = iterator.next().getValue().entrySet().iterator();
            while (object.hasNext()) {
                for (BlockBean blockBean : (ArrayList)((Map.Entry)object.next()).getValue()) {
                    if (blockBean.opCode.equals("mediaplayerCreate") && arrayList.indexOf(blockBean.parameters.get(1)) < 0) {
                        blockBean.parameters.set(1, "");
                    }
                    if (!blockBean.opCode.equals("soundpoolLoad") || arrayList.indexOf(blockBean.parameters.get(1)) >= 0) continue;
                    blockBean.parameters.set(1, "");
                }
            }
        }
    }

    public void c(String string, int n, String string2) {
        string2 = new Pair((Object)n, (Object)string2);
        if (!this.e.containsKey(string)) {
            this.e.put(string, new ArrayList());
        }
        this.e.get(string).add((Pair<Integer, String>)string2);
    }

    public boolean c() {
        String string = wq.a((String)this.a);
        CharSequence charSequence = new StringBuilder();
        charSequence.append(string);
        charSequence.append(File.separator);
        charSequence.append("logic");
        charSequence = charSequence.toString();
        return this.b.e((String)charSequence);
    }

    public boolean c(String iterator, String string, String string2) {
        if ((iterator = (Map)this.d.get(iterator)) == null) {
            return false;
        }
        for (Map.Entry entry : iterator.entrySet()) {
            if (((String)entry.getKey()).equals(string2)) continue;
            entry = ((ArrayList)entry.getValue()).iterator();
            while (entry.hasNext()) {
                BlockBean blockBean = (BlockBean)entry.next();
                Object object = blockBean.getClassInfo();
                if (object != null && object.c() && blockBean.spec.equals(string)) {
                    return true;
                }
                object = blockBean.getParamClassInfo();
                if (object == null || ((ArrayList)object).size() <= 0) continue;
                for (int i = 0; i < ((ArrayList)object).size(); ++i) {
                    Gx gx = (Gx)((ArrayList)object).get(i);
                    if (gx == null || !gx.c() || !((String)blockBean.parameters.get(i)).equals(string)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<ViewBean> d(String arrayList) {
        ArrayList<ViewBean> arrayList2 = this.c.get(arrayList);
        arrayList = arrayList2;
        if (arrayList2 == null) {
            arrayList = new ArrayList();
        }
        return arrayList;
    }

    public ArrayList<String> d(String iterator, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.f.containsKey(iterator)) {
            return arrayList;
        }
        if ((iterator = this.f.get(iterator)) == null) {
            return arrayList;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            Pair pair = (Pair)iterator.next();
            if ((Integer)pair.first != n) continue;
            arrayList.add((String)pair.second);
        }
        return arrayList;
    }

    public ArrayList<Pair<Integer, String>> d(String object, String string) {
        ArrayList<Pair<Integer, String>> arrayList = new ArrayList<Pair<Integer, String>>();
        if ((object = this.c.get(object)) == null) {
            return arrayList;
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            object = (ViewBean)iterator.next();
            if (string.equals("CheckBox")) {
                if (!object.getClassInfo().a("CompoundButton")) continue;
                object = new Pair((Object)((ViewBean)object).type, (Object)((ViewBean)object).id);
            } else {
                if (!object.getClassInfo().a(string)) continue;
                object = new Pair((Object)((ViewBean)object).type, (Object)((ViewBean)object).id);
            }
            arrayList.add((Pair<Integer, String>)object);
        }
        return arrayList;
    }

    public void d(String string, String string2, String string3) {
        int n;
        if (!this.i.containsKey(string)) {
            return;
        }
        ArrayList<EventBean> arrayList = this.i.get(string);
        if (arrayList == null) {
            return;
        }
        int n2 = arrayList.size();
        while ((n = n2 - 1) >= 0) {
            EventBean eventBean = arrayList.get(n);
            n2 = n;
            if (!eventBean.targetId.equals(string2)) continue;
            n2 = n;
            if (!string3.equals(eventBean.eventName)) continue;
            arrayList.remove(eventBean);
            Serializable serializable = this.d;
            n2 = n;
            if (serializable == null) continue;
            n2 = n;
            if (((HashMap)serializable).get(string) == null) continue;
            HashMap<String, ArrayList<BlockBean>> hashMap = this.d.get(string);
            serializable = new StringBuilder();
            ((StringBuilder)serializable).append(eventBean.targetId);
            ((StringBuilder)serializable).append("_");
            ((StringBuilder)serializable).append(eventBean.eventName);
            n2 = n;
            if (!hashMap.containsKey(((StringBuilder)serializable).toString())) continue;
            hashMap = this.d.get(string);
            serializable = new StringBuilder();
            ((StringBuilder)serializable).append(eventBean.targetId);
            ((StringBuilder)serializable).append("_");
            ((StringBuilder)serializable).append(eventBean.eventName);
            hashMap.remove(((StringBuilder)serializable).toString());
            n2 = n;
        }
    }

    public boolean d() {
        String string = wq.a((String)this.a);
        CharSequence charSequence = new StringBuilder();
        charSequence.append(string);
        charSequence.append(File.separator);
        charSequence.append("view");
        charSequence = charSequence.toString();
        return this.b.e((String)charSequence);
    }

    public boolean d(String object, int n, String string) {
        if ((object = this.h.get(object)) == null) {
            return false;
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            object = (ComponentBean)iterator.next();
            if (((ComponentBean)object).type != n || !((ComponentBean)object).componentId.equals(string)) continue;
            return true;
        }
        return false;
    }

    public ArrayList<ComponentBean> e(String string) {
        if (!this.h.containsKey(string)) {
            return new ArrayList<ComponentBean>();
        }
        return this.h.get(string);
    }

    public ArrayList<String> e(String object, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        if (!this.e.containsKey(object)) {
            return arrayList;
        }
        if ((object = this.e.get(object)) == null) {
            return arrayList;
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            object = (Pair)iterator.next();
            if ((Integer)((Pair)object).first != n) continue;
            arrayList.add((String)((Pair)object).second);
        }
        return arrayList;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void e() {
        Object object;
        Object object2;
        block15: {
            Throwable throwable2222222;
            block13: {
                Object object3;
                block14: {
                    block16: {
                        object3 = wq.b((String)this.a);
                        object2 = new StringBuilder();
                        ((StringBuilder)object2).append((String)object3);
                        ((StringBuilder)object2).append(File.separator);
                        ((StringBuilder)object2).append("logic");
                        object3 = ((StringBuilder)object2).toString();
                        if (!this.b.e((String)object3)) {
                            return;
                        }
                        Object var4_7 = null;
                        object2 = object = null;
                        object3 = this.b.h((String)object3);
                        object2 = object;
                        String string = this.b.a((byte[])object3);
                        object2 = object;
                        object2 = object;
                        object2 = object;
                        StringReader stringReader = new StringReader(string);
                        object2 = object;
                        object3 = new BufferedReader(stringReader);
                        this.a((BufferedReader)object3);
                        try {}
                        catch (IOException iOException) {
                            iOException.printStackTrace();
                            return;
                        }
                        break block16;
                        catch (Throwable throwable2222222) {
                            break block13;
                        }
                        catch (Exception exception) {
                            object3 = var4_7;
                            break block14;
                        }
                        catch (Throwable throwable3) {
                            object = object3;
                            break block15;
                        }
                        catch (Exception exception) {
                            break block14;
                        }
                    }
                    ((BufferedReader)object3).close();
                    return;
                }
                object2 = object3;
                {
                    ((Throwable)object).printStackTrace();
                    if (object3 == null) return;
                }
                {
                    ((BufferedReader)object3).close();
                    return;
                }
            }
            object = object2;
            object2 = throwable2222222;
        }
        if (object == null) throw object2;
        try {
            ((BufferedReader)object).close();
            throw object2;
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        throw object2;
    }

    public boolean e(String object, int n, String string) {
        if ((object = this.f.get(object)) == null) {
            return false;
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            object = (Pair)iterator.next();
            if ((Integer)((Pair)object).first != n || !((String)((Pair)object).second).equals(string)) continue;
            return true;
        }
        return false;
    }

    public boolean e(String iterator, String string) {
        if ((iterator = this.c.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ViewBean viewBean = (ViewBean)iterator.next();
            if (!viewBean.getClassInfo().a("CompoundButton") || !viewBean.id.equals(string)) continue;
            return true;
        }
        return false;
    }

    public ArrayList<ViewBean> f(String object) {
        ArrayList<ViewBean> arrayList = new ArrayList<ViewBean>();
        if ((object = this.c.get(object)) == null) {
            return arrayList;
        }
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            String string;
            object = (ViewBean)iterator.next();
            if (((ViewBean)object).type != 9 && ((ViewBean)object).type != 10 && ((ViewBean)object).type != 25 && ((ViewBean)object).type != 48 && ((ViewBean)object).type != 31 || (string = ((ViewBean)object).customView) == null || string.length() <= 0 || ((ViewBean)object).customView.equals("none")) continue;
            arrayList.add((ViewBean)object);
        }
        return arrayList;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void f() {
        Object object;
        Object object2;
        block14: {
            Throwable throwable2222222;
            block12: {
                Object object3;
                block13: {
                    block15: {
                        object2 = wq.a((String)this.a);
                        object3 = new StringBuilder();
                        ((StringBuilder)object3).append((String)object2);
                        ((StringBuilder)object3).append(File.separator);
                        ((StringBuilder)object3).append("logic");
                        object3 = ((StringBuilder)object3).toString();
                        Object var4_7 = null;
                        object2 = object = null;
                        object3 = this.b.h((String)object3);
                        object2 = object;
                        String string = this.b.a((byte[])object3);
                        object2 = object;
                        object2 = object;
                        object2 = object;
                        StringReader stringReader = new StringReader(string);
                        object2 = object;
                        object3 = new BufferedReader(stringReader);
                        this.a((BufferedReader)object3);
                        try {}
                        catch (IOException iOException) {
                            iOException.printStackTrace();
                            return;
                        }
                        break block15;
                        catch (Throwable throwable2222222) {
                            break block12;
                        }
                        catch (Exception exception) {
                            object3 = var4_7;
                            break block13;
                        }
                        catch (Throwable throwable3) {
                            object = object3;
                            break block14;
                        }
                        catch (Exception exception) {
                            break block13;
                        }
                    }
                    ((BufferedReader)object3).close();
                    return;
                }
                object2 = object3;
                {
                    ((Throwable)object).printStackTrace();
                    if (object3 == null) return;
                }
                {
                    ((BufferedReader)object3).close();
                    return;
                }
            }
            object = object2;
            object2 = throwable2222222;
        }
        if (object == null) throw object2;
        try {
            ((BufferedReader)object).close();
            throw object2;
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        throw object2;
    }

    public boolean f(String iterator, int n) {
        if ((iterator = this.h.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            if (((ComponentBean)iterator.next()).type != n) continue;
            return true;
        }
        return false;
    }

    public boolean f(String iterator, int n, String string) {
        if ((iterator = this.e.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            Pair pair = (Pair)iterator.next();
            if ((Integer)pair.first != n || !((String)pair.second).equals(string)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - void declaration
     */
    public boolean f(String object22, String string) {
        Map map = this.d.get(object22);
        if (map == null) {
            return false;
        }
        for (Map.Entry entry : map.entrySet()) {
            void var2_10;
            String string2 = (String)entry.getKey();
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append((String)var2_10);
            stringBuilder.append("_");
            stringBuilder.append("moreBlock");
            if (string2.equals(stringBuilder.toString())) continue;
            for (BlockBean blockBean : (ArrayList)entry.getValue()) {
                void var1_9;
                if (!blockBean.opCode.equals("definedFunc")) continue;
                int n = blockBean.spec.indexOf(" ");
                String string3 = string2 = blockBean.spec;
                if (n > 0) {
                    String string4 = string2.substring(0, n);
                }
                if (!var1_9.equals(var2_10)) continue;
                return true;
            }
        }
        return false;
    }

    public ArrayList<EventBean> g(String string) {
        if (!this.i.containsKey(string)) {
            return new ArrayList<EventBean>();
        }
        return this.i.get(string);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void g() {
        Object object;
        Object object2;
        block15: {
            Throwable throwable2222222;
            block13: {
                Object object3;
                block14: {
                    block16: {
                        object3 = wq.b((String)this.a);
                        object2 = new StringBuilder();
                        ((StringBuilder)object2).append((String)object3);
                        ((StringBuilder)object2).append(File.separator);
                        ((StringBuilder)object2).append("view");
                        object3 = ((StringBuilder)object2).toString();
                        if (!this.b.e((String)object3)) {
                            return;
                        }
                        Object var4_7 = null;
                        object2 = object = null;
                        object3 = this.b.h((String)object3);
                        object2 = object;
                        String string = this.b.a((byte[])object3);
                        object2 = object;
                        object2 = object;
                        object2 = object;
                        StringReader stringReader = new StringReader(string);
                        object2 = object;
                        object3 = new BufferedReader(stringReader);
                        this.b((BufferedReader)object3);
                        try {}
                        catch (IOException iOException) {
                            // empty catch block
                            return;
                        }
                        break block16;
                        catch (Throwable throwable2222222) {
                            break block13;
                        }
                        catch (Exception exception) {
                            object3 = var4_7;
                            break block14;
                        }
                        catch (Throwable throwable3) {
                            object = object3;
                            break block15;
                        }
                        catch (Exception exception) {
                            break block14;
                        }
                    }
                    ((BufferedReader)object3).close();
                    return;
                }
                object2 = object3;
                {
                    ((Throwable)object).printStackTrace();
                    if (object3 == null) return;
                }
                {
                    ((BufferedReader)object3).close();
                    return;
                }
            }
            object = object2;
            object2 = throwable2222222;
        }
        if (object == null) throw object2;
        try {
            ((BufferedReader)object).close();
            throw object2;
        }
        catch (IOException iOException) {
            // empty catch block
        }
        throw object2;
    }

    public void g(String string, int n) {
        if (!this.h.containsKey(string)) {
            return;
        }
        ArrayList<ComponentBean> arrayList = this.c(string, n);
        if (arrayList != null && arrayList.size() > 0) {
            arrayList = arrayList.iterator();
            while (arrayList.hasNext()) {
                this.b(string, (ComponentBean)arrayList.next());
            }
        }
    }

    public boolean g(String iterator, int n, String string) {
        if ((iterator = this.c.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ViewBean viewBean = (ViewBean)iterator.next();
            if (viewBean.type != n || !viewBean.id.equals(string)) continue;
            return true;
        }
        return false;
    }

    public boolean g(String iterator, String string) {
        if ((iterator = this.c.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            ViewBean viewBean = (ViewBean)iterator.next();
            if (!viewBean.getClassInfo().a("TextView") || !viewBean.id.equals(string)) continue;
            return true;
        }
        return false;
    }

    public ViewBean h(String string) {
        if (!this.j.containsKey(string)) {
            this.a(string);
        }
        return this.j.get(string);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void h() {
        Object object;
        Object object2;
        block14: {
            Throwable throwable2222222;
            block12: {
                Object object3;
                block13: {
                    block15: {
                        object3 = wq.a((String)this.a);
                        object2 = new StringBuilder();
                        ((StringBuilder)object2).append((String)object3);
                        ((StringBuilder)object2).append(File.separator);
                        ((StringBuilder)object2).append("view");
                        object3 = ((StringBuilder)object2).toString();
                        Object var4_7 = null;
                        object2 = object = null;
                        object3 = this.b.h((String)object3);
                        object2 = object;
                        String string = this.b.a((byte[])object3);
                        object2 = object;
                        object2 = object;
                        object2 = object;
                        StringReader stringReader = new StringReader(string);
                        object2 = object;
                        object3 = new BufferedReader(stringReader);
                        this.b((BufferedReader)object3);
                        try {}
                        catch (IOException iOException) {
                            // empty catch block
                            return;
                        }
                        break block15;
                        catch (Throwable throwable2222222) {
                            break block12;
                        }
                        catch (Exception exception) {
                            object3 = var4_7;
                            break block13;
                        }
                        catch (Throwable throwable3) {
                            object = object3;
                            break block14;
                        }
                        catch (Exception exception) {
                            break block13;
                        }
                    }
                    ((BufferedReader)object3).close();
                    return;
                }
                object2 = object3;
                {
                    ((Throwable)object).printStackTrace();
                    if (object3 == null) return;
                }
                {
                    ((BufferedReader)object3).close();
                    return;
                }
            }
            object = object2;
            object2 = throwable2222222;
        }
        if (object == null) throw object2;
        try {
            ((BufferedReader)object).close();
            throw object2;
        }
        catch (IOException iOException) {
            // empty catch block
        }
        throw object2;
    }

    public boolean h(String iterator, String string) {
        if ((iterator = this.c.get(iterator)) == null) {
            return false;
        }
        iterator = ((ArrayList)((Object)iterator)).iterator();
        while (iterator.hasNext()) {
            if (!((ViewBean)iterator.next()).id.equals(string)) continue;
            return true;
        }
        return false;
    }

    public ArrayList<Pair<String, String>> i(String string) {
        if (this.g.containsKey(string)) {
            return this.g.get(string);
        }
        return new ArrayList<Pair<String, String>>();
    }

    public void i() {
        this.a = "";
        this.b();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void i(String object, String object2) {
        if (((String)object2).length() <= 0) {
            return;
        }
        try {
            gC gC2 = new gC((String)object);
            String string = gC2.b();
            object = gC2.a();
            switch ((gC.a)object) {
                default: {
                    return;
                }
                case h: {
                    if (!this.d.containsKey(string)) {
                        HashMap<String, HashMap<String, ArrayList<BlockBean>>> hashMap = this.d;
                        object = new HashMap();
                        hashMap.put(string, (HashMap<String, ArrayList<BlockBean>>)object);
                    }
                    this.d.get(string).put(gC2.c(), (ArrayList)gC2.a((String)object2));
                    return;
                }
                case g: {
                    object = this.g;
                    object2 = (ArrayList)gC2.a((String)object2);
                    break;
                }
                case f: {
                    object = this.i;
                    object2 = (ArrayList)gC2.a((String)object2);
                    break;
                }
                case e: {
                    object = this.h;
                    object2 = (ArrayList)gC2.a((String)object2);
                    break;
                }
                case d: {
                    object = this.f;
                    object2 = (ArrayList)gC2.a((String)object2);
                    break;
                }
                case c: {
                    object = this.e;
                    object2 = (ArrayList)gC2.a((String)object2);
                    break;
                }
            }
            ((HashMap)object).put(string, object2);
            return;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public ArrayList<Pair<Integer, String>> j(String string) {
        if (this.f.containsKey(string)) {
            return this.f.get(string);
        }
        return new ArrayList<Pair<Integer, String>>();
    }

    public void j() {
        String string = wq.b((String)this.a);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("view");
        this.n(stringBuilder.toString());
        stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("logic");
        this.m(stringBuilder.toString());
        this.a();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void j(String object, String object2) {
        try {
            gC gC2 = new gC((String)object);
            String string = gC2.b();
            gC.a enumVal = gC2.a();
            if (enumVal == gC.a.a) {
                object = this.c;
                object2 = (ArrayList)gC2.a((String)object2);
            } else if (enumVal == gC.a.b) {
                object = this.j;
                object2 = (ViewBean)gC2.a((String)object2);
            } else {
                return;
            }
            ((HashMap)object).put(string, object2);
            return;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public ArrayList<Pair<Integer, String>> k(String string) {
        if (this.e.containsKey(string)) {
            return this.e.get(string);
        }
        return new ArrayList<Pair<Integer, String>>();
    }

    public void k() {
        String string = wq.a((String)this.a);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("view");
        this.n(stringBuilder.toString());
        stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("logic");
        this.m(stringBuilder.toString());
    }

    public void k(String object, String string) {
        if (!this.d.containsKey(object)) {
            return;
        }
        if ((object = (Map)this.d.get(object)) == null) {
            return;
        }
        if (object.containsKey(string)) {
            object.remove(string);
        }
    }

    public void l(String object) {
        int n;
        if (!this.i.containsKey(object)) {
            return;
        }
        object = this.i.get(object);
        int n2 = ((ArrayList)object).size();
        while ((n = n2 - 1) >= 0) {
            n2 = n;
            if (((EventBean)((ArrayList)object).get((int)n)).eventType != 4) continue;
            ((ArrayList)object).remove(n);
            n2 = n;
        }
    }

    public void l(String string, String string2) {
        int n;
        if (!this.i.containsKey(string)) {
            return;
        }
        ArrayList<EventBean> arrayList = this.i.get(string);
        int n2 = arrayList.size();
        while ((n = n2 - 1) >= 0) {
            string = arrayList.get(n);
            n2 = n;
            if (((EventBean)string).eventType != 4) continue;
            n2 = n;
            if (!((EventBean)string).targetId.equals(string2)) continue;
            arrayList.remove(n);
            n2 = n;
        }
    }

    public final void m(String string) {
        Object object = new StringBuffer();
        this.a((StringBuffer)object);
        try {
            object = this.b.d(((StringBuffer)object).toString());
            this.b.a(string, (byte[])object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void m(String string, String string2) {
        int n;
        if (!this.i.containsKey(string)) {
            return;
        }
        ArrayList<EventBean> arrayList = this.i.get(string);
        if (arrayList == null) {
            return;
        }
        int n2 = arrayList.size();
        while ((n = n2 - 1) >= 0) {
            EventBean eventBean = arrayList.get(n);
            n2 = n;
            if (!eventBean.targetId.equals(string2)) continue;
            arrayList.remove(eventBean);
            Serializable serializable = this.d;
            n2 = n;
            if (serializable == null) continue;
            n2 = n;
            if (((HashMap)serializable).get(string) == null) continue;
            HashMap<String, ArrayList<BlockBean>> hashMap = this.d.get(string);
            serializable = new StringBuilder();
            ((StringBuilder)serializable).append(eventBean.targetId);
            ((StringBuilder)serializable).append("_");
            ((StringBuilder)serializable).append(eventBean.eventName);
            n2 = n;
            if (!hashMap.containsKey(((StringBuilder)serializable).toString())) continue;
            hashMap = this.d.get(string);
            serializable = new StringBuilder();
            ((StringBuilder)serializable).append(eventBean.targetId);
            ((StringBuilder)serializable).append("_");
            ((StringBuilder)serializable).append(eventBean.eventName);
            hashMap.remove(((StringBuilder)serializable).toString());
            n2 = n;
        }
    }

    public final void n(String string) {
        Object object = new StringBuffer();
        this.b((StringBuffer)object);
        try {
            object = this.b.d(((StringBuffer)object).toString());
            this.b.a(string, (byte[])object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void n(String charSequence, String string) {
        Object object;
        if (!this.g.containsKey(charSequence)) {
            return;
        }
        ArrayList<Pair<String, String>> arrayList = this.g.get(charSequence);
        if (arrayList == null) {
            return;
        }
        HashMap<String, ArrayList<BlockBean>> hashMap = arrayList.iterator();
        while (hashMap.hasNext()) {
            object = hashMap.next();
            if (!((String)((Pair)object).first).equals(string)) continue;
            arrayList.remove(object);
            break;
        }
        if ((hashMap = this.d.get(charSequence)) != null) {
            object = new StringBuilder();
            ((StringBuilder)object).append(string);
            ((StringBuilder)object).append("_");
            ((StringBuilder)object).append("moreBlock");
            if (hashMap.containsKey(((StringBuilder)object).toString())) {
                hashMap = this.d.get(charSequence);
                charSequence = new StringBuilder();
                ((StringBuilder)charSequence).append(string);
                ((StringBuilder)charSequence).append("_");
                ((StringBuilder)charSequence).append("moreBlock");
                hashMap.remove(((StringBuilder)charSequence).toString());
            }
        }
    }

    public void o(String pair2, String string) {
        if (!this.f.containsKey(pair2)) {
            return;
        }
        ArrayList<Pair<Integer, String>> arrayList = this.f.get(pair2);
        if (arrayList == null) {
            return;
        }
        for (Pair<Integer, String> pair2 : arrayList) {
            if (!((String)pair2.second).equals(string)) continue;
            arrayList.remove(pair2);
            break;
        }
    }

    public void p(String pair2, String string) {
        if (!this.e.containsKey(pair2)) {
            return;
        }
        ArrayList<Pair<Integer, String>> arrayList = this.e.get(pair2);
        if (arrayList == null) {
            return;
        }
        for (Pair<Integer, String> pair2 : arrayList) {
            if (!((String)pair2.second).equals(string)) continue;
            arrayList.remove(pair2);
            break;
        }
    }

    public boolean x(String iterator, int n) {
        iterator = this.c.get(iterator);
        boolean bl = false;
        if (iterator != null) {
            iterator = ((ArrayList)((Object)iterator)).iterator();
            while (iterator.hasNext()) {
                if (((ViewBean)iterator.next()).type != n) continue;
                bl = true;
                break;
            }
        }
        return bl;
    }

    public boolean y(String iterator, String string) {
        iterator = this.c.get(iterator);
        boolean bl = false;
        if (iterator != null) {
            iterator = ((ArrayList)((Object)iterator)).iterator();
            while (iterator.hasNext()) {
                if (!((ViewBean)iterator.next()).getClassInfo().a(string)) continue;
                bl = true;
                break;
            }
        }
        return bl;
    }

    public final String z(String stringArray) {
        Object object = stringArray;
        if (stringArray.contains(".")) {
            stringArray = stringArray.split("\\.");
            object = stringArray[stringArray.length - 1];
        }
        return object;
    }
}

