/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.oB
 *  pro.androidx.core.wq
 *  com.besome.sketch.beans.ProjectFileBean
 *  com.besome.sketch.beans.ProjectLibraryBean
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package pro.androidx.core;

import pro.androidx.core.iC;
import pro.androidx.core.oB;
import pro.androidx.core.wq;
import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ProjectLibraryBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;

public class hC {
    public ArrayList<String> a;
    public ArrayList<String> b;
    public ArrayList<ProjectFileBean> c;
    public ArrayList<ProjectFileBean> d;
    public String e;
    public oB f;
    public Gson g;

    public hC(String string) {
        this.e = string;
        this.f = new oB();
        this.a = new ArrayList();
        this.b = new ArrayList();
        this.g = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        this.f();
        this.j();
    }

    public ProjectFileBean a(String string) {
        for (ProjectFileBean projectFileBean : this.c) {
            if (!projectFileBean.getJavaName().equals(string)) continue;
            return projectFileBean;
        }
        return null;
    }

    public void a() {
        String string = wq.a((String)this.e);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("file");
        string = stringBuilder.toString();
        this.f.c(string);
    }

    public void a(int n, String string) {
        string = new ProjectFileBean(n, string);
        if (n == 0) {
            this.c.add((ProjectFileBean)string);
        } else {
            this.d.add((ProjectFileBean)string);
        }
    }

    public void a(iC iC22) {
        ProjectLibraryBean projectLibraryBean = iC22.c();
        if (projectLibraryBean != null && projectLibraryBean.useYn.equals("Y")) {
            return;
        }
        for (ProjectFileBean projectFileBean : this.c) {
            if (projectFileBean.hasActivityOption(4)) {
                this.b(2, projectFileBean.getDrawerName());
                projectFileBean.setActivityOptions(1);
            }
            if (!projectFileBean.hasActivityOption(8)) continue;
            projectFileBean.setActivityOptions(1);
        }
        this.j();
    }

    public void a(ProjectFileBean projectFileBean) {
        if (projectFileBean.fileType == 0) {
            this.c.add(projectFileBean);
        } else {
            this.d.add(projectFileBean);
        }
    }

    public void a(BufferedReader bufferedReader) {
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
        this.j();
    }

    public void a(String string, String string2) {
        block11: {
            int n;
            block12: {
                int n2;
                if (!string.equals("activity")) break block12;
                string = string2;
                if (string2.length() <= 0) {
                    return;
                }
                while ((n2 = string.indexOf("\n")) >= 0 && string.charAt(0) == '{') {
                    string2 = string.substring(0, n2);
                    ProjectFileBean projectFileBean = (ProjectFileBean)this.g.fromJson(string2, ProjectFileBean.class);
                    projectFileBean.setOptionsByTheme();
                    if (projectFileBean.fileName.equals("main")) {
                        Object var5_6 = null;
                        Iterator<ProjectFileBean> iterator = this.c.iterator();
                        do {
                            string2 = var5_6;
                            if (!iterator.hasNext()) break;
                            string2 = iterator.next();
                        } while (!((ProjectFileBean)string2).fileName.equals("main"));
                        if (string2 != null) {
                            string2.copy(projectFileBean);
                        } else {
                            this.c.add(0, projectFileBean);
                        }
                    } else {
                        this.c.add(projectFileBean);
                    }
                    if (n2 < string.length() - 1) {
                        string = string.substring(n2 + 1);
                        continue;
                    }
                    break block11;
                }
                break block11;
            }
            if (!string.equals("customview")) break block11;
            if (string2.length() <= 0) {
                return;
            }
            this.d = new ArrayList();
            while ((n = string2.indexOf("\n")) >= 0 && string2.charAt(0) == '{') {
                string = string2.substring(0, n);
                string = (ProjectFileBean)this.g.fromJson(string, ProjectFileBean.class);
                string.setOptionsByTheme();
                this.d.add((ProjectFileBean)string);
                if (n < string2.length() - 1) {
                    string2 = string2.substring(n + 1);
                    continue;
                }
                break;
            }
        }
    }

    public final void a(StringBuffer stringBuffer) {
        Iterator<Object> iterator;
        stringBuffer.append("@");
        stringBuffer.append("activity");
        stringBuffer.append("\n");
        Object object = this.c;
        if (object != null) {
            iterator = ((ArrayList)object).iterator();
            while (iterator.hasNext()) {
                object = iterator.next();
                stringBuffer.append(this.g.toJson(object, ProjectFileBean.class));
                stringBuffer.append("\n");
            }
        }
        stringBuffer.append("@");
        stringBuffer.append("customview");
        stringBuffer.append("\n");
        object = this.d;
        if (object != null) {
            iterator = ((ArrayList)object).iterator();
            while (iterator.hasNext()) {
                object = (ProjectFileBean)iterator.next();
                stringBuffer.append(this.g.toJson(object, ProjectFileBean.class));
                stringBuffer.append("\n");
            }
        }
    }

    public void a(ArrayList<ProjectFileBean> arrayList) {
        this.c = arrayList;
    }

    public ProjectFileBean b(String string) {
        for (ProjectFileBean object : this.c) {
            if (!object.getXmlName().equals(string)) continue;
            return object;
        }
        ProjectFileBean projectFileBean22 = this.d;
        if (projectFileBean22 != null) {
            for (ProjectFileBean projectFileBean22 : projectFileBean22) {
                if (!projectFileBean22.getXmlName().equals(string)) continue;
                return projectFileBean22;
            }
        }
        return null;
    }

