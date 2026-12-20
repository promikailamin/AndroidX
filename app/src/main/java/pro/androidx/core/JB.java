/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.xmlpull.v1.XmlPullParser
 *  org.xmlpull.v1.XmlPullParserFactory
 */
package pro.androidx.core;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.security.Key;
import java.util.HashMap;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

public class JB {
    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static HashMap<String, Object> a(String object) {
        Object object2;
        block35: {
            HashMap<String, Object> hashMap;
            Object object3;
            block28: {
                block30: {
                    block29: {
                        object2 = new HashMap<String, Object>();
                        object3 = null;
                        hashMap = new HashMap<String, Object>((String)object);
                        if (!((File)((Object)hashMap)).exists()) {
                            return object2;
                        }
                        XmlPullParser xmlPullParser = XmlPullParserFactory.newInstance().newPullParser();
                        FileInputStream fileInputStream = new FileInputStream((String)object);
                        object3 = new InputStreamReader((InputStream)fileInputStream, "UTF-8");
                        object = object2;
                        xmlPullParser.setInput((Reader)object3);
                        object = object2;
                        int n = xmlPullParser.getEventType();
                        while (n != 1) {
                            block31: {
                                block33: {
                                    block32: {
                                        hashMap = object2;
                                        if (n == 2) break block31;
                                        if (n == 8) break block32;
                                        hashMap = object2;
                                        break block31;
                                    }
                                    object = object2;
                                    if (xmlPullParser.getLineNumber() == 1) break block33;
                                    hashMap = object2;
                                    object = object2;
                                    if (xmlPullParser.getLineNumber() != 2) break block31;
                                }
                                hashMap = object2;
                                object = object2;
                                if (((HashMap)object2).isEmpty()) {
                                    object = object2;
                                    hashMap = JB.b(xmlPullParser.getText());
                                }
                            }
                            object = hashMap;
                            n = xmlPullParser.nextToken();
                            object2 = hashMap;
                        }
                        object = object2;
                        ((HashMap)object2).put("valid", true);
                        fileInputStream.close();
                        object = object3;
                        catch (Throwable throwable) {
                            hashMap = fileInputStream;
                            object2 = object3;
                            break block28;
                        }
                        catch (Throwable throwable) {
                            object2 = null;
                            hashMap = fileInputStream;
                            break block28;
                        }
                        catch (Exception exception) {
                            block34: {
                                object = null;
                                break block34;
                                catch (Throwable throwable) {
                                    object2 = null;
                                    hashMap = null;
                                    break block28;
                                }
                                catch (Exception exception2) {
                                    object = null;
                                    break block29;
                                }
                                catch (Exception exception3) {
                                    object2 = object;
                                    object = object3;
                                }
                            }
                            object3 = fileInputStream;
                        }
                    }
                    ((HashMap)object2).put((String)"valid", false);
                    if (object3 == null) break block30;
                    try {
                        ((FileInputStream)object3).close();
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                }
                object3 = object2;
                if (object == null) return object3;
                break block35;
                catch (Throwable throwable) {
                    object2 = object;
                    hashMap = object3;
                    object = throwable;
                }
            }
            if (hashMap != null) {
                try {
                    ((FileInputStream)((Object)hashMap)).close();
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            if (object2 == null) throw object;
            try {
                ((InputStreamReader)object2).close();
            }
            catch (Exception exception) {
                throw object;
            }
            throw object;
            catch (Exception exception) {
                object = object3;
            }
        }
        try {
            ((InputStreamReader)object).close();
            return object2;
        }
        catch (Exception exception) {
            return object2;
        }
    }

    public static void a(String string, String object, String string2) {
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(string));
        Element element = document.getDocumentElement();
        NodeList nodeList = element.getParentNode().getChildNodes();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("version=\"");
        stringBuilder.append((String)object);
        stringBuilder.append("\" locale=\"");
        stringBuilder.append(string2);
        stringBuilder.append("\"");
        object = document.createProcessingInstruction("sketchware", stringBuilder.toString());
        if (nodeList.item(0).getNodeName().equals("sketchware")) {
            element.getParentNode().removeChild(nodeList.item(0));
        }
        element.getParentNode().insertBefore((Node)object, element);
        object = new DOMSource(document);
        TransformerFactory.newInstance().newTransformer().transform((Source)object, new StreamResult(new File(string)));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static HashMap<String, Object> b(String hashMap) {
        Object object;
        block8: {
            Object object2;
            block7: {
                object2 = new StringBuilder();
                ((StringBuilder)object2).append("<");
                ((StringBuilder)object2).append((String)((Object)hashMap));
                ((StringBuilder)object2).append("/>");
                String string = ((StringBuilder)object2).toString();
                hashMap = new HashMap();
                try {
                    object2 = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                    object = new ByteArrayInputStream(string.getBytes());
                    object = ((DocumentBuilder)object2).parse((InputStream)object).getElementsByTagName("sketchware");
                    if (object.getLength() > 0) break block7;
                    return hashMap;
                }
                catch (Exception exception) {
                    return hashMap;
                }
            }
            object2 = object.item(0).getAttributes().getNamedItem("version");
            object = object.item(0).getAttributes().getNamedItem("locale");
            if (object2 == null) break block8;
            hashMap.put("version", object2.getNodeValue());
        }
        if (object != null) {
            hashMap.put("locale", object.getNodeValue());
        }
        return hashMap;
    }

    public byte[] a(byte[] byArray) {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] byArray2 = "sketchwarelangsc".getBytes();
        cipher.init(2, (Key)new SecretKeySpec(byArray2, "AES"), new IvParameterSpec(byArray2));
        return cipher.doFinal(byArray);
    }

    public byte[] b(byte[] byArray) {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] byArray2 = "sketchwarelangsc".getBytes();
        cipher.init(1, (Key)new SecretKeySpec(byArray2, "AES"), new IvParameterSpec(byArray2));
        return cipher.doFinal(byArray);
    }
}

