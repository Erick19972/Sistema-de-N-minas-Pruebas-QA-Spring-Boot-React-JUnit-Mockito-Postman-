package rh.api.sistema.folios;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.AllArgsConstructor;
import lombok.Getter;
import rh.api.sistema.configuracion.catalogos.parametros_sistema.ParametrosSistemaService;
import rh.api.sistema.configuracion.constantes.ParametrosSistema;
import rh.core.persistence.model.CatTipoJustificanteEntity;
import rh.core.persistence.model.FolioEntity;
import rh.core.persistence.model.ParametrosSistemaEntity;
import rh.core.persistence.model.TipoFolioEntity;
import rh.core.persistence.repository.CatTipoJustificanteRepository;
import rh.core.persistence.repository.FolioRepository;
import rh.core.persistence.repository.TipoFolioRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.time.Instant;

import java.time.Year;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;


import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Year;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class FolioService {

    @Autowired
    private TipoFolioRepository tipoFolioRepository;

    @Autowired
    private FolioRepository folioRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ParametrosSistemaService parametrosSistemaService;

    @Autowired
    private CatTipoJustificanteRepository catTipoJustificanteRepo;

 private static final Logger log = LoggerFactory.getLogger(FolioService.class);

 @Transactional
    public TipoFolioEntity crear(TipoFolioEntity req) {
        // ===== Normalización de strings =====
        if (req.getDescripcion() != null) {
            req.setDescripcion(req.getDescripcion().trim());
        }
        if (req.getPrefijo() != null) {
            req.setPrefijo(req.getPrefijo().trim());
        }
        if (req.getSufijo() != null) {
            req.setSufijo(req.getSufijo().trim());
        }
        if (req.getSeparador() != null) {
            req.setSeparador(req.getSeparador().trim());
        }

        // ===== Defaults sensatos para generación de folio =====
        if (req.getNumerica() == null)
            req.setNumerica(Boolean.FALSE); // folio compuesto por defecto
        if (req.getFolioInicial() == null)
            req.setFolioInicial(1); // arrancar en 1
        if (req.getLongitud() == null)
            req.setLongitud(6); // 6 dígitos como estándar
        if (req.getIncremental() == null)
            req.setIncremental(1); // incremento de 1

        // Separador: si te interesa un solo carácter, forzamos a 1 (opcional)
        if (StringUtils.hasText(req.getSeparador()) && req.getSeparador().length() > 1) {
            req.setSeparador(req.getSeparador().substring(0, 1));
        }

        // ===== Validaciones de negocio =====
        // Descripción obligatoria
        if (!StringUtils.hasText(req.getDescripcion())) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        // Longitud mínima/máxima
        if (req.getLongitud() <= 0 || req.getLongitud() > 18) {
            throw new IllegalArgumentException("La longitud debe estar entre 1 y 18.");
        }
        // Folio inicial
        if (req.getFolioInicial() <= 0) {
            throw new IllegalArgumentException("El folioInicial debe ser >= 1.");
        }
        // Incremental
        if (req.getIncremental() <= 0) {
            throw new IllegalArgumentException("El incremental debe ser >= 1.");
        }
        // Coherencia numerica/prefijo/sufijo
        if (Boolean.TRUE.equals(req.getNumerica())) {
            // si es numérico puro, no usamos prefijo/sufijo/separador
            req.setPrefijo(null);
            req.setSufijo(null);
            req.setSeparador(null);
        }

        // fechaReinicio puede ser null (reinicio manual o por reglas aparte)
        Date fr = req.getFechaReinicio();
        if (fr != null) {
            // (opcional) validación adicional de fecha en el pasado/futuro
        }

        // Guardar
        return tipoFolioRepository.save(req);
    }

 @Transactional(Transactional.TxType.SUPPORTS)
    public Map<String, Object> calcularSiguienteFolio(Long tipoId) throws Exception {

        Integer siguienteConsecutivo = 1;

        TipoFolioEntity tipo = tipoFolioRepository.findById(tipoId)
                .orElseThrow(() -> new NoSuchElementException("Tipo de folio no válido: " + tipoId));

        String prefijo = Optional.ofNullable(tipo.getPrefijo()).orElse("");
        int anioActual = Year.now().getValue();

        // --- Lógica especial para tipo 4 (Orden de Presentación) usando tu regla de
        // umbral ---
        if (Objects.equals(tipoId, 4L)) {

            ParametrosSistemaEntity paramSistem = parametrosSistemaService.obtenerParametroSistemaPorId(
                    ParametrosSistema.MES_ANIO_REINICIO_FOLIO_ORDEN_PRESENTACION.getId());
            if (paramSistem == null) {
                throw new IllegalStateException("Falta configurar parametros_sistema.id=17 (fecha umbral).");
            }

            log.info("Umbral de reinicio para OP (ID={}, CLAVE={}): fechaCambio='{}'",
                    ParametrosSistema.MES_ANIO_REINICIO_FOLIO_ORDEN_PRESENTACION.getId(),
                    ParametrosSistema.MES_ANIO_REINICIO_FOLIO_ORDEN_PRESENTACION.name(),
                    paramSistem.getValor_parametro());

            // fechaCambio esperado formato "MM-dd"
            String fechaCambio = Optional.ofNullable(paramSistem.getValor_parametro())
                    .orElseThrow(() -> new IllegalStateException("fechaCambio nula en parámetros"));

            ZoneId zone = ZoneId.systemDefault();
            // Hoy como java.util.Date, normalizado a inicio de día (evita problemas de
            // hora)
            Date hoyDate = Date.from(LocalDate.now(zone).atStartOfDay(zone).toInstant());

            // Obtener último folio tipo 4 (si existe)
            FolioEntity ultimoFolioDB = folioRepository.findLastFolio(4L);

            // Fecha del último folio como java.util.Date; si no hay, usa hoy
            Date fechaUltimo = (ultimoFolioDB != null && ultimoFolioDB.getFechaCreacion() != null)
                    ? new Date(ultimoFolioDB.getFechaCreacion().getTime()) // Timestamp -> Date
                    : hoyDate;

            // Consecutivo previo (0 si no hay)
            int ultimoConsecutivo = (ultimoFolioDB != null)
                    ? Optional.ofNullable(ultimoFolioDB.getIdConsecutivo()).orElse(0)
                    : 0;

            // Formato yyyy-MM-dd con SimpleDateFormat (tu requisito)
            String fechaUltimoFolioStr = new SimpleDateFormat("yyyy-MM-dd").format(fechaUltimo);

            // Aplicar tu lógica exacta (adaptada aquí inline con LocalDate->String
            // yyyy-MM-dd)
            // generaConsecutivoOrdenPresentacion(fechaCambio: "MM-dd", fechaUltimoFolio:
            // "yyyy-MM-dd", fechaHoy: "yyyy-MM-dd", ultimoFolio: int)
            {
                // fechaCambio = "MM-dd"
                Integer mesCambio = Integer.parseInt(fechaCambio.split("-")[0]); // MM
                Integer diaCambio = Integer.parseInt(fechaCambio.split("-")[1]); // dd

                // fechaUltimoFolioStr = "yyyy-MM-dd"
                String[] fu = fechaUltimoFolioStr.split("-");
                Integer mesUltimoFolio = Integer.parseInt(fu[1]); // MM
                Integer diaUltimoFolio = Integer.parseInt(fu[2]); // dd

                // hoyDate -> "yyyy-MM-dd" para poder hacer split
                String fechaHoyStr = new SimpleDateFormat("yyyy-MM-dd").format(hoyDate);
                String[] fh = fechaHoyStr.split("-");
                Integer mesHoy = Integer.parseInt(fh[1]); // MM
                Integer diaHoy = Integer.parseInt(fh[2]); // dd

                Integer siguiente = 0;

                log.info("DEBUG valores: hoy={}/{} umbral={}/{} ultimoFolio={}/{} ultimoConsecutivo={}",
                        diaHoy, mesHoy, diaCambio, mesCambio, diaUltimoFolio, mesUltimoFolio, ultimoConsecutivo);

                if (mesHoy < mesCambio) {
                    log.info("Cayo aqui condicion: mesHoy < mesCambio");
                    siguiente = ultimoConsecutivo + 1;

                } else if (mesHoy == mesCambio && diaHoy < diaCambio) {
                    log.info("Cayo aqui condicion: mesHoy == mesCambio && diaHoy < diaCambio");
                    siguiente = ultimoConsecutivo + 1;

                } else if (mesHoy == mesCambio && diaHoy == diaCambio) {
                    log.info("Cayo aqui condicion: mesHoy == mesCambio && diaHoy == diaCambio");

                    if (mesUltimoFolio < mesCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio < mesCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio");
                        siguiente = ultimoConsecutivo + 1;
                    }

                } else if (mesHoy == mesCambio && diaHoy > diaCambio) {
                    log.info("Cayo aqui condicion: mesHoy == mesCambio && diaHoy > diaCambio");

                    if (mesUltimoFolio < mesCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio < mesCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio");
                        siguiente = ultimoConsecutivo + 1;
                    }

                } else if (mesHoy > mesCambio) {
                    log.info("Cayo aqui condicion: mesHoy > mesCambio");

                    if (mesUltimoFolio < mesCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio < mesCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio < diaCambio");
                        siguiente = 1;

                    } else if (mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio) {
                        log.info("Cayo aqui condicion: mesUltimoFolio == mesCambio && diaUltimoFolio == diaCambio");
                        siguiente = ultimoConsecutivo + 1;
                    } else {
                        // >>> AQUI ESTABA EL HUECO: último folio posterior al umbral
                        log.info("Cayo aqui condicion: ultimoFolio posterior al umbral (mes/dia)");
                        siguiente = ultimoConsecutivo + 1;
                    }
                }

                // Asignar el valor calculado (fallback a 1 si no se determinó)
                siguienteConsecutivo = (siguiente == 0) ? 1 : siguiente;

            }

            String siguienteFolio = String.valueOf(siguienteConsecutivo);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("tipoId", 4L);
            resp.put("siguienteFolio", siguienteFolio);
            resp.put("siguienteConsecutivo", siguienteConsecutivo);
            resp.put("anio", anioActual); // int o String, como lo manejes
            resp.put("fechaCreacion", hoyDate); // ✅ ya es java.util.Date
            return resp;
        }

        // --- Resto de tipos (lógica existente que conserva prefijo + año y padding)
        // ---
        String siguienteFolio;
        LocalDate fechaParaGuardar;

        Optional<FolioEntity> u = folioRepository.findTopByIdTipoFolioOrderByIdConsecutivoDesc(tipoId);
        if (u.isPresent()) {
            FolioEntity f = u.get();
            String folioAc = Optional.ofNullable(f.getFolio()).orElse("");
            Integer anioUlt = f.getAnio();
            int consecUlt = Optional.ofNullable(f.getIdConsecutivo()).orElse(0);

            // Usar la fecha del último folio (respeta backdateo manual); si no hubiera, hoy
            Date fechaUlt = f.getFechaCreacion();
            if (fechaUlt != null) {
                if (fechaUlt instanceof java.sql.Date sqlDate) {
                    fechaParaGuardar = sqlDate.toLocalDate();
                } else {
                    fechaParaGuardar = fechaUlt.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                }
            } else {
                fechaParaGuardar = LocalDate.now();
            }

            Matcher m = Pattern.compile("^([A-Za-z]{0,10})?(\\d{4})(\\d+)$").matcher(folioAc);
            if (m.matches()) {
                int width = m.group(3).length();
                long numero = Long.parseLong(m.group(3));
                boolean cambioAnio = (anioUlt == null) || !Objects.equals(anioUlt, anioActual);
                long siguienteNum = cambioAnio ? 1 : (numero + 1);
                String pref = prefijo.isBlank() ? Optional.ofNullable(m.group(1)).orElse("") : prefijo;

                siguienteFolio = pref + anioActual + String.format("%0" + width + "d", siguienteNum);
                siguienteConsecutivo = cambioAnio ? 1 : (consecUlt + 1);
            } else {
                Matcher md = Pattern.compile("(\\d+)$").matcher(folioAc);
                boolean ok = md.find();
                int width = ok ? Math.max(6, md.group(1).length()) : 6;
                long base = ok ? Long.parseLong(md.group(1)) : 0;
                boolean cambioAnio = (anioUlt == null) || !Objects.equals(anioUlt, anioActual);
                long siguienteNum = cambioAnio ? 1 : (base + 1);

                siguienteFolio = prefijo + anioActual + String.format("%0" + width + "d", siguienteNum);
                siguienteConsecutivo = cambioAnio ? 1 : (consecUlt + 1);
            }
        } else {
            siguienteFolio = prefijo + anioActual + String.format("%06d", 1);
            siguienteConsecutivo = 1;
            fechaParaGuardar = LocalDate.now();
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("tipoId", tipoId);
        resp.put("siguienteFolio", siguienteFolio);
        resp.put("siguienteConsecutivo", siguienteConsecutivo);
        resp.put("anio", anioActual);
        resp.put("fechaCreacion", Date.from(fechaParaGuardar.atStartOfDay(ZoneId.systemDefault()).toInstant()));

        return resp;
    }

 @Transactional(Transactional.TxType.SUPPORTS)
    public Page<FolioEntity> listarFolios(Long tipoId, Pageable pageable) {
        // Si usas Spring, considera @Transactional(readOnly = true) a nivel
        // método/clase
        if (tipoId != null) {
            return folioRepository.findByIdTipoFolio(tipoId, pageable);
        }
        return folioRepository.findAll(pageable);
    }

    public String generarFolio(String tipoSolicitado) throws Exception {
        final String raw = Objects.requireNonNull(tipoSolicitado, "tipoSolicitado requerido").trim();
        final Long idTipo;
        try {
            idTipo = Long.parseLong(raw);
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Tipo de folio no numérico: " + raw, nfe);
        }

        TipoFolioEntity tipoFolio = tipoFolioRepository.findById(idTipo)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de folio no válido: " + raw));

        Long idTipoFolio = tipoFolio.getId();
        String prefijo = Optional.ofNullable(tipoFolio.getPrefijo()).orElse("");

        if (Objects.equals(idTipoFolio, 4L)) {
            // No tragues la excepción; deja que suba con su mensaje
            return generarFolioOrdenPresentacion(idTipoFolio); // devuelve el consecutivo (String) según tu contrato
                                                               // actual
        }

        return generarFolioConsecutivo(idTipoFolio, prefijo); // para otros tipos
    }

    @Transactional
    public String generarFolioOrdenPresentacion(Long idTipoFolio) throws Exception {

        // 1) Calcular siguiente folio/consecutivo con la lógica ya implementada
        Map<String, Object> calc = calcularSiguienteFolio(idTipoFolio);
        if (calc == null) {
            throw new IllegalStateException("No se pudo calcular el siguiente folio (calc nulo)");
        }

        String siguienteFolio = (String) calc.get("siguienteFolio");

        int siguienteConsecutivo = Optional.ofNullable((Number) calc.get("siguienteConsecutivo"))
                .map(Number::intValue).orElse(1);

        int anio = Optional.ofNullable((Number) calc.get("anio"))
                .map(Number::intValue).orElse(Year.now().getValue());

        if (siguienteFolio == null || siguienteFolio.isBlank()) {
            throw new IllegalStateException("El cálculo no devolvió 'siguienteFolio'");
        }

        // Usa la fechaCreacion calculada (formato yyyy-MM-dd) para consistencia con el
        // método calcularSiguienteFolio
        Date fechaCreacion = (Date) calc.getOrDefault("fechaCreacion", new Date());

        // 2) Construir entidad
        FolioEntity nuevo = new FolioEntity();
        nuevo.setIdTipoFolio(idTipoFolio);
        nuevo.setFolio(siguienteFolio); // Para tipo 4, es el número “pelón” como String
        nuevo.setAnio(anio);
        nuevo.setFechaCreacion(fechaCreacion); // Columna DATE en DB
        nuevo.setIdConsecutivo(siguienteConsecutivo); // ÚNICA columna de consecutivo

        // 3) Guardar
        folioRepository.saveAndFlush(nuevo);

        return String.valueOf(siguienteConsecutivo);
    }

  @Transactional
    private String generarFolioConsecutivo(Long idTipoFolio, String prefijo) {

        // Se obtiene el año actual
        // Se utiliza la clase LocalDate para obtener la fecha actual
        int anio = LocalDate.now().getYear();

        // Se obtiene el último folio del tipo de folio especificado
        // Se utiliza el repositorio de folios para buscar el último folio por ID de
        // tipo de folio
        Optional<FolioEntity> ultimoFolioOpt = folioRepository
                .findTopByIdTipoFolioOrderByIdConsecutivoDesc(idTipoFolio);

        // Se obtiene el nuevo consecutivo
        // Si no hay folios, se inicia con el consecutivo 1
        int nuevoConsecutivo = ultimoFolioOpt
                .map(folio -> folio.getIdConsecutivo() != null ? folio.getIdConsecutivo() + 1 : 1)
                .orElse(1);

        // Se genera el nuevo folio
        // Se utiliza el prefijo opcional y el año actual para generar el nuevo folio
        prefijo = prefijo != null ? prefijo : "";
        String folioGenerado = String.format("%s%d%06d", prefijo, anio, nuevoConsecutivo);

        // Se crea una nueva entidad de folio
        // Se utiliza la clase FolioEntity para crear una nueva entidad de folio
        FolioEntity nuevoFolio = new FolioEntity();
        nuevoFolio.setIdTipoFolio(idTipoFolio);// Se asigna el ID del tipo de folio
        nuevoFolio.setFolio(folioGenerado);// Se asigna el nuevo folio generado
        nuevoFolio.setIdConsecutivo(nuevoConsecutivo);// Se asigna el nuevo consecutivo
        nuevoFolio.setAnio(anio);// Se asigna el año actual
        nuevoFolio.setFechaCreacion(new Date());// Se asigna la fecha de creación

        // Se guarda el nuevo folio en la base de datos
        // Se utiliza el repositorio de folios para guardar el nuevo folio
        folioRepository.save(nuevoFolio);

        // 🔁 ACTUALIZAR SECUENCIA SOLO SI ES EL PRIMER REGISTRO
        if (ultimoFolioOpt.isEmpty()) {
            // Se actualiza la secuencia de ID para que el siguiente ID sea el máximo actual
            // + 1
            // Se utiliza la función setval para establecer el valor de la secuencia
            entityManager.createNativeQuery("SELECT setval('folio_id_seq', (SELECT MAX(id) FROM folio), true)")
                    .executeUpdate();
        }

        return folioGenerado;
    }

    public String generarFolioJustificante(String tipoSolicitado, String subTipo, String rfc) throws Exception {

        // Se verifica si el tipo solicitado es nulo o vacío
        Long idTipo = Long.parseLong(tipoSolicitado);
        Optional<TipoFolioEntity> tipoOpt = tipoFolioRepository.findById(idTipo);

        // Se verifica si el tipo de folio existe en la base de datos
        // Si no existe, se lanza una excepción
        if (tipoOpt.isEmpty()) {
            throw new Exception("Tipo de folio no válido: " + tipoSolicitado);
        }

        if (rfc.isEmpty()) {
            throw new Exception("valor RFC no válido: " + rfc);
        }

        // Se obtiene el tipo de folio y su ID
        // Se utiliza la clase TipoFolioEntity para obtener el tipo de folio
        TipoFolioEntity tipoFolio = tipoOpt.get();
        Long idTipoFolio = tipoFolio.getId();

        Optional<CatTipoJustificanteEntity> tipoJustif = catTipoJustificanteRepo.findByPrefijo(subTipo);
        if (!tipoJustif.isPresent()) {
            throw new Exception("Cat Tipo de Justificante no válido: " + subTipo);
        }

        // Se utiliza la clase CatTipoJustificanteEntity para obtener el tipo de folio
        CatTipoJustificanteEntity tipoJustificante = tipoJustif.get();
        Long idTipoJustificante = tipoJustificante.getId();
        String prefijo = tipoJustificante.getPrefijo();

        return generarFolioJustificante(idTipoFolio,idTipoJustificante, prefijo, rfc);
    }

  @Transactional
    private String generarFolioJustificante(Long idTipoFolio, Long idSubTipo, String prefijo, String rfc) {

        // Se obtiene el año actual
        // Se utiliza la clase LocalDate para obtener la fecha actual
        int anio = LocalDate.now().getYear();
        int mes = LocalDate.now().getMonthValue();
        int dia = LocalDate.now().getDayOfMonth();

        // Se obtiene el último folio del tipo de folio especificado
        // Se utiliza el repositorio de folios para buscar el último folio por ID de tipo de folio
        Optional<FolioEntity> ultimoFolioOpt = folioRepository
                .findTopByIdTipoFolioOrderByIdConsecutivoDesc(idTipoFolio);

        // Se obtiene el nuevo consecutivo
        // Si no hay folios, se inicia con el consecutivo 1
        int nuevoConsecutivo = ultimoFolioOpt
                .map(folio -> folio.getIdConsecutivo() != null ? folio.getIdConsecutivo() + 1 : 1)
                .orElse(1);

        // Se genera el nuevo folio
        // Se utiliza el prefijo opcional y el año actual para generar el nuevo folio        
        prefijo = prefijo != null ? prefijo : "";
        String folioGenerado = String.format("%s%02d%02d%02d00A%02d%06dP%s", prefijo, dia, anio, mes, dia, nuevoConsecutivo, rfc);

        System.out.println("folioGenerado::"+ folioGenerado);    
        // Se crea una nueva entidad de folio
        // Se utiliza la clase FolioEntity para crear una nueva entidad de folio
        FolioEntity nuevoFolio = new FolioEntity();
        nuevoFolio.setIdTipoFolio(idTipoFolio);// Se asigna el ID del tipo de folio
        nuevoFolio.setFolio(folioGenerado);// Se asigna el nuevo folio generado
        nuevoFolio.setIdConsecutivo(nuevoConsecutivo);// Se asigna el nuevo consecutivo
        nuevoFolio.setAnio(anio);// Se asigna el año actual
        nuevoFolio.setFechaCreacion(new Date());// Se asigna la fecha de creación

        folioRepository.save(nuevoFolio);

        if (ultimoFolioOpt.isEmpty()) {
            // Se actualiza la secuencia de ID para que el siguiente ID sea el máximo actual + 1
            // Se utiliza la función setval para establecer el valor de la secuencia
            entityManager.createNativeQuery("SELECT setval('folio_id_seq', (SELECT MAX(id) FROM folio), true)").executeUpdate();
        }

        return folioGenerado;
    }

  /**
     * Borra los últimos N folios del tipo indicado (N > 0, libre).
     * Criterio de "últimos": id_consecutivo DESC, id DESC.
     *
     * @param tipoId ID del tipo de folio
     * @param rango  cantidad a eliminar (N > 0)
     * @param dryRun si true, no borra; solo devuelve qué borraría
     */
    @Transactional
    public ResultadoBorrado borrarUltimosPorRango(Long tipoId, Integer rango, boolean dryRun) {
        validar(tipoId, rango);

        List<Long> ids = folioRepository.findLastNIdsByTipo(tipoId, rango);

        int afectados;
        if (dryRun || ids.isEmpty()) {
            afectados = ids.size(); // simulación o no hay nada que borrar
        } else {
            // Borrado atómico y eficiente en PostgreSQL
            afectados = folioRepository.deleteLastNByTipo(tipoId, rango);

            // Alternativa JPA pura:
            // folioRepository.deleteAllByIdInBatch(ids);
            // afectados = ids.size();
        }

        return new ResultadoBorrado(tipoId, rango, afectados, ids, dryRun);
    }

    private void validar(Long tipoId, Integer rango) {
        if (tipoId == null)
            throw new IllegalArgumentException("tipoId requerido");
        if (rango == null)
            throw new IllegalArgumentException("rango requerido");
        if (rango <= 0)
            throw new IllegalArgumentException("rango debe ser > 0");

        // (Opcional) Tope de seguridad para ambientes productivos:
        // final int MAX_DELETE = 10_000;
        // if (rango > MAX_DELETE)
        // throw new IllegalArgumentException("rango máximo permitido: " + MAX_DELETE);
    }

    @Getter
    @AllArgsConstructor
    public static class ResultadoBorrado {
        private final Long tipoId;
        private final int solicitado; // N solicitado
        private final int borrados; // filas afectadas (o a borrar si dryRun)
        private final List<Long> ids; // IDs borrados (o candidatos si dryRun)
        private final boolean dryRun; // true = simulación
    }

    public List<TipoFolioEntity> listarTiposFolioUnicos() {
        return tipoFolioRepository.findAll()
                .stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                t -> t.getDescripcion().toLowerCase(), // clave única
                                t -> t,
                                (a, b) -> a // conserva el primero si hay duplicados
                        ),
                        m -> m.values().stream().collect(Collectors.toList())));
    }

}
