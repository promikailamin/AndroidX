/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  pro.androidx.core.oB
 *  pro.androidx.core.wq
 *  com.besome.sketch.beans.ProjectResourceBean
 *  com.bumptech.glide.signature.StringSignature
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package pro.androidx.core;

import pro.androidx.core.oB;
import pro.androidx.core.wq;
import com.besome.sketch.beans.ProjectResourceBean;
import com.bumptech.glide.signature.StringSignature;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;

public class kC {
    public static StringSignature a;
    public ArrayList<ProjectResourceBean> b;
    public ArrayList<ProjectResourceBean> c;
    public ArrayList<ProjectResourceBean> d;
    public String e;
    public String f;
    public String g;
    public oB h;
    public String i;
    public Gson j;

    public kC(String string) {
        CharSequence charSequence = new StringBuilder();
        charSequence.append(wq.g());
        charSequence.append(File.separator);
        charSequence.append(string);
        charSequence = charSequence.toString();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(wq.t());
        stringBuilder.append(File.separator);
        stringBuilder.append(string);
        String string2 = stringBuilder.toString();
        stringBuilder = new StringBuilder();
        stringBuilder.append(wq.d());
        stringBuilder.append(File.separator);
        stringBuilder.append(string);
        this(string, (String)charSequence, string2, stringBuilder.toString());
    }

    public kC(String string, String string2, String string3, String string4) {
        this.e = "";
        this.f = "";
        this.g = "";
        this.e = string2;
        this.f = string3;
        this.g = string4;
        this.i = string;
        kC.z();
        this.h = new oB(false);
        this.b = new ArrayList();
        this.c = new ArrayList();
        this.d = new ArrayList();
        this.j = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
    }

    public static StringSignature n() {
        if (a == null) {
            kC.z();
        }
        return a;
    }

    public static void z() {
        a = new StringSignature(String.valueOf(System.currentTimeMillis()));
    }

    public void a() {
        this.c();
        this.d();
        this.b();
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
    }

