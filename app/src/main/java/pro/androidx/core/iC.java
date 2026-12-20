/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.oB
 *  pro.androidx.core.wq
 *  com.besome.sketch.beans.ProjectLibraryBean
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package pro.androidx.core;

import pro.androidx.core.oB;
import pro.androidx.core.wq;
import com.besome.sketch.beans.ProjectLibraryBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;

public class iC {
    public String a;
    public oB b;
    public ProjectLibraryBean c;
    public ProjectLibraryBean d;
    public ProjectLibraryBean e;
    public ProjectLibraryBean f;
    public Gson g;

    public iC(String string) {
        this.a = string;
        this.b = new oB();
        this.g = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        this.f();
    }

    public void a() {
        String string = wq.a((String)this.a);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("library");
        string = stringBuilder.toString();
        this.b.c(string);
    }

    public void a(ProjectLibraryBean projectLibraryBean) {
        this.e = projectLibraryBean;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void a(BufferedReader bufferedReader) {
        block9: {
            String string;
            StringBuffer stringBuffer = new StringBuffer();
            String string2 = "";
            while ((string = bufferedReader.readLine()) != null) {
                if (string.length() <= 0) continue;
                if (string.charAt(0) == '@') {
                    StringBuffer stringBuffer2 = stringBuffer;
                    if (string2.length() > 0) {
                        this.a(string2, stringBuffer.toString());
                        stringBuffer2 = new StringBuffer();
                    }
                    string2 = string.substring(1);
                    stringBuffer = stringBuffer2;
                    continue;
                }
                stringBuffer.append(string);
                stringBuffer.append("\n");
            }
            if (string2.length() > 0) {
                this.a(string2, stringBuffer.toString());
            }
            if (this.c != null) break block9;
            this.c = new ProjectLibraryBean(0);
        }
        if (this.d == null) {
            this.d = new ProjectLibraryBean(1);
        }
        if (this.e == null) {
            this.e = new ProjectLibraryBean(2);
        }
        if (this.f == null) {
            this.f = new ProjectLibraryBean(3);
        }
    }

    public final void a(String string) {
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

    public void a(String key, String data) {
        if (data == null || data.length() <= 0) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new StringReader(data))) {
            String line = reader.readLine();
            if (line == null || line.isEmpty() || line.charAt(0) != '{') {
                throw new Exception("invalid view data string");
            }
            ProjectLibraryBean bean = (ProjectLibraryBean)this.g.fromJson(line, ProjectLibraryBean.class);
            if (key.equals("firebaseDB")) {
                this.c = bean;
            } else if (key.equals("compat")) {
                this.d = bean;
            } else if (key.equals("admob")) {
                this.e = bean;
            } else if (key.equals("googleMap")) {
                this.f = bean;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public final void a(StringBuffer stringBuffer) {
        if (this.c != null) {
            stringBuffer.append("@");
            stringBuffer.append("firebaseDB");
            stringBuffer.append("\n");
            stringBuffer.append(this.g.toJson((Object)this.c, ProjectLibraryBean.class));
            stringBuffer.append("\n");
        }
        if (this.d != null) {
            stringBuffer.append("@");
            stringBuffer.append("compat");
            stringBuffer.append("\n");
            stringBuffer.append(this.g.toJson((Object)this.d, ProjectLibraryBean.class));
            stringBuffer.append("\n");
        }
        if (this.e != null) {
            stringBuffer.append("@");
            stringBuffer.append("admob");
            stringBuffer.append("\n");
            stringBuffer.append(this.g.toJson((Object)this.e, ProjectLibraryBean.class));
            stringBuffer.append("\n");
        }
        if (this.f != null) {
            stringBuffer.append("@");
            stringBuffer.append("googleMap");
            stringBuffer.append("\n");
            stringBuffer.append(this.g.toJson((Object)this.f, ProjectLibraryBean.class));
            stringBuffer.append("\n");
        }
    }

    public ProjectLibraryBean b() {
        return this.e;
    }

    public void b(ProjectLibraryBean projectLibraryBean) {
        this.d = projectLibraryBean;
    }

    public ProjectLibraryBean c() {
        return this.d;
    }

    public void c(ProjectLibraryBean projectLibraryBean) {
        this.c = projectLibraryBean;
    }

    public ProjectLibraryBean d() {
        return this.c;
    }

    public void d(ProjectLibraryBean projectLibraryBean) {
        this.f = projectLibraryBean;
    }

    public ProjectLibraryBean e() {
        return this.f;
    }

    public final void f() {
        this.c = new ProjectLibraryBean(0);
        this.d = new ProjectLibraryBean(1);
        this.e = new ProjectLibraryBean(2);
        this.f = new ProjectLibraryBean(3);
    }

    public boolean g() {
        String string = wq.a((String)this.a);
        CharSequence charSequence = new StringBuilder();
        charSequence.append(string);
        charSequence.append(File.separator);
        charSequence.append("library");
        charSequence = charSequence.toString();
        return this.b.e((String)charSequence);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void h() {
        Object object;
        Object object2;
        block12: {
            block13: {
                block14: {
                    this.f();
                    object2 = wq.a((String)this.a);
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)object2);
                    ((StringBuilder)object).append(File.separator);
                    ((StringBuilder)object).append("library");
                    object2 = ((StringBuilder)object).toString();
                    Object var3_6 = null;
                    Object var4_7 = null;
                    object = var4_7;
                    object2 = this.b.h((String)object2);
                    object = var4_7;
                    String string = this.b.a((byte[])object2);
                    object = var4_7;
                    object = var4_7;
                    object = var4_7;
                    StringReader stringReader = new StringReader(string);
                    object = var4_7;
                    object2 = new BufferedReader(stringReader);
                    this.a((BufferedReader)object2);
                    try {}
                    catch (IOException iOException) {
                        iOException.printStackTrace();
                        return;
                    }
                    break block14;
                    catch (Throwable throwable) {
                        break block12;
                    }
                    catch (Exception exception) {
                        object2 = var3_6;
                        break block13;
                    }
                    catch (Throwable throwable) {
                        object = object2;
                        object2 = throwable;
                        break block12;
                    }
                    catch (Exception exception) {
                        break block13;
                    }
                }
                ((BufferedReader)object2).close();
                return;
            }
            object = object2;
            {
                void var4_11;
                var4_11.printStackTrace();
                if (object2 == null) return;
            }
            {
                ((BufferedReader)object2).close();
                return;
            }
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

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void i() {
        Object object;
        Object object2;
        block13: {
            block14: {
                block15: {
                    Object object3;
                    this.f();
                    object2 = wq.b((String)this.a);
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)object2);
                    ((StringBuilder)object).append(File.separator);
                    ((StringBuilder)object).append("library");
                    object2 = ((StringBuilder)object).toString();
                    if (!this.b.e((String)object2)) {
                        return;
                    }
                    Object var3_7 = null;
                    object = object3 = null;
                    object2 = this.b.h((String)object2);
                    object = object3;
                    String string = this.b.a((byte[])object2);
                    object = object3;
                    object = object3;
                    object = object3;
                    StringReader stringReader = new StringReader(string);
                    object = object3;
                    object2 = new BufferedReader(stringReader);
                    this.a((BufferedReader)object2);
                    try {}
                    catch (IOException iOException) {
                        iOException.printStackTrace();
                        return;
                    }
                    break block15;
                    catch (Throwable throwable) {
                        break block13;
                    }
                    catch (Exception exception) {
                        object2 = var3_7;
                        break block14;
                    }
                    catch (Throwable throwable) {
                        object3 = object2;
                        object2 = throwable;
                        object = object3;
                        break block13;
                    }
                    catch (Exception exception) {
                        break block14;
                    }
                }
                ((BufferedReader)object2).close();
                return;
            }
            object = object2;
            {
                void var4_11;
                var4_11.printStackTrace();
                if (object2 == null) return;
            }
            {
                ((BufferedReader)object2).close();
                return;
            }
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

    public void j() {
        this.a = "";
        this.f();
    }

    public void k() {
        String string = wq.a((String)this.a);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("library");
        this.a(stringBuilder.toString());
    }

    public void l() {
        String string = wq.b((String)this.a);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("library");
        this.a(stringBuilder.toString());
        this.a();
    }
}

