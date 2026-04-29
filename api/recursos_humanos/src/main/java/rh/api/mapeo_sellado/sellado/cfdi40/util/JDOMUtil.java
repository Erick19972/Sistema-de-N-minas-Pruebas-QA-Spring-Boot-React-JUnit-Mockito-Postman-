package rh.api.mapeo_sellado.sellado.cfdi40.util;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import org.apache.commons.io.FileUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.jdom.output.Format;
import org.jdom.output.XMLOutputter;

public class JDOMUtil {

    public static String documentToString(Document doc) {
        if (doc == null) {
            return null;
        }
        XMLOutputter out = new XMLOutputter(Format.getPrettyFormat());
        return out.outputString(doc);
    }

    public static String elementToString(Element e) {
        if (e == null) {
            return null;
        }
        XMLOutputter out = new XMLOutputter(Format.getPrettyFormat());
        return out.outputString(e);
    }

    public static String elementToStringDump(Element e) {
        if (e == null) {
            return null;
        }
        XMLOutputter out = new XMLOutputter(Format.getCompactFormat());
        return out.outputString(e);
    }

    public static Document stringToDocument(String s) {
        try {
            if (s == null) {
                return null;
            }
            return new SAXBuilder().build(new StringReader(s));
        } catch (JDOMException jde) {
            System.out.println("JDOMException converting to Document, String = " + s + " " + jde);
            return null;
        } catch (IOException ioe) {
            System.out.println("IOException converting to Document, String = " + s + " " + ioe);
        }
        return null;
    }

    public static Element stringToElement(String s) {
        if (s == null) {
            return null;
        }
        Document doc = stringToDocument(s);
        return doc.getRootElement();
    }

    public static Document fileToDocument(String path) {
        try {
            if (path == null) {
                return null;
            }
            return new SAXBuilder().build(new File(path));
        } catch (JDOMException jde) {
            System.out.println("JDOMException loading file into Document, filepath = " + path + " " + jde);
            return null;
        } catch (IOException ioe) {
            System.out.println("IOException loading file into Document, filepath = " + path + " " + ioe);
        }
        return null;
    }

    public static boolean documentToFile(Document doc, String path) {
        try {
            XMLOutputter xop = new XMLOutputter(Format.getPrettyFormat());
            String xml = xop.outputString(doc);
            FileUtils.writeStringToFile(new File(path), xml, "UTF-8");
        } catch (IOException ioe) {
            System.out.println("IO Exeception in saving Document to file, filepath = " + path + " " + ioe);
            return false;
        }
        return true;
    }

    public static String getDefaultValueForType(String dataType) {
        if (dataType == null) /* 130 */ {
            return "null";
        }
        if (dataType.equalsIgnoreCase("boolean")) /* 132 */ {
            return "false";
        }
        if (dataType.equalsIgnoreCase("string")) {
            return "";
        }
        return "0";
    }

    public static String encodeEscapes(String s) {
        if (s == null) {
            return s;
        }
        return s.replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll("\"", "&quot;").replaceAll("'", "&apos;");
    }

    public static String decodeEscapes(String s) {
        if (s == null) {
            return s;
        }
        return s.replaceAll("&amp;", "&").replaceAll("&lt;", "<").replaceAll("&gt;", ">").replaceAll("&quot;", "\"").replaceAll("&apos;", "'");
    }

    public static String formatXMLString(String s) {
        if (s == null) {
            return null;
        }
        if (s.startsWith("<?xml")) {
            return documentToString(stringToDocument(s));
        }
        return elementToString(stringToElement(s));
    }

    public static String formatXMLStringAsDocument(String s) {
        return documentToString(stringToDocument(s));
    }

    public static String formatXMLStringAsElement(String s) {
        return elementToString(stringToElement(s));
    }
}
