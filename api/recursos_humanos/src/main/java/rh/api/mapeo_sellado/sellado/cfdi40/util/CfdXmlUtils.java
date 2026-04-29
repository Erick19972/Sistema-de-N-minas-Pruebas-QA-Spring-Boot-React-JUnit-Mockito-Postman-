 package rh.api.mapeo_sellado.sellado.cfdi40.util;
 

 import java.text.DateFormat;
 import java.text.DecimalFormat;
 import java.util.List;
 import java.util.Map;

import rh.api.mapeo_sellado.mapeo.XmlConverter;
 
 public class CfdXmlUtils {
     
   public static String mapListToXml(List<Map> lista) {
     return mapListToXml(lista, "lista", "elem");
   }
   
   public static String mapListToXml(List<Map> lista, String rootName, String mapName) {
     return (new XmlConverter()).mapListToXml(lista, rootName, mapName).toString();
   }
   
   public static String mapToXml(Map map) {
     return mapToXml(map, "map");
   }
   
   public static String mapToXml(Map map, String mapName) {
     return (new XmlConverter()).mapToXml(map, mapName).toString();
   }
   
   public static String getXmlComprobante(Object comprobanteBean) {
     return (new XmlConverter()).getXmlAnexo20(comprobanteBean).toString();
   }
   
   public static String getXmlComprobanteReplaceRuntimeVars(Object comprobanteBean) {
     return (new XmlConverter()).getXmlAnexo20ReplaceRuntimeVars(comprobanteBean).toString();
   }
   
   public static String getXmlInterpretado(Object cfdBean) {
     return (new XmlConverter()).getXmlInterpretado(cfdBean).toString();
   }
   
   public static String getXmlInterpretadoReplaceRuntimeVars(Object cfdBean) {
     return (new XmlConverter()).getXmlInterpretadoReplaceRuntimeVars(cfdBean).toString();
   }
   
   public static DateFormat getFormatoFechaCfd() {
     return XmlConverter.formatoGlobalFechaCfd;
   }
   
   public static void setFormatoFechaCfd(DateFormat formatoFechaCfd) {
     XmlConverter.formatoGlobalFechaCfd = formatoFechaCfd;
   }
   
   public static DateFormat getFormatoFechaInformacionAduanera() {
    return XmlConverter.formatoGlobalFechaAduana;
   }
   
   public static void setFormatoFechaInformacionAduanera(DateFormat formatoFechInfoAduana) {
    XmlConverter.formatoGlobalFechaAduana = formatoFechInfoAduana;
   }
   
   public static DecimalFormat getDecimalFormatCfd() {
     return XmlConverter.formatoGlobalDecimalCfd;
   }
   
   public static void setDecimalFormatCfd(DecimalFormat decimalFormatCfd) {
     XmlConverter.formatoGlobalDecimalCfd = decimalFormatCfd;
   }
   
   public static DecimalFormat getDecimalFormatCantidad() {
     return XmlConverter.formatoGlobalDecimalCantidad;
   }
   
   public static void setDecimalFormatCantidad(DecimalFormat decimalFormat) {
    XmlConverter.formatoGlobalDecimalCantidad = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatImporte() {
    return XmlConverter.formatoGlobalDecimalImporte;
   }
   
   public static void setDecimalFormatImporte(DecimalFormat decimalFormat) {
     XmlConverter.formatoGlobalDecimalImporte = decimalFormat;
   }
   
   public static void setDecimalFormatValorUnitario(DecimalFormat decimalFormat) {
    XmlConverter.formatoGlobalDecimalValorUnitario = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatValorUnitario() {
     return XmlConverter.formatoGlobalDecimalValorUnitario;
   }
   
   public static void setDecimalFormatDescuentoConcepto(DecimalFormat decimalFormat) {
     XmlConverter.formatoGlobalDecimalDescuentoConcepto = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatDescuentoConcepto(DecimalFormat decimaFormat) {
     return XmlConverter.formatoGlobalDecimalDescuentoConcepto;
   }
   
   public static void setDecimalFormatBaseImpuestoConcepto(DecimalFormat decimalFormat) {
     XmlConverter.formatoBaseImpuestoConcepto = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatBaseImpuestoConcepto() {
     return XmlConverter.formatoBaseImpuestoConcepto;
   }
   
   public static void setDecimalFormatImporteImpuestoConcepto(DecimalFormat decimalFormat) {
    XmlConverter.formatoImporteImpuestoConcepto = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatImporteImpuestoConcepto() {
     return XmlConverter.formatoImporteImpuestoConcepto;
   }
   
   public static void setDecimalFormatTasaCuotaRetencionConcepto(DecimalFormat decimalFormat) {
    XmlConverter.formatoTasaCoutaRetConcepto = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatTasaCuotaRetencionConcepto() {
     return XmlConverter.formatoTasaCoutaRetConcepto;
   }
   
   public static void setDecimalFormatTipoCambio(DecimalFormat decimalFormat) {
     XmlConverter.formatoGlobalDecimalTipoCambio = decimalFormat;
   }
   
   public static DecimalFormat getDecimalFormatTipoCambio() {
     return XmlConverter.formatoGlobalDecimalTipoCambio;
   }
   
   public static String getXmlEncodingCfd() {
     return XmlConverter.cfdXmlEncoding;
   }
   
   public static void setXmlEncodingCfd(String xmlEncodingCfd) {
     XmlConverter.cfdXmlEncoding = xmlEncodingCfd;
   }
 }
