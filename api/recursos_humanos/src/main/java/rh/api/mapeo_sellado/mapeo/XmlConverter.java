package rh.api.mapeo_sellado.mapeo;

import jakarta.xml.bind.JAXB;
import jakarta.xml.bind.JAXBException;
import rh.api.mapeo_sellado.marshalling.MarshallingConPrefijos;

import java.io.StringReader;
import java.io.StringWriter;
import java.lang.ref.SoftReference;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//import org.owasp.esapi.StringUtilities;

public class XmlConverter {

  private static Logger log = LogManager.getLogger(XmlConverter.class);

  public static Boolean disableXsdValidation;

  public static Boolean disableRuntimeVars;

  public static String formatoFecha;

  public static String formatoFechaAduana;

  public static String formatoDecimal;

  public static String formatoDecimalTipoCambio;

  public static String formatoDecimalCantidad;

  public static String formatoDecimalValorUnitario;

  public static String formatoDecimalImporte;

  public static String formatoDecimalDescuentoConcepto;

  public static String cfdXmlEncoding;

  public static String formatoDecimalBaseImpuestoConcepto;

  public static String formatoDecimalImporteImpuestoConcepto;

  public static String formatoDecimalTasaCuotaRetencionConcepto;

  public static String formatoDecimalTotalesNomina;

  public static String formatoDecimalCantidadNomina;

  public static String formatoDecimalValorUnitarioNomina;

  public static String formatoDecimalImporteNomina;

  public static String formatoDecimalTotalesPago;

  public static String formatoDecimalCantidadPago;

  public static String formatoDecimalValorUnitarioPago;

  public static String formatoDecimalImportePago;

  public static String formatoDecimalTotalesTraslado;

  public static DateFormat formatoGlobalFechaCfd;

  public static DateFormat formatoGlobalFechaAduana;

  public static DecimalFormat formatoGlobalDecimalCfd;

  public static DecimalFormat formatoGlobalDecimalTipoCambio;

  public static DecimalFormat formatoGlobalDecimalCantidad;

  public static DecimalFormat formatoGlobalDecimalValorUnitario;

  public static DecimalFormat formatoGlobalDecimalImporte;

  public static DecimalFormat formatoGlobalDecimalDescuentoConcepto;

  public static DecimalFormat formatoBaseImpuestoConcepto;

  public static DecimalFormat formatoImporteImpuestoConcepto;

  public static DecimalFormat formatoTasaCoutaRetConcepto;

  public static DecimalFormat formatoTotalesNomina;

  public static DecimalFormat formatoCantidadNomina;

  public static DecimalFormat formatoValorUnitarioNomina;

  public static DecimalFormat formatoImporteNomina;

  public static DecimalFormat formatoTotalesPago;

  public static DecimalFormat formatoCantidadPago;

  public static DecimalFormat formatoValorUnitarioPago;

  public static DecimalFormat formatoImportePago;

  public static DecimalFormat formatoTotalesTraslado;

  private DateFormat formatoFechaCFD;

  private DateFormat formatoFechaInfoAduanera;

  private DecimalFormat decimalFormat;

  private DecimalFormat decimalFormatTipoCambio;

  private DecimalFormat decimalFormatCantidad;

  private DecimalFormat decimalFormatValorUnitario;

  private DecimalFormat decimalFormatImporte;

  private DecimalFormat decimalFormatDescuento;

  private DecimalFormat decimalFormatBaseImpConcepto;

  private DecimalFormat decimalFormatImporteImpConcepto;

  private DecimalFormat decimalFormatTasaCoutaRetConcepto;

  private static Schema schema;

