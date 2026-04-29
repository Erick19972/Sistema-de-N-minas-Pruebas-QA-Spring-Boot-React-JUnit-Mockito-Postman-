package rh.api.mapeo_sellado.sellado.cfdi40.encripcion;

 
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.Security;
import java.security.Signature;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger; 
import org.bouncycastle.jce.provider.BouncyCastleProvider;
//import org.bouncycastle.openssl.PEMReader;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.Namespace;
import org.jdom.input.SAXBuilder;
import org.jdom.xpath.XPath;

import rh.api.mapeo_sellado.sellado.cfdi40.exception.EncripcionException;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;

public class Encripcion {

    private String tipoXSL;
    private String certFile;
    private String privKeyFile;
    private X509Certificate cert;
    private String certSerie;
    private RSAPrivateKey privKey;
    private RSAPublicKey pubKey;
    private Transformer transformer;
    private boolean inicializarEncripcion;

    private static Logger log = (Logger) LogManager.getLogger("Encripcion");

    public Encripcion(String tipoXSL, String certFile, String privkeyFile, String certSerie) {

        this.tipoXSL = tipoXSL;
        this.certFile = certFile;
        this.privKeyFile = privkeyFile;
        this.certSerie = certSerie;
        boolean bool = true;
        this.inicializarEncripcion = bool;

        init();

    }

    public Encripcion(String tipoXSL, String certFile, String privkeyFile, String certSerie, boolean inicializarEncripcion) {

        this.tipoXSL = tipoXSL;
        this.certFile = certFile;
        this.privKeyFile = privkeyFile;
        this.certSerie = certSerie;
        boolean bool = true;
        this.inicializarEncripcion = inicializarEncripcion;

        init();
    }

    public void init() {

        try {
            log.info("Sellador - CFDI Sello v21.0.0 - inicializando Encripción...");

            TransformerSAT transformerSAT = new TransformerSAT();

            this.transformer = transformerSAT.getTransformer(this.tipoXSL);
            System.out.println("***********");
            System.out.println(this.transformer);
            if (this.inicializarEncripcion) {
                Security.addProvider(new BouncyCastleProvider());

                if (this.certFile == null) {
                    throw new EncripcionException("ERROR! - path a certificado no definido!");
                }
                log.info("Cargando Certificado: ", this.certFile);
                //FileReader reader = new FileReader(this.certFile);
                //PEMReader certReader = new PEMReader(reader);
                //X509Certificate cert = (X509Certificate) certReader.readObject();

                FileInputStream fis = new FileInputStream( this.certFile);
                CertificateFactory cf = CertificateFactory.getInstance("X.509");
                X509Certificate cert = (X509Certificate) cf.generateCertificate(fis);

                byte[] bns = cert.getSerialNumber().toByteArray(); 
                
                this.certSerie = new String(bns);//HexToStr.convertir(cert.getSerialNumber());

                if (this.privKeyFile == null) {
                    throw new EncripcionException("ERROR! - path a private key no definido!");
                }

                log.info("cargando private key: ", this.privKeyFile);
                System.out.println("cargando private key: " + this.privKeyFile);
                /*FileReader readerKey = new FileReader(this.privKeyFile);
                PEMReader privKeyReader = new PEMReader(readerKey);

                PrivateKey privateKey = ((KeyPair) privKeyReader.readObject()).getPrivate();
                
                this.privKey = (RSAPrivateKey)(privateKey);
                */

                File pemKey = new File(this.privKeyFile);

                this.privKey = readPKCS8PrivateKey(pemKey);
                // create a challenge
                byte[] challenge = new byte[10000];
                ThreadLocalRandom.current().nextBytes(challenge);

                Signature sig = Signature.getInstance("SHA256withRSA");
                sig.initSign(privKey);
                sig.update(challenge);
                byte[] signature = sig.sign();

                // verify signature using the public key
                sig.initVerify(cert);
                sig.update(challenge);

                boolean keyPairMatches = sig.verify(signature);
        //         BigInteger pubModulus = cert.
        //        BigInteger privModulus = (BigInteger)ScriptBytecodeAdapter.castToType(arrayOfCallSite[20].callGetProperty(this.privKey), BigInteger.class);
        //         log.info("Modulus pubkey: ", pubModulus);
        //         log.info("Modulus privkey: ", privModulus);
                if (!keyPairMatches) {
                    throw new Exception("La llave pública no corresponde a la llave privada especificada");
                }

                Date fechaActual = new Date();
                try {
                    cert.checkValidity(fechaActual);
                } catch (CertificateExpiredException cee) {
                    throw new Exception("El certificado ha expirado: ", cee);
                }
                if (this.certSerie == null) {
                    log.error("El número de serie del certificado no ha sido especificado!");
                }
                if (cert.getSerialNumber().toString().length() > 20) {
                    log.error("(certSerie.length() <= 20)", "El número de serie del certificado excede los 20 caracteres!");
                }

                log.info("Encripcion inicializada");
            }
        } catch (Throwable e) {
            log.error("ERROR! - ha habido un error inicializando el servicio de encripción de CFD: ", e);
            e.printStackTrace();

            throw new EncripcionException(e);
        } finally {
        }
    }