    public ArrayList<ProjectFileBean> b() {
        if (this.c == null) {
            this.c = new ArrayList();
        }
        return this.c;
    }

    public void b(int n, String string) {
        if (n == 0) {
            for (ProjectFileBean projectFileBean : this.c) {
                if (projectFileBean.fileType != n || !projectFileBean.fileName.equals(string)) continue;
                this.c.remove(projectFileBean);
                break;
            }
        } else {
            for (ProjectFileBean projectFileBean : this.d) {
                if (projectFileBean.fileType != n || !projectFileBean.fileName.equals(string)) continue;
                this.d.remove(projectFileBean);
                break;
            }
        }
    }

    public void b(ArrayList<ProjectFileBean> arrayList) {
        this.d = arrayList;
    }

    public ArrayList<ProjectFileBean> c() {
        if (this.d == null) {
            this.d = new ArrayList();
        }
        return this.d;
    }

    public boolean c(String string) {
        Iterator<String> iterator = this.b.iterator();
        while (iterator.hasNext()) {
            if (!string.equals(iterator.next())) continue;
            return true;
        }
        return false;
    }

    public ArrayList<String> d() {
        return this.b;
    }

    public boolean d(String string) {
        Iterator<String> iterator = this.a.iterator();
        while (iterator.hasNext()) {
            if (!string.equals(iterator.next())) continue;
            return true;
        }
        return false;
    }

    public ArrayList<String> e() {
        return this.a;
    }

    public final void e(String string) {
        Object object = new StringBuffer();
        this.a((StringBuffer)object);
        try {
            object = this.f.d(((StringBuffer)object).toString());
            this.f.a(string, (byte[])object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public final void f() {
        this.c = new ArrayList();
        this.d = new ArrayList();
        this.a(0, "main");
    }

    public boolean g() {
        String string = wq.a((String)this.e);
        CharSequence charSequence = new StringBuilder();
        charSequence.append(string);
        charSequence.append(File.separator);
        charSequence.append("file");
        charSequence = charSequence.toString();
        return this.f.e((String)charSequence);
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
        block13: {
            block12: {
                block14: {
                    block15: {
                        this.f();
                        object2 = wq.a((String)this.e);
                        object = new StringBuilder();
                        ((StringBuilder)object).append((String)object2);
                        ((StringBuilder)object).append(File.separator);
                        ((StringBuilder)object).append("file");
                        object = ((StringBuilder)object).toString();
                        Object var3_6 = null;
                        Object var4_7 = null;
                        object2 = var4_7;
                        object = this.f.h((String)object);
                        object2 = var4_7;
                        String string = this.f.a((byte[])object);
                        object2 = var4_7;
                        object2 = var4_7;
                        object2 = var4_7;
                        StringReader stringReader = new StringReader(string);
                        object2 = var4_7;
                        object = new BufferedReader(stringReader);
                        this.a((BufferedReader)object);
                        try {}
                        catch (IOException iOException) {
                            iOException.printStackTrace();
                            break block12;
                        }
                        break block15;
                        catch (Throwable throwable) {
                            break block13;
                        }
                        catch (Exception exception) {
                            object = var3_6;
                            break block14;
                        }
                        catch (Throwable throwable) {
                            object2 = object;
                            object = throwable;
                            break block13;
                        }
                        catch (Exception exception) {
                            break block14;
                        }
                    }
                    ((BufferedReader)object).close();
                    break block12;
                }
                object2 = object;
                {
                    void var4_11;
                    var4_11.printStackTrace();
                    if (object == null) break block12;
                }
                {
                    ((BufferedReader)object).close();
                }
            }
            this.j();
            return;
        }
        if (object2 == null) throw object;
        try {
            ((BufferedReader)object2).close();
            throw object;
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
        }
        throw object;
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
                    object2 = wq.b((String)this.e);
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)object2);
                    ((StringBuilder)object).append(File.separator);
                    ((StringBuilder)object).append("file");
                    object2 = ((StringBuilder)object).toString();
                    if (!this.f.e((String)object2)) {
                        return;
                    }
                    Object var3_7 = null;
                    object = object3 = null;
                    object2 = this.f.h((String)object2);
                    object = object3;
                    String string = this.f.a((byte[])object2);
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
        this.a.clear();
        this.b.clear();
        for (ProjectFileBean projectFileBean : this.c) {
            if (projectFileBean.fileType != 0) continue;
            if (projectFileBean.fileName.equals("main")) {
                this.a.add(0, projectFileBean.getXmlName());
                this.b.add(0, projectFileBean.getJavaName());
                continue;
            }
            this.a.add(projectFileBean.getXmlName());
            this.b.add(projectFileBean.getJavaName());
        }
        ArrayList<ProjectFileBean> arrayList = this.d;
        if (arrayList != null) {
            for (ProjectFileBean projectFileBean : arrayList) {
                int n = projectFileBean.fileType;
                if (n != 1 && n != 2) continue;
                this.a.add(projectFileBean.getXmlName());
            }
        }
    }

    public void k() {
        this.e = "";
        this.a = new ArrayList();
        this.b = new ArrayList();
        this.f();
    }

    public void l() {
        String string = wq.a((String)this.e);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("file");
        this.e(stringBuilder.toString());
    }

    public void m() {
        String string = wq.b((String)this.e);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("file");
        this.e(stringBuilder.toString());
        this.a();
    }
}