    public void a(String string) {
        Serializable serializable = this.d;
        if (serializable != null && serializable.size() > 0) {
            serializable = new File(string);
            if (!((File)serializable).exists()) {
                ((File)serializable).mkdirs();
            }
            for (Object object : this.d) {
                CharSequence charSequence = new StringBuilder();
                charSequence.append(this.g);
                charSequence.append(File.separator);
                charSequence.append(object.resFullName.toLowerCase());
                charSequence = charSequence.toString();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(string);
                stringBuilder.append(File.separator);
                stringBuilder.append(object.resFullName.toLowerCase());
                object = stringBuilder.toString();
                try {
                    this.h.a((String)charSequence, (String)object);
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void a(String object, String string) {
        void var1_5;
        BufferedReader bufferedReader;
        block16: {
            String string2;
            block17: {
                block18: {
                    String string3;
                    if (string.trim().length() <= 0) {
                        return;
                    }
                    Object var3_10 = null;
                    string2 = string3 = null;
                    string2 = string3;
                    string2 = string3;
                    StringReader stringReader = new StringReader(string);
                    string2 = string3;
                    bufferedReader = new BufferedReader(stringReader);
                    while ((string = bufferedReader.readLine()) != null) {
                        if (string.trim().charAt(0) != '{') continue;
                        string = (ProjectResourceBean)this.j.fromJson(string, ProjectResourceBean.class);
                        if (((String)object).equals("images")) {
                            this.b.add((ProjectResourceBean)string);
                            continue;
                        }
                        if (((String)object).equals("sounds")) {
                            this.c.add((ProjectResourceBean)string);
                            continue;
                        }
                        if (!((String)object).equals("fonts")) continue;
                        this.d.add((ProjectResourceBean)string);
                    }
                    try {}
                    catch (Exception exception) {
                        exception.printStackTrace();
                        return;
                    }
                    break block18;
                    catch (Throwable throwable) {
                        bufferedReader = string2;
                        break block16;
                    }
                    catch (Exception exception) {
                        object = var3_10;
                        break block17;
                    }
                    catch (Throwable throwable) {
                        break block16;
                    }
                    catch (Exception exception) {
                        object = bufferedReader;
                        break block17;
                    }
                }
                bufferedReader.close();
                return;
            }
            string2 = object;
            {
                ((Throwable)((Object)string)).printStackTrace();
                if (object == null) return;
            }
            {
                ((BufferedReader)object).close();
                return;
            }
        }
        if (bufferedReader == null) throw var1_5;
        try {
            bufferedReader.close();
            throw var1_5;
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        throw var1_5;
    }

    public final void a(StringBuffer stringBuffer) {
        stringBuffer.append("@");
        stringBuffer.append("images");
        stringBuffer.append("\n");
        for (ProjectResourceBean object : this.b) {
            stringBuffer.append(this.j.toJson((Object)object, ProjectResourceBean.class));
            stringBuffer.append("\n");
        }
        stringBuffer.append("@");
        stringBuffer.append("sounds");
        stringBuffer.append("\n");
        for (ProjectResourceBean projectResourceBean : this.c) {
            stringBuffer.append(this.j.toJson((Object)projectResourceBean, ProjectResourceBean.class));
            stringBuffer.append("\n");
        }
        stringBuffer.append("@");
        stringBuffer.append("fonts");
        stringBuffer.append("\n");
        for (ProjectResourceBean projectResourceBean : this.d) {
            stringBuffer.append(this.j.toJson((Object)projectResourceBean, ProjectResourceBean.class));
            stringBuffer.append("\n");
        }
    }

    public void a(ArrayList<ProjectResourceBean> arrayList) {
        this.d = arrayList;
    }

    public void b() {
        File[] fileArray = new File(this.g).listFiles();
        if (fileArray != null && fileArray.length > 0) {
            for (File file : fileArray) {
                boolean bl;
                block3: {
                    file.isDirectory();
                    if (!file.isFile()) continue;
                    Iterator<ProjectResourceBean> iterator = this.d.iterator();
                    while (iterator.hasNext()) {
                        if (!iterator.next().resFullName.equals(file.getName())) continue;
                        bl = true;
                        break block3;
                    }
                    bl = false;
                }
                if (bl) continue;
                file.delete();
            }
        }
    }

    public void b(String string) {
        Serializable serializable = this.b;
        if (serializable != null && serializable.size() > 0) {
            serializable = new File(string);
            if (!((File)serializable).exists()) {
                ((File)serializable).mkdirs();
            }
            for (Object object : this.b) {
                CharSequence charSequence = new StringBuilder();
                charSequence.append(this.e);
                charSequence.append(File.separator);
                charSequence.append(object.resFullName.toLowerCase());
                charSequence = charSequence.toString();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(string);
                stringBuilder.append(File.separator);
                stringBuilder.append(object.resFullName.toLowerCase());
                object = stringBuilder.toString();
                try {
                    this.h.a((String)charSequence, (String)object);
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    public void b(ArrayList<ProjectResourceBean> arrayList) {
        this.b = arrayList;
    }

    public void c() {
        File[] fileArray = new File(this.e).listFiles();
        if (fileArray != null && fileArray.length > 0) {
            for (File file : fileArray) {
                boolean bl;
                block3: {
                    file.isDirectory();
                    if (!file.isFile()) continue;
                    Iterator<ProjectResourceBean> iterator = this.b.iterator();
                    while (iterator.hasNext()) {
                        if (!iterator.next().resFullName.equals(file.getName())) continue;
                        bl = true;
                        break block3;
                    }
                    bl = false;
                }
                if (bl) continue;
                file.delete();
            }
        }
    }

    public void c(String string) {
        Serializable serializable = this.c;
        if (serializable != null && serializable.size() > 0) {
            serializable = new File(string);
            if (!((File)serializable).exists()) {
                ((File)serializable).mkdirs();
            }
            for (Object object : this.c) {
                CharSequence charSequence = new StringBuilder();
                charSequence.append(this.f);
                charSequence.append(File.separator);
                charSequence.append(object.resFullName.toLowerCase());
                charSequence = charSequence.toString();
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(string);
                stringBuilder.append(File.separator);
                stringBuilder.append(object.resFullName.toLowerCase());
                object = stringBuilder.toString();
                try {
                    this.h.a((String)charSequence, (String)object);
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    public void c(ArrayList<ProjectResourceBean> arrayList) {
        this.c = arrayList;
    }

    public String d(String charSequence) {
        ProjectResourceBean projectResourceBean2 = this.d;
        if (projectResourceBean2 != null && projectResourceBean2.size() > 0) {
            for (ProjectResourceBean projectResourceBean2 : this.d) {
                if (!projectResourceBean2.resName.equals(charSequence)) continue;
                charSequence = new StringBuilder();
                ((StringBuilder)charSequence).append(this.g);
                ((StringBuilder)charSequence).append(File.separator);
                ((StringBuilder)charSequence).append(projectResourceBean2.resFullName);
                return ((StringBuilder)charSequence).toString();
            }
        }
        return "";
    }

    public void d() {
        File[] fileArray = new File(this.f).listFiles();
        if (fileArray != null && fileArray.length > 0) {
            for (File file : fileArray) {
                boolean bl;
                block3: {
                    file.isDirectory();
                    if (!file.isFile()) continue;
                    Iterator<ProjectResourceBean> iterator = this.c.iterator();
                    while (iterator.hasNext()) {
                        if (!iterator.next().resFullName.equals(file.getName())) continue;
                        bl = true;
                        break block3;
                    }
                    bl = false;
                }
                if (bl) continue;
                file.delete();
            }
        }
    }

    public ProjectResourceBean e(String string) {
        for (ProjectResourceBean projectResourceBean : this.d) {
            if (!projectResourceBean.resName.equals(string)) continue;
            return projectResourceBean;
        }
        return null;
    }

    public void e() {
        String string = wq.u();
        try {
            this.h.b(string);
            oB oB2 = this.h;
            File file = new File(this.g);
            File file2 = new File(string);
            oB2.a(file, file2);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public String f(String charSequence) {
        ProjectResourceBean projectResourceBean2 = this.b;
        if (projectResourceBean2 != null && projectResourceBean2.size() > 0) {
            for (ProjectResourceBean projectResourceBean2 : this.b) {
                if (!projectResourceBean2.resName.equals(charSequence)) continue;
                charSequence = new StringBuilder();
                ((StringBuilder)charSequence).append(this.e);
                ((StringBuilder)charSequence).append(File.separator);
                ((StringBuilder)charSequence).append(projectResourceBean2.resFullName);
                return ((StringBuilder)charSequence).toString();
            }
        }
        return "";
    }

    public void f() {
        String string = wq.v();
        try {
            this.h.b(string);
            oB oB2 = this.h;
            File file = new File(this.e);
            File file2 = new File(string);
            oB2.a(file, file2);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public ProjectResourceBean g(String string) {
        for (ProjectResourceBean projectResourceBean : this.b) {
            if (!projectResourceBean.resName.equals(string)) continue;
            return projectResourceBean;
        }
        return null;
    }

    public void g() {
        String string = wq.w();
        try {
            this.h.b(string);
            oB oB2 = this.h;
            File file = new File(this.f);
            File file2 = new File(string);
            oB2.a(file, file2);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public int h(String string) {
        ArrayList<ProjectResourceBean> arrayList = this.b;
        if (arrayList != null && arrayList.size() > 0) {
            for (ProjectResourceBean projectResourceBean : this.b) {
                if (!projectResourceBean.resName.equals(string)) continue;
                return projectResourceBean.resType;
            }
        }
        return -1;
    }

    public void h() {
        String string = wq.v();
        String string2 = wq.w();
        String string3 = wq.u();
        try {
            this.h.b(string);
            this.h.b(string2);
            this.h.b(string3);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public String i(String charSequence) {
        ProjectResourceBean projectResourceBean2 = this.c;
        if (projectResourceBean2 != null && projectResourceBean2.size() > 0) {
            for (ProjectResourceBean projectResourceBean2 : this.c) {
                if (!projectResourceBean2.resName.equals(charSequence)) continue;
                charSequence = new StringBuilder();
                ((StringBuilder)charSequence).append(this.f);
                ((StringBuilder)charSequence).append(File.separator);
                ((StringBuilder)charSequence).append(projectResourceBean2.resFullName);
                return ((StringBuilder)charSequence).toString();
            }
        }
        return "";
    }

    public void i() {
        String string = wq.a((String)this.i);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("resource");
        string = stringBuilder.toString();
        this.h.c(string);
    }

    public ProjectResourceBean j(String string) {
        for (ProjectResourceBean projectResourceBean : this.c) {
            if (!projectResourceBean.resName.equals(string)) continue;
            return projectResourceBean;
        }
        return null;
    }

    public String j() {
        return this.g;
    }

    public ArrayList<String> k() {
        ArrayList<String> arrayList = new ArrayList<String>();
        Iterator<ProjectResourceBean> iterator = this.d.iterator();
        while (iterator.hasNext()) {
            arrayList.add(iterator.next().resName);
        }
        return arrayList;
    }

    public boolean k(String string) {
        Iterator<ProjectResourceBean> iterator = this.d.iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().resName.equals(string)) continue;
            return true;
        }
        return false;
    }

    public String l() {
        return this.e;
    }

    public boolean l(String string) {
        Iterator<ProjectResourceBean> iterator = this.b.iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().resName.equals(string)) continue;
            return true;
        }
        return false;
    }

    public ArrayList<String> m() {
        ArrayList<String> arrayList = new ArrayList<String>();
        Iterator<ProjectResourceBean> iterator = this.b.iterator();
        while (iterator.hasNext()) {
            arrayList.add(iterator.next().resName);
        }
        return arrayList;
    }

    public boolean m(String string) {
        Iterator<ProjectResourceBean> iterator = this.c.iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().resName.equals(string)) continue;
            return true;
        }
        return false;
    }

    public String o() {
        return this.f;
    }

    public ArrayList<String> p() {
        ArrayList<String> arrayList = new ArrayList<String>();
        Iterator<ProjectResourceBean> iterator = this.c.iterator();
        while (iterator.hasNext()) {
            arrayList.add(iterator.next().resName);
        }
        return arrayList;
    }

    public boolean q() {
        String string = wq.a((String)this.i);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(string);
        stringBuilder.append(File.separator);
        stringBuilder.append("resource");
        string = stringBuilder.toString();
        return this.h.e(string);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * WARNING - void declaration
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void r() {
        Object object;
        Object object2;
        block12: {
            block13: {
                block14: {
                    this.b = new ArrayList();
                    this.c = new ArrayList();
                    this.d = new ArrayList();
                    object2 = wq.a((String)this.i);
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)object2);
                    ((StringBuilder)object).append(File.separator);
                    ((StringBuilder)object).append("resource");
                    object = ((StringBuilder)object).toString();
                    Object var3_6 = null;
                    Object var4_7 = null;
                    object2 = var4_7;
                    object = this.h.h((String)object);
                    object2 = var4_7;
                    String string = this.h.a((byte[])object);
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
                        return;
                    }
                    break block14;
                    catch (Throwable throwable) {
                        break block12;
                    }
                    catch (Exception exception) {
                        object = var3_6;
                        break block13;
                    }
                    catch (Throwable throwable) {
                        object2 = object;
                        object = throwable;
                        break block12;
                    }
                    catch (Exception exception) {
                        break block13;
                    }
                }
                ((BufferedReader)object).close();
                return;
            }
            object2 = object;
            {
                void var4_11;
                var4_11.printStackTrace();
                if (object == null) return;
            }
            {
                ((BufferedReader)object).close();
                return;
            }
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
    public void s() {
        Object object;
        Object object2;
        block13: {
            block14: {
                block15: {
                    Object object3;
                    this.b = new ArrayList();
                    this.c = new ArrayList();
                    this.d = new ArrayList();
                    object2 = wq.b((String)this.i);
                    object = new StringBuilder();
                    ((StringBuilder)object).append((String)object2);
                    ((StringBuilder)object).append(File.separator);
                    ((StringBuilder)object).append("resource");
                    object2 = ((StringBuilder)object).toString();
                    if (!this.h.e((String)object2)) {
                        return;
                    }
                    Object var3_7 = null;
                    object = object3 = null;
                    object2 = this.h.h((String)object2);
                    object = object3;
                    String string = this.h.a((byte[])object2);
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

    public void t() {
        this.i = "";
        this.e = "";
        this.f = "";
        this.g = "";
        this.b = new ArrayList();
        this.c = new ArrayList();
        this.d = new ArrayList();
    }

    public void u() {
        Object object = wq.u();
        try {
            oB oB2 = this.h;
            File file = new File(this.g);
            oB2.a(file);
            oB2 = this.h;
            file = new File((String)object);
            object = new File(this.g);
            oB2.a(file, (File)object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void v() {
        Object object = wq.v();
        try {
            oB oB2 = this.h;
            File file = new File(this.e);
            oB2.a(file);
            oB2 = this.h;
            file = new File((String)object);
            object = new File(this.e);
            oB2.a(file, (File)object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void w() {
        Object object = wq.w();
        try {
            oB oB2 = this.h;
            File file = new File(this.f);
            oB2.a(file);
            oB2 = this.h;
            file = new File((String)object);
            object = new File(this.f);
            oB2.a(file, (File)object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void x() {
        Object object = wq.b((String)this.i);
        CharSequence charSequence = new StringBuilder();
        charSequence.append((String)object);
        charSequence.append(File.separator);
        charSequence.append("resource");
        charSequence = charSequence.toString();
        object = new StringBuffer();
        this.a((StringBuffer)object);
        try {
            object = this.h.d(((StringBuffer)object).toString());
            this.h.a((String)charSequence, (byte[])object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        this.i();
    }

    public void y() {
        String string = wq.a((String)this.i);
        Object object = new StringBuilder();
        ((StringBuilder)object).append(string);
        ((StringBuilder)object).append(File.separator);
        ((StringBuilder)object).append("resource");
        string = ((StringBuilder)object).toString();
        object = new StringBuffer();
        this.a((StringBuffer)object);
        try {
            object = this.h.d(((StringBuffer)object).toString());
            this.h.a(string, (byte[])object);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}