    public String getCadena(Reader reader) throws JDOMException, TransformerException {
        Writer writer = new StringWriter();
        synchronized (this) {
            String xml = convertReaderToString(reader);
            if (this.tipoXSL.equals("tfd")) {
                Document rootNode = stringToDocument(xml);
                XPath xpComplemento = XPath.newInstance("/cfdi:Comprobante/cfdi:Complemento");
                Element complemento = (Element) xpComplemento.selectSingleNode(rootNode);
                Element tfd = complemento.getChild("TimbreFiscalDigital", Namespace.getNamespace("http://www.sat.gob.mx/TimbreFiscalDigital"));
                if (tfd != null) {
                    this.transformer.transform(new StreamSource(new java.io.StringReader(xml)), new StreamResult(writer));
                } else {
                    throw new EncripcionException("El documento no contiene timbre");
                }
                StringWriter sw = new StringWriter();

                this.transformer.transform(new StreamSource(new java.io.StringReader(xml)), new StreamResult(writer));
            }
        }
        if (!this.tipoXSL.equals("tfd")) {
            String xml = convertReaderToString(reader);
            this.transformer.transform(new StreamSource(new java.io.StringReader(xml)), new StreamResult(writer));
        }
        String cadena = writer.toString();
        return cadena;
    }

    public String getCadena(String xmlAnexo20)  {
        StringWriter sw = new StringWriter();
        try{
        synchronized (this) {

            this.transformer.transform(new StreamSource(new java.io.StringReader(xmlAnexo20)), new StreamResult(sw));

        }
        }catch(Exception es){
            log.error("getCadena", es);
            es.printStackTrace();
        }
        return sw.toString();
    }

    public String eliminaEspacios(String cadena) {
        String cadenaConEspacio = "";
        String[] dato = cadena.split("\\s+");
        cadena = "";
        for (int i = 0; i < dato.length; ++i) {
            cadena = cadena + dato[i];
        }
        cadenaConEspacio = cadena.toString().trim();
        return cadenaConEspacio;
    }

    public byte[] getFirma(Reader reader) {

        synchronized (this ) {
            String cadena = convertReaderToString(reader);
            if (true) { // no en bytes
                return generarFirma(cadena);
            }
            return cadena.getBytes();
        }
    }

    public byte[] getFirma(String xml) {
        /* 1  CallSite[] arrayOfCallSite = $getCallSiteArray();
           synchronized (this.$lock) {
            /* return (byte[]) ScriptBytecodeAdapter.castToType(arrayOfCallSite[78].callCurrent(this, arrayOfCallSite[79].callConstructor(StringReader.class, xml)), byte[].class);
                }
            */
        return xml.getBytes();
    }

    public byte[] getFirma(File file) {
        /*   CallSite[] arrayOfCallSite = $getCallSiteArray();
        /*  / return (byte[]) ScriptBytecodeAdapter.castToType(arrayOfCallSite[80].callCurrent(this, arrayOfCallSite[81].callConstructor(FileReader.class, file)), byte[].class);

        */
    return null;
    }

    public String getFirmaBase64(String xml) {
 
    /*    synchronized (this ) {
                Object signedData = null;

                     byte[] arrayOfByte = getFirma(xml);
                 } else {
                     /  Object object = arrayOfCallSite[82].callCurrent(this, xml);
                 }
                   Object base64 = arrayOfCallSite[83].callConstructor(String.class, arrayOfCallSite[84].call(Base64.class, signedData));
                return ShortTypeHandling.castToString(base64);
             }*/
    return null;
    }

    public String getFirmaBase64(File file) {
        /*   CallSite[] arrayOfCallSite = $getCallSiteArray();
        /*   synchronized (this.$lock) {
            /*  Object signedData = arrayOfCallSite[85].callCurrent(this, file);
            /*  Object base64 = arrayOfCallSite[86].callConstructor(String.class, arrayOfCallSite[87].call(Base64.class, signedData));
            /*  return ShortTypeHandling.castToString(base64);
        }
        */
    return null;
    }

    public String getFirmaBase64(Reader reader) {
       /*  CallSite[] arrayOfCallSite = $getCallSiteArray();
          synchronized (this.$lock) {
              Object signedData = arrayOfCallSite[88].callCurrent(this, reader);
              Object base64 = arrayOfCallSite[89].callConstructor(String.class, arrayOfCallSite[90].call(Base64.class, signedData));
             return ShortTypeHandling.castToString(base64);
        }
          */
    return null;
    }

    public String getCertificadoBase64() throws IOException {
        
        //return org.apache.commons.codec.binary.Base64.encodeBase64String(this.certFile.getBytes());
        return FileUtils.readFileToString(new File( this.certFile) ).replace("-----BEGIN CERTIFICATE-----", "").replace("-----END CERTIFICATE-----", "");
    }

