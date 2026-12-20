/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.util.Pair
 *  com.besome.sketch.beans.BlockBean
 *  com.besome.sketch.beans.ComponentBean
 *  com.besome.sketch.beans.EventBean
 *  com.besome.sketch.beans.ViewBean
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package pro.androidx.core;

import android.util.Pair;
import com.besome.sketch.beans.BlockBean;
import com.besome.sketch.beans.ComponentBean;
import com.besome.sketch.beans.EventBean;
import com.besome.sketch.beans.ViewBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;

public class gC {
    public final String a;
    public String b;
    public String c;
    public a d;
    public Gson e = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();

    public gC(String string) {
        this.a = "dataParser";
        this.f(string);
        return;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ArrayList<BlockBean> a(Gson object, String string) {
        void var0_4;
        BufferedReader bufferedReader;
        block13: {
            Gson gson;
            ArrayList<BlockBean> arrayList;
            block14: {
                block15: {
                    Gson gson2;
                    arrayList = new ArrayList<BlockBean>();
                    Object var3_10 = null;
                    gson = gson2 = null;
                    gson = gson2;
                    gson = gson2;
                    StringReader stringReader = new StringReader(string);
                    gson = gson2;
                    bufferedReader = new BufferedReader(stringReader);
                    while ((string = bufferedReader.readLine()) != null) {
                        if (string.trim().length() <= 0 || string.trim().charAt(0) != '{') continue;
                        arrayList.add((BlockBean)object.fromJson(string, BlockBean.class));
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        bufferedReader = gson;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = var3_10;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = bufferedReader;
                        break block14;
                    }
                }
                bufferedReader.close();
                return arrayList;
            }
            gson = object;
            {
                ((Throwable)((Object)string)).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                object.close();
                return arrayList;
            }
        }
        if (bufferedReader == null) throw var0_4;
        try {
            bufferedReader.close();
            throw var0_4;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var0_4;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ArrayList<ViewBean> b(Gson object, String string) {
        void var0_4;
        BufferedReader bufferedReader;
        block13: {
            Gson gson;
            ArrayList<ViewBean> arrayList;
            block14: {
                block15: {
                    Gson gson2;
                    arrayList = new ArrayList<ViewBean>();
                    Object var3_10 = null;
                    gson = gson2 = null;
                    gson = gson2;
                    gson = gson2;
                    StringReader stringReader = new StringReader(string);
                    gson = gson2;
                    bufferedReader = new BufferedReader(stringReader);
                    while ((string = bufferedReader.readLine()) != null) {
                        if (string.trim().length() <= 0 || string.trim().charAt(0) != '{') continue;
                        arrayList.add((ViewBean)object.fromJson(string, ViewBean.class));
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        bufferedReader = gson;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = var3_10;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = bufferedReader;
                        break block14;
                    }
                }
                bufferedReader.close();
                return arrayList;
            }
            gson = object;
            {
                ((Throwable)((Object)string)).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                object.close();
                return arrayList;
            }
        }
        if (bufferedReader == null) throw var0_4;
        try {
            bufferedReader.close();
            throw var0_4;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var0_4;
    }

    public a a() {
        return this.d;
    }

    public <T> T a(String string) {
        switch (this.d) {
            default: {
                return null;
            }
            case h: {
                return (T)gC.a(this.e, string);
            }
            case g: {
                return (T)this.e(string);
            }
            case f: {
                return (T)this.c(string);
            }
            case e: {
                return (T)this.b(string);
            }
            case d: {
                return (T)this.g(string);
            }
            case c: {
                return (T)this.h(string);
            }
            case b: {
                return (T)this.d(string);
            }
            case a:
        }
        return (T)gC.b(this.e, string);
    }

    public String b() {
        return this.b;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ArrayList<ComponentBean> b(String object) {
        void var1_5;
        Object object2;
        block13: {
            String string;
            ArrayList<ComponentBean> arrayList;
            block14: {
                block15: {
                    String string2;
                    arrayList = new ArrayList<ComponentBean>();
                    Object var3_7 = null;
                    string = string2 = null;
                    string = string2;
                    string = string2;
                    StringReader stringReader = new StringReader((String)object);
                    string = string2;
                    object2 = new BufferedReader(stringReader);
                    while ((object = ((BufferedReader)object2).readLine()) != null) {
                        if (((String)object).trim().length() <= 0 || ((String)object).trim().charAt(0) != '{') continue;
                        object = (ComponentBean)this.e.fromJson((String)object, ComponentBean.class);
                        object.initValue();
                        arrayList.add((ComponentBean)object);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        object2 = string;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = var3_7;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = object2;
                        object2 = exception;
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return arrayList;
            }
            string = object;
            {
                ((Throwable)object2).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                ((BufferedReader)object).close();
                return arrayList;
            }
        }
        if (object2 == null) throw var1_5;
        try {
            ((BufferedReader)object2).close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    public String c() {
        return this.c;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ArrayList<EventBean> c(String object) {
        void var1_5;
        Object object2;
        block13: {
            String string;
            ArrayList<EventBean> arrayList;
            block14: {
                block15: {
                    String string2;
                    arrayList = new ArrayList<EventBean>();
                    Object var3_7 = null;
                    string = string2 = null;
                    string = string2;
                    string = string2;
                    StringReader stringReader = new StringReader((String)object);
                    string = string2;
                    object2 = new BufferedReader(stringReader);
                    while ((object = ((BufferedReader)object2).readLine()) != null) {
                        if (((String)object).trim().length() <= 0 || ((String)object).charAt(0) != '{') continue;
                        object = (EventBean)this.e.fromJson((String)object, EventBean.class);
                        object.initValue();
                        arrayList.add((EventBean)object);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        object2 = string;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = var3_7;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = object2;
                        object2 = exception;
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return arrayList;
            }
            string = object;
            {
                ((Throwable)object2).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                ((BufferedReader)object).close();
                return arrayList;
            }
        }
        if (object2 == null) throw var1_5;
        try {
            ((BufferedReader)object2).close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    public ViewBean d(String string) {
        if (string.trim().length() > 0 && string.trim().charAt(0) == '{') {
            return (ViewBean)this.e.fromJson(string, ViewBean.class);
        }
        return new ViewBean("_fab", 16);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ArrayList<Pair<String, String>> e(String object) {
        void var1_5;
        Object object2;
        block13: {
            String string;
            ArrayList<Pair<String, String>> arrayList;
            block14: {
                block15: {
                    String string2;
                    arrayList = new ArrayList<Pair<String, String>>();
                    String string3 = null;
                    string = string2 = null;
                    string = string2;
                    string = string2;
                    StringReader stringReader = new StringReader((String)object);
                    string = string2;
                    object2 = new BufferedReader(stringReader);
                    while ((string = ((BufferedReader)object2).readLine()) != null) {
                        if (string.trim().length() <= 0 || !string.contains(":")) continue;
                        object = string.substring(0, string.indexOf(":"));
                        string3 = string.substring(string.indexOf(":") + 1);
                        string = new Pair(object, (Object)string3);
                        arrayList.add((Pair<String, String>)string);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        object2 = string;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = string3;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = object2;
                        object2 = exception;
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return arrayList;
            }
            string = object;
            {
                ((Throwable)object2).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                ((BufferedReader)object).close();
                return arrayList;
            }
        }
        if (object2 == null) throw var1_5;
        try {
            ((BufferedReader)object2).close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    public final void f(String string) {
        block25: {
            block26: {
                block27: {
                    block22: {
                        String string2;
                        block20: {
                            block23: {
                                block24: {
                                    int n;
                                    block21: {
                                        string2 = string.trim();
                                        if (!string2.contains(".xml")) break block20;
                                        n = string2.indexOf(".xml") + 4;
                                        this.b = string2.substring(0, n);
                                        if (string.length() != n) break block21;
                                        this.d = pro.androidx.core.gC$a.a;
                                        break block22;
                                    }
                                    if ((string = string.substring(n)).charAt(0) != '_') break block23;
                                    if (!string.substring(1).equals("fab")) break block24;
                                    this.d = pro.androidx.core.gC$a.b;
                                    break block22;
                                }
                                throw new Exception("invalid key : Unknown type string");
                            }
                            throw new Exception("invalid key : No separator");
                        }
                        if (!string2.contains(".java")) break block25;
                        int n = string2.indexOf(".java") + 5;
                        this.b = string2.substring(0, n);
                        if (string2.length() == n) break block26;
                        string = string2.substring(n);
                        if (string.charAt(0) != '_') break block27;
                        string = string.substring(1);
                        n = -1;
                        switch (string.hashCode()) {
                            default: {
                                break;
                            }
                            case 3322014: {
                                if (!string.equals("list")) break;
                                n = 1;
                                break;
                            }
                            case 3154628: {
                                if (!string.equals("func")) break;
                                n = 4;
                                break;
                            }
                            case 116519: {
                                if (!string.equals("var")) break;
                                n = 0;
                                break;
                            }
                            case -447446250: {
                                if (!string.equals("components")) break;
                                n = 2;
                                break;
                            }
                            case -1291329255: {
                                if (!string.equals("events")) break;
                                n = 3;
                            }
                        }
                        if (n != 0) {
                            if (n != 1) {
                                if (n != 2) {
                                    if (n != 3) {
                                        if (n != 4) {
                                            this.d = pro.androidx.core.gC$a.h;
                                            this.c = string;
                                        } else {
                                            this.d = pro.androidx.core.gC$a.g;
                                        }
                                    } else {
                                        this.d = pro.androidx.core.gC$a.f;
                                    }
                                } else {
                                    this.d = pro.androidx.core.gC$a.e;
                                }
                            } else {
                                this.d = pro.androidx.core.gC$a.d;
                            }
                        } else {
                            this.d = pro.androidx.core.gC$a.c;
                        }
                    }
                    return;
                }
                throw new Exception("invalid key : No separator");
            }
            throw new Exception("invalid key : No data type");
        }
        throw new Exception("invalid key : No filename");
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ArrayList<Pair<Integer, String>> g(String object) {
        void var1_5;
        Object object2;
        block13: {
            String string;
            ArrayList<Pair<Integer, String>> arrayList;
            block14: {
                block15: {
                    String string2;
                    arrayList = new ArrayList<Pair<Integer, String>>();
                    String string3 = null;
                    string = string2 = null;
                    string = string2;
                    string = string2;
                    StringReader stringReader = new StringReader((String)object);
                    string = string2;
                    object2 = new BufferedReader(stringReader);
                    while ((string = ((BufferedReader)object2).readLine()) != null) {
                        if (string.trim().length() <= 0 || !string.contains(":")) continue;
                        object = string.substring(0, string.indexOf(":"));
                        string3 = string.substring(string.indexOf(":") + 1);
                        string = new Pair((Object)Integer.valueOf((String)object), (Object)string3);
                        arrayList.add((Pair<Integer, String>)string);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        object2 = string;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = string3;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = object2;
                        object2 = exception;
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return arrayList;
            }
            string = object;
            {
                ((Throwable)object2).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                ((BufferedReader)object).close();
                return arrayList;
            }
        }
        if (object2 == null) throw var1_5;
        try {
            ((BufferedReader)object2).close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ArrayList<Pair<Integer, String>> h(String object) {
        void var1_5;
        Object object2;
        block13: {
            String string;
            ArrayList<Pair<Integer, String>> arrayList;
            block14: {
                block15: {
                    String string2;
                    arrayList = new ArrayList<Pair<Integer, String>>();
                    Pair pair = null;
                    string = string2 = null;
                    string = string2;
                    string = string2;
                    StringReader stringReader = new StringReader((String)object);
                    string = string2;
                    object2 = new BufferedReader(stringReader);
                    while ((string = ((BufferedReader)object2).readLine()) != null) {
                        if (string.trim().length() <= 0 || !string.contains(":")) continue;
                        object = string.substring(0, string.indexOf(":"));
                        string = string.substring(string.indexOf(":") + 1);
                        pair = new Pair((Object)Integer.valueOf((String)object), (Object)string);
                        arrayList.add((Pair<Integer, String>)pair);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return arrayList;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        object2 = string;
                        break block13;
                    }
                    catch (Exception exception) {
                        object = pair;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object = object2;
                        object2 = exception;
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return arrayList;
            }
            string = object;
            {
                ((Throwable)object2).printStackTrace();
                if (object == null) return arrayList;
            }
            {
                ((BufferedReader)object).close();
                return arrayList;
            }
        }
        if (object2 == null) throw var1_5;
        try {
            ((BufferedReader)object2).close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    public static enum a {
        a,
        b,
        c,
        d,
        e,
        f,
        g,
        h;

    }
}

