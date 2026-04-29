package rh.api.sistema.configuracion.nomina_motor_utilerias;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.RespuestaCargaTabulador;
import rh.api.sistema.configuracion.nomina_motor_utilerias.dtos.ResultadoCarga;
import rh.core.utils.ReadFile_Tabulador;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class CargaTabuladorBatchService {

    @Autowired @Lazy
    private CargaTabuladorBatchService self;
    @Autowired
    private NominaMotorUtileriasService nominaService;

    private final Map<String,Boolean> enProceso = new ConcurrentHashMap<>();
    private final Map<String,RespuestaCargaTabulador> resultados = new ConcurrentHashMap<>();

    public String iniciarCarga(MultipartFile archivo) throws IOException {
        String id = UUID.randomUUID().toString();

        // 1) Copiamos a un fichero nuestro, que no se borra al cerrar la petición
        File destino = Files.createTempFile("tabulador-", "-" + archivo.getOriginalFilename())
                .toFile();
        archivo.transferTo(destino);

        enProceso.put(id, true);
        log.info("[Async] Iniciando tarea para: {}", id);
        // 2) Llamamos al proxy para que el @Async se ejecute realmente en otro hilo
        self.procesarAsync(id, destino, null);
        return id;
    }

    @Async
    public void procesarAsync(String id, File fichero, Integer tipotabuladorId) {
        try (InputStream is = new FileInputStream(fichero)) {
            // Llamo directamente al metodo que ya parsea el InputStream
            RespuestaCargaTabulador resp = nominaService.procesarArchivoInterno(is, tipotabuladorId);
            resultados.put(id, resp);
            log.info("[Async] Tarea finalizada para: {}", id);
        } catch(Exception e) {
            log.error("Error en proceso {}: {}", id, e.getMessage(), e);
            resultados.put(id, new RespuestaCargaTabulador(
                    0, 0, 1,
                    List.of("Error interno: " + e.getMessage())
            ));
        } finally {
            enProceso.put(id, false);
            // opcional: borro el fichero temporal que ya no necesito
            fichero.delete();
        }
    }

    public boolean estaEnProceso(String id) {
        return enProceso.getOrDefault(id, false);
    }

    public RespuestaCargaTabulador obtenerResultado(String id) {
        return resultados.get(id);
    }

    // CargaTabuladorBatchService.java  (AGREGA ESTO)

    public String iniciarCarga(MultipartFile archivo, Integer tipoTabuladorId) throws IOException {
        String id = UUID.randomUUID().toString();

        File destino = Files.createTempFile("tabulador-", "-" + archivo.getOriginalFilename()).toFile();
        archivo.transferTo(destino);

        enProceso.put(id, true);
        self.procesarAsync(id, destino, tipoTabuladorId); // nueva variante con el ID
        return id;
    }

    /*@Async
    public void procesarAsync(String id, File fichero, Integer tipoTabuladorId) {
        try (InputStream is = new FileInputStream(fichero)) {
            RespuestaCargaTabulador resp = nominaService.procesarArchivoInterno(is, tipoTabuladorId);
            resultados.put(id, resp);
            log.info("[Async] Tarea finalizada para: {}", id);
        } catch (Exception e) {
            log.error("Error en proceso {}: {}", id, e.getMessage(), e);
            resultados.put(id, new RespuestaCargaTabulador(0, 0, 1, List.of("Error interno: " + e.getMessage())));
        } finally {
            enProceso.put(id, false);
            fichero.delete();
        }
    }*/

}
