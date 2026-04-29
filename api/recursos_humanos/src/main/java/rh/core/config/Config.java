package rh.core.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

//@Configuration
public class Config {

  //@Bean
  public RestTemplate restTemplate() {
    return new RestTemplate();
  }

  //@Bean
  public GroupedOpenApi generalIntegracionOpenApi() {
    String paths[] = { "/general/integracion/**" };
    return GroupedOpenApi.builder().group("general.integracion").pathsToMatch(paths).build();
  }
  
  //@Bean
  public GroupedOpenApi generalSeguridadOpenApi() {
    String paths[] = { "/general/seguridad/**" };
    return GroupedOpenApi.builder().group("general.seguridad").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi configuracionOpenApi() {
    String paths[] = { "/general/configuracion/**" };
    return GroupedOpenApi.builder().group("general.configuracion").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi storeOpenApi() {
    String paths[] = { "/presupuesto/clasificacion/conac/**" };
    return GroupedOpenApi.builder().group("recursos-financieros.presupuesto.clasificacion.conac").pathsToMatch(paths)
        .build();
  }

  //@Bean
  public GroupedOpenApi recursosHumanosOpenApi() {
    String paths[] = { "/recursosHumanos/personal/**" };
    return GroupedOpenApi.builder().group("recursos-humanos.personal").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi recursosHumanosNominaOpenApi() {
    String paths[] = { "/recursosHumanos/nomina/**" };
    return GroupedOpenApi.builder().group("recursos-humanos.nomina").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi fuenteRecursoBaseOpenApi() {
    String paths[] = { "/presupuesto/clasificacion/estatal/fuentesRecursos/**" };
    return GroupedOpenApi.builder().group("recursos-financeros.presupuesto.clasificacion.estatal.fuentes-recursos")
        .pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi fuenteRecursoOpenApi() {
    String paths[] = { "/fuentes_recursos//**" };
    return GroupedOpenApi.builder().group("fuentes_recursos").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi comprasProveedoresOpenApi() {
    String paths[] = { "/compras/proveedores/**" };
    return GroupedOpenApi.builder().group("recursos-materiales.proveedores").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi cuentasBancariasOpenApi() {
    String paths[] = { "/tesoreria/cuentasBancarias/**" };
    return GroupedOpenApi.builder().group("recursos-financieros.tesoreria.cuentas-bancarias").pathsToMatch(paths)
        .build();
  }

  //@Bean
  public GroupedOpenApi obrasPublicasOpenApi() {
    String paths[] = { "/obra-publica/**" };
    return GroupedOpenApi.builder().group("recursos-materiales.obra-publica").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi recursosFinancierosContabilidad() {
    String paths[] = { "/contabilidad/**" };
    return GroupedOpenApi.builder().group("recursos-financieros.contabilidad").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi gastosComprobrOpenApi() {
    String paths[] = { "/recursosFinancieros/gastosComprobar/**" };
    return GroupedOpenApi.builder().group("RecursosFinancieros.GastosComprobar").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi domiciliosOpenApi() {
    String paths[] = { "/general/configuracion/domicilios/**" };
    return GroupedOpenApi.builder().group("General.Domicilios").pathsToMatch(paths).build();
  }

  
  //@Bean
  public GroupedOpenApi TramiteEgresosOpenApi() {
    String paths[] = { "/egresos/tramite/**" };
    return GroupedOpenApi.builder().group("General.Egresos").pathsToMatch(paths).build();
  }


  //@Bean
  public GroupedOpenApi cfdiOpenApi() {
    String paths[] = { "/recursosFinancieros/contabilidad/comprobantes/**" };
    return GroupedOpenApi.builder().group("RecursosFinancieros.Contabilidad.comprobantes").pathsToMatch(paths).build();
  }
  
  //@Bean
  public GroupedOpenApi recursosMaterialesRequisiciones() {
    String paths[] = { "/recursosMateriales/compras/requisicion/**" };
    return GroupedOpenApi.builder().group("recursos-materiales.compras.requisiciones").pathsToMatch(paths).build();
  }
  
  //@Bean
  public GroupedOpenApi recursosMaterialesProductos() {
    String paths[] = { "/compras/productos/**" };
    return GroupedOpenApi.builder().group("recursos-materiales.compras.productos").pathsToMatch(paths).build();
  }
  
  //@Bean
  public GroupedOpenApi recursosMaterialesCompras() {
    String paths[] = { "/recursosMateriales/compras/ordenesCompra/**" };
    return GroupedOpenApi.builder().group("recursos-materiales.compras.ordenes").pathsToMatch(paths).build();
  }

  
  //@Bean
  public GroupedOpenApi dispersionApi() {
    String paths[] = { "/recursosFinancieros/tesoreria/dispersion/**" };
    return GroupedOpenApi.builder().group("recursos-financieros.tesoreria.dispersion").pathsToMatch(paths).build();
  }

  //@Bean
  public GroupedOpenApi disponibleApi() {
    String paths[] = { "/disponible/**" };
    return GroupedOpenApi.builder().group("disponible").pathsToMatch(paths).build();
  }

}
