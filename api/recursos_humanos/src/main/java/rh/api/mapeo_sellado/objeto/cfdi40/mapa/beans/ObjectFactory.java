 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
import jakarta.xml.bind.annotation.XmlRegistry;

  
 @XmlRegistry
 public class ObjectFactory
 {
   public Comprobante createComprobante() {
     return new Comprobante();
   }
  
   public Impuestos createComprobanteImpuestos() {
      return new Impuestos();
   } 
   public Traslados createComprobanteImpuestosTraslados() {
      return new Traslados();
   } 
   public Retenciones createComprobanteImpuestosRetenciones() {
      return new Retenciones();
   } 
   public Conceptos createComprobanteConceptos() {
      return new Conceptos();
   } 
   public Concepto createComprobanteConceptosConcepto() {
      return new Concepto();
   } 
   public Parte createComprobanteConceptosConceptoParte() {
     return new Parte();
   } 
   public ImpuestosConcepto createComprobanteConceptosConceptoImpuestos() {
      return new ImpuestosConcepto();
   } 
   public RetencionesConcepto createComprobanteConceptosConceptoImpuestosRetenciones() {
    return new RetencionesConcepto();
   } 
   public TrasladosConcepto createComprobanteConceptosConceptoImpuestosTraslados() {
      return new TrasladosConcepto();
   } 
   public CfdiRelacionados createComprobanteCfdiRelacionados() {
      return new CfdiRelacionados();
   } 
   public InformacionGlobal createComprobanteInformacionGlobal() {
      return new InformacionGlobal();
   } 
   public Emisor createComprobanteEmisor() {
      return new Emisor();
   } 
   public Receptor createComprobanteReceptor() {
      return new Receptor();
   } 
   public Complemento createComprobanteComplemento() {
      return new Complemento();
   } 
   public Addenda createComprobanteAddenda() {
      return new Addenda();
   }
  
   public Traslado createComprobanteImpuestosTrasladosTraslado() {
      return new Traslado();
   } 
   public Retencion createComprobanteImpuestosRetencionesRetencion() {
      return new Retencion();
   }
  
   public ACuentaTerceros createComprobanteConceptosConceptoACuentaTerceros() {
     return new ACuentaTerceros();
   }
  
   public InformacionAduanera createComprobanteConceptosConceptoInformacionAduanera() {
     return new InformacionAduanera();
   } 
   public CuentaPredial createComprobanteConceptosConceptoCuentaPredial() {
     return new CuentaPredial();
   } 
   public ComplementoConcepto createComprobanteConceptosConceptoComplementoConcepto() {
     return new ComplementoConcepto();
   } 
   public InformacionAduaneraParte createComprobanteConceptosConceptoParteInformacionAduanera() {
      return new InformacionAduaneraParte();
   } 
   public RetencionConcepto createComprobanteConceptosConceptoImpuestosRetencionesRetencion() {
     return new RetencionConcepto();
   } 
   public TrasladoConcepto createComprobanteConceptosConceptoImpuestosTrasladosTraslado() {
      return new TrasladoConcepto();
   } 
   public CfdiRelacionado createComprobanteCfdiRelacionadosCfdiRelacionado() {
      return new CfdiRelacionado();
   }
 }