package rh.api.sistema.folios;

// import jakarta.annotation.PostConstruct;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
// import rh.core.persistence.model.TipoFolioEntity;
// import rh.core.persistence.repository.TipoFolioRepository;
// import java.util.Arrays;
// import java.util.List;

// @Component // Desactivado: No se registra como componente de Spring
public class TipoFolioSeeder {

    // Logger para mensajes en consola
    // private static final Logger log = LoggerFactory.getLogger(TipoFolioSeeder.class);

    // Repositorio para acceder a la tabla tipo_folio
    // @Autowired
    // private TipoFolioRepository tipoFolioRepository;

    // Método que se ejecutaba al iniciar la app
    // @PostConstruct
    public void init() {
        // log.info("🚀 Verificando tipos de folio iniciales...");

        // Aquí se definirían los tipos por defecto, si se necesitara
        // List<TipoFolioEntity> tiposIniciales = Arrays.asList(
        //     crearTipo("FUP", ""),
        //     crearTipo("FI", "FI"),
        //     crearTipo("TR", "TR"),
        //     crearTipo("Orden de Presentación", "OP")
        // );

        // for (TipoFolioEntity tipo : tiposIniciales) {
        //     boolean existe = tipoFolioRepository
        //         .findByDescripcionIgnoreCase(tipo.getDescripcion())
        //         .isPresent();

        //     if (!existe) {
        //         tipoFolioRepository.save(tipo);
        //         log.info("🟢 Tipo de folio insertado: {}", tipo.getDescripcion());
        //     } else {
        //         log.info("✅ Tipo ya existe: {}", tipo.getDescripcion());
        //     }
        // }

        // log.info("🏁 Proceso de verificación de tipos de folio completado.");
    }

    // Método auxiliar para crear entidades de tipo folio
    // private TipoFolioEntity crearTipo(String descripcion, String prefijo) {
    //     TipoFolioEntity tipo = new TipoFolioEntity();
    //     tipo.setDescripcion(descripcion);
    //     tipo.setPrefijo(prefijo);
    //     return tipo;
    // }
}
