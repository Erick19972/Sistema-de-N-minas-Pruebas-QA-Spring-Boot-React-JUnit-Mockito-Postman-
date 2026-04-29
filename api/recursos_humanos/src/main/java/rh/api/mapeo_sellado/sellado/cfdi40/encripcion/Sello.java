package rh.api.mapeo_sellado.sellado.cfdi40.encripcion;

 

public class Sello  {
    
  private String cadenaOriginal;
  
  private String firmaBase64;
  
  private String xmlAnexo20;

  public String getCadenaOriginal() {
    return this.cadenaOriginal;
  }
  
  public void setCadenaOriginal(String paramString) {
    this.cadenaOriginal = paramString;
  }
  
  public String getFirmaBase64() {
    return this.firmaBase64;
  }
  
  public void setFirmaBase64(String paramString) {
    this.firmaBase64 = paramString;
  }
  
  public String getXmlAnexo20() {
    return this.xmlAnexo20;
  }
  
  public void setXmlAnexo20(String paramString) {
    this.xmlAnexo20 = paramString;
  }
} 