    public String getCertificadoSerie() {

        return this.certSerie;
    }

    public Sello getSello(String xmlAnexo20) {

      synchronized (this) {
      String cadena = null;
        if (true) {
                 String str = eliminaEspacios(getCadena(xmlAnexo20));
            }   
          return null;
        }
    }

    public byte[] generarFirma(String cadenaOriginal) {
 
         synchronized (this) {
            try{
            Signature firmador = Signature.getInstance("SHA256withRSA", "BC");
            firmador.initSign(this.getPrivKey());
            firmador.update(cadenaOriginal.getBytes("UTF-8"));
            byte[] signature = firmador.sign();
            return signature;
            }catch(Exception e){
                return null;
            }
        }
    }

    public String getFirmaBase64UsandoCadenaExistente(String cadena) {
         
        return null;
    }

    public String getCadenaByVersionCFDI(Reader reader) {
         
        return null;
    }

    public String getCadenaByVersionCFDI(String xmlAnexo20) throws JDOMException, IOException {
       
        StringReader stringReader = new StringReader(xmlAnexo20);
        SAXBuilder xmlBuilder = new SAXBuilder();
        Document doc = xmlBuilder.build(stringReader);
        Element root = doc.getRootElement();
        Namespace ns = root.getNamespace();
        return root.getAttributeValue("Version").trim();
    }

    private String obtenerVersionCfdi(String xml) throws JDOMException, IOException {
       
        StringReader stringReader = new StringReader(xml);
        SAXBuilder xmlBuilder = new SAXBuilder();
        Document doc = xmlBuilder.build(stringReader);
        Element root = doc.getRootElement();
        Namespace ns = root.getNamespace();
        return root.getAttributeValue("Version").trim();
    }

    public static String convertReaderToString(Reader reader) {
        StringBuilder stringBuilder = new StringBuilder();
        try{
            BufferedReader bufferedReader = new BufferedReader(reader);
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                stringBuilder.append(line);
            }
        }catch(Exception ex ){
            log.error("convertReaderToString",ex);
        }
        return stringBuilder.toString();
    }

    public static Document stringToDocument(String s) {
        try {
            if (s == null) {
                return null;
            }
            return new SAXBuilder().build(new StringReader(s));
        } catch (JDOMException jde) {
            log.error("JDOMException converting to Document, String = " + s + " " + jde);
            return null;
        } catch (IOException ioe) {
            log.error("IOException converting to Document, String = " + s + " " + ioe);
        }
        return null;
    }


    public RSAPrivateKey readPKCS8PrivateKey(File file) throws Exception {
    String key = new String(Files.readAllBytes(file.toPath()), Charset.defaultCharset());

    String privateKeyPEM = key
      .replace("-----BEGIN RSA PRIVATE KEY-----", "")
      .replaceAll(System.lineSeparator(), "")
      .replace("-----END RSA PRIVATE KEY-----", "");

    byte[] encoded = Base64.decodeBase64(privateKeyPEM);

    KeyFactory keyFactory = KeyFactory.getInstance("RSA");
    PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
    return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
}
    
    public String getTipoXSL() {
        return this.tipoXSL;
    }

    public void setTipoXSL(String paramString) {
        this.tipoXSL = paramString;
    }

    public String getCertFile() {
        return this.certFile;
    }

    public void setCertFile(String paramString) {
        this.certFile = paramString;
    }

    public String getPrivKeyFile() {
        return this.privKeyFile;
    }

    public void setPrivKeyFile(String paramString) {
        this.privKeyFile = paramString;
    }

    public X509Certificate getCert() {
        return this.cert;
    }

    public void setCert(X509Certificate paramX509Certificate) {
        this.cert = paramX509Certificate;
    }

    public String getCertSerie() {
        return this.certSerie;
    }

    public void setCertSerie(String paramString) {
        this.certSerie = paramString;
    }

    public RSAPrivateKey getPrivKey() {
        return this.privKey;
    }

    public void setPrivKey(RSAPrivateKey paramRSAPrivateKey) {
        this.privKey = paramRSAPrivateKey;
    }

    public RSAPublicKey getPubKey() {
        return this.pubKey;
    }

    public void setPubKey(RSAPublicKey paramRSAPublicKey) {
        this.pubKey = paramRSAPublicKey;
    }

    public Transformer getTransformer() {
        return this.transformer;
    }

    public void setTransformer(Transformer paramTransformer) {
        this.transformer = paramTransformer;
    }

    public boolean getInicializarEncripcion() {
        return this.inicializarEncripcion;
    }

    public boolean isInicializarEncripcion() {
        return this.inicializarEncripcion;
    }

    public void setInicializarEncripcion(boolean paramBoolean) {
        this.inicializarEncripcion = paramBoolean;
    }

}
