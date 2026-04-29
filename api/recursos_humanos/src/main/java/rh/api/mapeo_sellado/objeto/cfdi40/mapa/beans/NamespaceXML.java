 package rh.api.mapeo_sellado.objeto.cfdi40.mapa.beans;
 
 
 public class NamespaceXML
 {
   private String prefix;
   private String uri;
   private String schemaLocation;
   
   public NamespaceXML(String prefix, String uri, String schemaLocation) {
      this.prefix = prefix;
      this.uri = uri;
      this.schemaLocation = schemaLocation;
   }
   
   public String getPrefix() {
      return this.prefix;
   }
   
   public void setPrefix(String prefix) {
      this.prefix = prefix;
   }
   
   public String getUri() {
      return this.uri;
   }
   
   public void setUri(String uri) {
      this.uri = uri;
   }
   
   public String getSchemaLocation() {
     return this.schemaLocation;
   }
   
   public void setSchemaLocation(String schemaLocation) {
      this.schemaLocation = schemaLocation;
   }
   
   public String toString() {
     return "NamespaceXML{prefix='" + this.prefix + '\'' + ", uri='" + this.uri + '\'' + ", schemaLocation='" + this.schemaLocation + '\'' + '}';
   }
 } 