  static {
    String str1 = "0", str2 = "0", str3 = "0", str4 = "0", str5 = "0", str6 = "0.00",
        str7 = "0.00", str8 = "0", str9 = "0.00", str10 = "0.000000", str11 = "0.00####",
        str12 = "0.00####", str13 = "UTF-8", str14 = "0.00####",
        str15 = "0.00####", str16 = "0.00####",
        str17 = "0.00####", str18 = "0.######", str19 = "0.00####", str20 = "yyyy-MM-dd",
        str21 = "yyyy-MM-dd'T'HH:mm:ss";
    boolean bool1 = false;
    disableRuntimeVars = Boolean.valueOf(bool1);
    boolean bool2 = false;
    disableXsdValidation = Boolean.valueOf(bool2);

    SimpleDateFormat formato = new SimpleDateFormat(str21);
    formatoGlobalFechaCfd = (DateFormat) formato;

    SimpleDateFormat formato2 = new SimpleDateFormat(str21);
    formatoGlobalFechaAduana = (DateFormat) formato2;

    DecimalFormat formato3 = new DecimalFormat(str11);
    formatoGlobalDecimalCfd = (DecimalFormat) formato3;

    DecimalFormat formato4 = new DecimalFormat(str11);
    formatoGlobalDecimalTipoCambio = (DecimalFormat) formato4;

    DecimalFormat formato5 = new DecimalFormat(str11);
    formatoGlobalDecimalCantidad = (DecimalFormat) formato5;

    DecimalFormat formato6 = new DecimalFormat(str11);
    formatoGlobalDecimalValorUnitario = (DecimalFormat) formato6;

    DecimalFormat formato7 = new DecimalFormat(str11);
    formatoGlobalDecimalImporte = (DecimalFormat) formato7;

    DecimalFormat formato8 = new DecimalFormat(str11);
    formatoGlobalDecimalDescuentoConcepto = (DecimalFormat) formato8;

    DecimalFormat formato9 = new DecimalFormat(str11);
    formatoBaseImpuestoConcepto = (DecimalFormat) formato9;

    DecimalFormat formato10 = new DecimalFormat(str11);
    formatoImporteImpuestoConcepto = (DecimalFormat) formato10;

    DecimalFormat formato11 = new DecimalFormat(str11);
    formatoTasaCoutaRetConcepto = (DecimalFormat) formato11;

    DecimalFormat formato12 = new DecimalFormat(str11);
    formatoTotalesNomina = (DecimalFormat) formato12;

    DecimalFormat formato13 = new DecimalFormat(str11);
    formatoCantidadNomina = (DecimalFormat) formato13;

    DecimalFormat formato14 = new DecimalFormat(str11);
    formatoValorUnitarioNomina = (DecimalFormat) formato14;

    DecimalFormat formato15 = new DecimalFormat(str11);
    formatoImporteNomina = (DecimalFormat) formato15;

    DecimalFormat formato16 = new DecimalFormat(str11);
    formatoTotalesPago = (DecimalFormat) formato16;

    DecimalFormat formato17 = new DecimalFormat(str11);
    formatoCantidadPago = (DecimalFormat) formato17;

    DecimalFormat formato18 = new DecimalFormat(str11);
    formatoValorUnitarioPago = (DecimalFormat) formato18;

    DecimalFormat formato19 = new DecimalFormat(str11);
    formatoImportePago = (DecimalFormat) formato19;

    DecimalFormat formato20 = new DecimalFormat(str11);
    formatoTotalesTraslado = (DecimalFormat) formato20;

    try {
      log.info("XmlConverter...!!!");

      SchemaSAT schemaSAT = new SchemaSAT();
      schema = schemaSAT.getSchema("4.0");
    } catch (Exception e) {
      log.error("Exception al inicializar XMLConverter", e);
    } catch (Error e) {
      log.error("Error al inicializar XMLConverter", e);

    } finally {
    }
  }

  public XmlConverter() {

    this.formatoFechaCFD = formatoGlobalFechaCfd;
    this.formatoFechaInfoAduanera = formatoGlobalFechaAduana;
    this.decimalFormat = formatoGlobalDecimalCfd;
    this.decimalFormatTipoCambio = formatoGlobalDecimalTipoCambio;
    this.decimalFormatCantidad = formatoGlobalDecimalCantidad;
    this.decimalFormatValorUnitario = formatoGlobalDecimalValorUnitario;

    this.decimalFormatImporte = formatoGlobalDecimalImporte;
    this.decimalFormatDescuento = formatoGlobalDecimalDescuentoConcepto;
    this.decimalFormatBaseImpConcepto = formatoBaseImpuestoConcepto;
    this.decimalFormatImporteImpConcepto = formatoImporteImpuestoConcepto;
    this.decimalFormatTasaCoutaRetConcepto = formatoTasaCoutaRetConcepto;

    DecimalFormatSymbols dfs = new DecimalFormatSymbols();
    dfs.setDecimalSeparator('.');
    this.decimalFormatValorUnitario.setDecimalFormatSymbols(dfs);
    this.decimalFormatTipoCambio.setDecimalFormatSymbols(dfs);
    this.decimalFormatImporte.setDecimalFormatSymbols(dfs);
    this.decimalFormatCantidad.setDecimalFormatSymbols(dfs);
    this.decimalFormatDescuento.setDecimalFormatSymbols(dfs);
    this.decimalFormat.setDecimalFormatSymbols(dfs);
    this.decimalFormatBaseImpConcepto.setDecimalFormatSymbols(dfs);
    this.decimalFormatImporteImpConcepto.setDecimalFormatSymbols(dfs);
    this.decimalFormatTasaCoutaRetConcepto.setDecimalFormatSymbols(dfs);
  }

  public Object mapListToXml(List<Map> lista, String rootName, String mapName) {

    return null;
  }

  public Object mapToXml(Object map, Object mapName) {

    return null;
  }

  public Object getXmlInterpretadoReplaceRuntimeVars(Object cfd) {

    return null;
  }

  public Object getXmlAnexo20ReplaceRuntimeVars(Object comprobante) {

    return null;
  }

  public Object validaXmlCfdi(String cfdi) {

    return null;
  }

  public Object getXmlInterpretado(Object cfdi) {

    return null;
  }

  public Object getXmlAnexo20(Object comprobante) {

    String xml = null;
    try {
      xml = MarshallingConPrefijos.getCfdi(comprobante);
    } catch (JAXBException ex) {
      ex.printStackTrace();
    }

    return xml;
  }

  private void configuraFormatosDecimalesNomina() {

  }

  private void configurarFormatoDecimalesPago() {

  }

  private void configuraFormatosDecimalesCFDI() {

  }

  protected Object getComprobanteBuilder(Object comprobante) {

    return null;
  }

  public String replaceRuntimeVars(String xmlStr, Object comprobante) {

    return null;
  }

  public Object mapListToXml(Object lista, Object rootName) {

    return null;
  }

  public Object mapListToXml(Object lista) {

    return null;
  }

  public Object mapToXml(Object map) {

    return null;
  }

  public static Logger getLog() {
    return log;
  }

  public DateFormat getFormatoFechaCFD() {
    return this.formatoFechaCFD;
  }

  public void setFormatoFechaCFD(DateFormat paramDateFormat) {
    this.formatoFechaCFD = paramDateFormat;
  }

  public DateFormat getFormatoFechaInfoAduanera() {
    return this.formatoFechaInfoAduanera;
  }

  public void setFormatoFechaInfoAduanera(DateFormat paramDateFormat) {
    this.formatoFechaInfoAduanera = paramDateFormat;
  }

  public DecimalFormat getDecimalFormat() {
    return this.decimalFormat;
  }

  public void setDecimalFormat(DecimalFormat paramDecimalFormat) {
    this.decimalFormat = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatTipoCambio() {
    return this.decimalFormatTipoCambio;
  }

  public void setDecimalFormatTipoCambio(DecimalFormat paramDecimalFormat) {
    this.decimalFormatTipoCambio = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatCantidad() {
    return this.decimalFormatCantidad;
  }

  public void setDecimalFormatCantidad(DecimalFormat paramDecimalFormat) {
    this.decimalFormatCantidad = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatValorUnitario() {
    return this.decimalFormatValorUnitario;
  }

  public void setDecimalFormatValorUnitario(DecimalFormat paramDecimalFormat) {
    this.decimalFormatValorUnitario = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatImporte() {
    return this.decimalFormatImporte;
  }

  public void setDecimalFormatImporte(DecimalFormat paramDecimalFormat) {
    this.decimalFormatImporte = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatDescuento() {
    return this.decimalFormatDescuento;
  }

  public void setDecimalFormatDescuento(DecimalFormat paramDecimalFormat) {
    this.decimalFormatDescuento = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatBaseImpConcepto() {
    return this.decimalFormatBaseImpConcepto;
  }

  public void setDecimalFormatBaseImpConcepto(DecimalFormat paramDecimalFormat) {
    this.decimalFormatBaseImpConcepto = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatImporteImpConcepto() {
    return this.decimalFormatImporteImpConcepto;
  }

  public void setDecimalFormatImporteImpConcepto(DecimalFormat paramDecimalFormat) {
    this.decimalFormatImporteImpConcepto = paramDecimalFormat;
  }

  public DecimalFormat getDecimalFormatTasaCoutaRetConcepto() {
    return this.decimalFormatTasaCoutaRetConcepto;
  }

  public void setDecimalFormatTasaCoutaRetConcepto(DecimalFormat paramDecimalFormat) {
    this.decimalFormatTasaCoutaRetConcepto = paramDecimalFormat;
  }

  public static Schema getSchema() {
    return schema;
  }

  public static void setSchema(Schema paramSchema) {
    schema = paramSchema;
  }
}
