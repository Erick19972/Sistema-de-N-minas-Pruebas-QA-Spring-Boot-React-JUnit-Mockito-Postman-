package rh.api.sistema.configuracion.nomina_motor_empleado_oficio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import rh.api.sistema.configuracion.catalogos.parametros_sistema.ParametrosSistemaService;
import rh.api.sistema.configuracion.constantes.ParametrosSistema;
import rh.api.sistema.configuracion.constantes.ParametrosNomina;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.CargaMasivaResponse;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.NominaMotorEmpleadoOficioDTO;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.NominaMotorEmpleadoOficioPensionAlimenticiaDTO;
import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.PensionAlimenticiaBeneficiarioDTO;
import rh.api.sistema.configuracion.nomina_motor_parametro.NominaMotorParametroServiceUmaSalario;

import rh.core.persistence.model.EmpleadoEntity;
import rh.core.persistence.model.EmpleadoOficioPercepcionDTO;
import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.model.NominaMotorBeneficiarioEmpleadoOficioEntity;
import rh.core.persistence.model.NominaMotorBeneficiarioPensionAlimenticiaEntity;
import rh.core.persistence.model.NominaMotorCalculoExtraBeneficiarioEntity;
import rh.core.persistence.model.NominaMotorEmpleadoOficio;
import rh.core.persistence.model.NominaMotorParametroEntity;
import rh.core.persistence.model.ParametrosSistemaEntity;
import rh.core.persistence.repository.EmpleadoRepository;
import rh.core.persistence.repository.NominaMotorBeneficiarioEmpleadoOficioRepository;
import rh.core.persistence.repository.NominaMotorBeneficiarioPensionAlimenticiaRepository;
import rh.core.persistence.repository.NominaMotorCalculoExtraBeneficiarioRepository;
import rh.core.persistence.repository.NominaMotorEmpleadoOficioRepository;
import rh.core.persistence.repository.NominaMotorPerceptionRepository;
import rh.core.persistence.repository.specification.NominaMotorEmpleadoOficioSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NominaMotorEmpleadoOficioService {

    @Autowired
    NominaMotorEmpleadoOficioRepository empleadoOficioRepository;

    @Autowired
    EmpleadoRepository empleadoRepository;

    @Autowired
    NominaMotorPerceptionRepository percepcionRepository;

    @Autowired
    NominaMotorBeneficiarioPensionAlimenticiaRepository beneficiarioPensionRepository;

    @Autowired
    private ParametrosSistemaService parametrosSistemaService;

    @Autowired
    private NominaMotorParametroServiceUmaSalario parametrosNominaSevice;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private Map<String, Integer> loadEmpleadoIdMap(List<String> numerosEmpleados) {
        String sql = "SELECT numero_empleado, id_numero_empleado FROM empleado WHERE numero_empleado IN (:numeros)";
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("numeros", numerosEmpleados);

        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(sql, params);
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String numeroEmpleado = (String) row.get("numero_empleado");
            Integer idEmpleado = (Integer) row.get("id_numero_empleado");
            map.put(numeroEmpleado, idEmpleado);
        }
        return map;
    }

    private Map<String, Long> loadPercepcionIdMap(List<String> clavesEstatales) {
        String sql = "SELECT codigo_estatal, id FROM nomina_motor_percepciones WHERE codigo_estatal IN (:claves) AND tipo <> 'TABULAR'";
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("claves", clavesEstatales);

        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(sql, params);
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String codigoEstatal = (String) row.get("codigo_estatal");
            Long idPercepcion = (Long) row.get("id");
            map.put(codigoEstatal, idPercepcion);
        }
        return map;
    }

    private Set<String> loadExistingRecords() {
        String sql = "SELECT e.numero_empleado, p.codigo_estatal, o.desde, o.hasta " +
                "FROM nomina_motor_empleado_por_oficio o " +
                "JOIN empleado e ON o.empleado_id = e.id_numero_empleado " +
                "JOIN nomina_motor_percepciones p ON o.percepcion_id = p.id";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        Set<String> set = new HashSet<>();
        for (Map<String, Object> row : rows) {
            String numeroEmpleado = (String) row.get("numero_empleado");
            String codigoEstatal = (String) row.get("codigo_estatal");
            Integer desde = (Integer) row.get("desde");
            Integer hasta = (Integer) row.get("hasta");
            String key = numeroEmpleado + "-" + codigoEstatal + "-" + desde + "-" + hasta;
            set.add(key);
        }
        return set;
    }

    // Método de validación de DTO
    private void validarDto(NominaMotorEmpleadoOficioPensionAlimenticiaDTO request) {
        if (request.getEmpleadoId() == null || request.getEmpleadoId().isEmpty()) {
            throw new IllegalArgumentException("El ID de empleado es requerido.");
        }
        if (request.getPercepcion_id() == null || request.getPercepcion_id().isEmpty()) {
            throw new IllegalArgumentException("El ID de percepción es requerido.");
        }
    }

    public NominaMotorEmpleadoOficio createNominaMotorEmpleadoOficio(
            NominaMotorEmpleadoOficioPensionAlimenticiaDTO request) {

        // validacion de datos requeridos
        validarDto(request);

        NominaMotorEmpleadoOficio entity = new NominaMotorEmpleadoOficio();

        // Buscar EmpleadoEntity por ID
       EmpleadoEntity empleado = empleadoRepository.findById(Integer.parseInt(request.getEmpleadoId()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Empleado no encontrado con ID: " + request.getEmpleadoId()));
        entity.setEmpleadoId(empleado);

        // Buscar MotorNominaPercepcionEntity por ID
        MotorNominaPercepcionEntity percepcion = percepcionRepository
                .findById(Long.parseLong(request.getPercepcion_id()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Percepción no encontrada con ID: " + request.getPercepcion_id()));
        entity.setPercepcion_id(percepcion);

        entity.setHasta(request.getHasta());
        entity.setDesde(request.getDesde());
        entity.setMonto(request.getTipo_calculo() == 1 ? request.getMonto() : null);
        entity.setNum_oficio(request.getNum_oficio());
        entity.setOficio(request.getOficio());
        entity.setTipo_calculo(request.getTipo_calculo());

        empleadoOficioRepository.saveAndFlush(entity);

        if (request.getBeneficiario() != null) {
            // almacenamiento del beneficiario 
                NominaMotorBeneficiarioPensionAlimenticiaEntity beneficiario = new NominaMotorBeneficiarioPensionAlimenticiaEntity();
                PensionAlimenticiaBeneficiarioDTO benefDto = request.getBeneficiario();
                
                beneficiario.setRfcBeneficiario(benefDto.getRfc_beneficiario());
                beneficiario.setNumeroCuenta(benefDto.getNumeroCuenta());
                beneficiario.setBanco(benefDto.getBanco());
                beneficiario.setEsNuevo(true);

                if (request.getTipo_calculo() == 2) {
                beneficiario.setIdRegla(benefDto.getIdRegla());
            }
            beneficiario.setEmpleadoPorOficioId(entity.getId());
            beneficiarioPensionRepository.saveAndFlush(beneficiario);
                
        }
        return entity;
    }

    @Transactional
    public NominaMotorEmpleadoOficio updateNominaMotorEmpleadoOficioById(Long id,
            NominaMotorEmpleadoOficioPensionAlimenticiaDTO request) {
                
        NominaMotorEmpleadoOficio entity = empleadoOficioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró Concepto por Id: " + id));

       EmpleadoEntity empleado = empleadoRepository.findById(Integer.parseInt(request.getEmpleadoId()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Empleado no encontrado con ID: " + request.getEmpleadoId()));
        entity.setEmpleadoId(empleado);

        MotorNominaPercepcionEntity percepcion = percepcionRepository
                .findById(Long.parseLong(request.getPercepcion_id()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Percepción no encontrada con ID: " + request.getPercepcion_id()));
        entity.setPercepcion_id(percepcion);

        entity.setHasta(request.getHasta());
        entity.setDesde(request.getDesde());
        entity.setNum_oficio(request.getNum_oficio());
        entity.setOficio(request.getOficio());
        entity.setTipo_calculo(request.getTipo_calculo());
        entity.setMonto(request.getTipo_calculo() == 1 ? request.getMonto() : null);

        empleadoOficioRepository.save(entity);

        Optional<NominaMotorBeneficiarioPensionAlimenticiaEntity> beneficiarioActual = beneficiarioPensionRepository
                .findByEmpleadoPorOficioId(id);
        beneficiarioActual.ifPresent(beneficiarioPensionRepository::delete);

        if (request.getBeneficiario() != null) {
            NominaMotorBeneficiarioPensionAlimenticiaEntity beneficiario = new NominaMotorBeneficiarioPensionAlimenticiaEntity();
            PensionAlimenticiaBeneficiarioDTO benefDto = request.getBeneficiario();

            beneficiario.setRfcBeneficiario(benefDto.getRfc_beneficiario());
            beneficiario.setNumeroCuenta(benefDto.getNumeroCuenta());
            beneficiario.setBanco(benefDto.getBanco());
            beneficiario.setEsNuevo(benefDto.getEsNuevo());

            if (request.getTipo_calculo() == 2) {
                beneficiario.setIdRegla(benefDto.getIdRegla());
            }
            beneficiario.setEmpleadoPorOficioId(entity.getId());
            beneficiarioPensionRepository.save(beneficiario);
        }

        return entity;
    }

    public NominaMotorEmpleadoOficio getNominaMotorEmpleadoOficioById(Long id) {
        return empleadoOficioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("no se encontró Concepto por Id: " + id));
    }

    public NominaMotorEmpleadoOficioPensionAlimenticiaDTO getDTOEmpleadoOficioById(Long id) {

        NominaMotorEmpleadoOficioPensionAlimenticiaDTO salida = new NominaMotorEmpleadoOficioPensionAlimenticiaDTO();

       NominaMotorEmpleadoOficio empleOfici = empleadoOficioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID no localizado EmpleadoOficio: " + id));

        salida.setDesde(empleOfici.getDesde());
        salida.setHasta(empleOfici.getHasta());
        salida.setMonto(empleOfici.getMonto());
        salida.setOficio(empleOfici.getOficio());
        salida.setEmpleadoId(empleOfici.getEmpleadoId().getIdNumeroEmpleado().toString());
        salida.setPercepcion_id(Long.toString(empleOfici.getPercepcion_id().getId()));
        salida.setTipo_calculo(empleOfici.getTipo_calculo());
        salida.setNum_oficio(empleOfici.getNum_oficio());

        Optional<NominaMotorBeneficiarioPensionAlimenticiaEntity> beneficiarioDB = beneficiarioPensionRepository
                .findByEmpleadoPorOficioId(id);

        if (beneficiarioDB.isPresent()) {
            PensionAlimenticiaBeneficiarioDTO benefTmp = new PensionAlimenticiaBeneficiarioDTO();
            NominaMotorBeneficiarioPensionAlimenticiaEntity beneficiario = beneficiarioDB.get();

            benefTmp.setId((int) beneficiario.getId());
            benefTmp.setEsNuevo(beneficiario.getEsNuevo());
            benefTmp.setRfc_beneficiario(beneficiario.getRfcBeneficiario());
            benefTmp.setBanco(beneficiario.getBanco());
            benefTmp.setNumeroCuenta(beneficiario.getNumeroCuenta());
            benefTmp.setIdRegla(beneficiario.getIdRegla());

            salida.setBeneficiario(benefTmp);
        }
        return salida;
    }

    public Page<EmpleadoOficioPercepcionDTO> getAllNominaMotorEmpleadoOficio(
            String rfc,
            String nombreCompleto,
            Integer desde,
            Integer hasta,
            String cveEstatal,
            String descripcion,
            String numeroEmpleado,
            Pageable pageable) {

        Page<NominaMotorEmpleadoOficio> entitiesPage = empleadoOficioRepository.findAll(
                NominaMotorEmpleadoOficioSpecification.withFilters(rfc, nombreCompleto, desde, hasta, cveEstatal,
                        descripcion, numeroEmpleado),
                pageable);

        List<EmpleadoOficioPercepcionDTO> dtos = entitiesPage.getContent().stream()
                .map(entity -> new EmpleadoOficioPercepcionDTO() {
                    @Override
                    public Long getId() {
                        return entity.getId();
                    }

                    @Override
                    public Double getMonto() {
                        return entity.getMonto();
                    }

                    @Override
                    public String getOficio() {
                        return entity.getOficio();
                    }

                    @Override
                    public Integer getEmpleadoId() {
                        return entity.getEmpleadoId() != null ? entity.getEmpleadoId().getIdNumeroEmpleado() : null;
                    }

                    @Override
                    public Long getPercepcionId() {
                        return entity.getPercepcion_id() != null ? entity.getPercepcion_id().getId() : null;
                    }

                    @Override
                    public Integer getTipoCalculo() {
                        return entity.getTipo_calculo();
                    }

                    @Override
                    public String getNumOficio() {
                        return entity.getNum_oficio();
                    }

                    @Override
                    public Integer getDesde() {
                        return entity.getDesde();
                    }

                    @Override
                    public Integer getHasta() {
                        return entity.getHasta();
                    }

                    @Override
                    public String getNumeroEmpleado() {
                        return entity.getEmpleadoId() != null ? entity.getEmpleadoId().getNumeroEmpleado() : null;
                    }

                    @Override
                    public String getRfc() {
                        return entity.getEmpleadoId() != null && entity.getEmpleadoId().getPersona() != null
                                ? entity.getEmpleadoId().getPersona().getRfc()
                                : null;
                    }

                    @Override
                    public String getNombre() {
                        return entity.getEmpleadoId() != null && entity.getEmpleadoId().getPersona() != null
                                ? entity.getEmpleadoId().getPersona().getNombre()
                                : null;
                    }

                    @Override
                    public String getPrimerApellido() {
                        return entity.getEmpleadoId() != null && entity.getEmpleadoId().getPersona() != null
                                ? entity.getEmpleadoId().getPersona().getPrimerApellido()
                                : null;
                    }

                    @Override
                    public String getSegundoApellido() {
                        return entity.getEmpleadoId() != null && entity.getEmpleadoId().getPersona() != null
                                ? entity.getEmpleadoId().getPersona().getSegundoApellido()
                                : null;
                    }

                    @Override
                    public String getCodigoEstatal() {
                        return entity.getPercepcion_id() != null ? entity.getPercepcion_id().getCodigoEstatal() : null;
                    }

                    @Override
                    public String getCodigoFederal() {
                        return entity.getPercepcion_id() != null ? entity.getPercepcion_id().getCodigoFederal() : null;
                    }

                    @Override
                    public String getDescripcion() {
                        return entity.getPercepcion_id() != null ? entity.getPercepcion_id().getDescripcion() : null;
                    }
                })
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, entitiesPage.getTotalElements());
    }

    public NominaMotorEmpleadoOficio deleteNominaMotorEmpleadoOficioById(Long id) {
        NominaMotorEmpleadoOficio entity = empleadoOficioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró Concepto por Id: " + id));

        Optional<NominaMotorBeneficiarioPensionAlimenticiaEntity> beneficiario = beneficiarioPensionRepository
                .findByEmpleadoPorOficioId(id);
        beneficiario.ifPresent(beneficiarioPensionRepository::delete);

     empleadoOficioRepository.delete(entity);
        return entity;
    }

    @Transactional
    public CargaMasivaResponse cargaMasiva(List<NominaMotorEmpleadoOficioDTO> dtos) throws SQLException {
        int totalInsertados = 0;
        NominaMotorParametroEntity percepcionesExcluidasData = null;

        List<NominaMotorEmpleadoOficioDTO> registrosExcluidos = new ArrayList<>();
        List<NominaMotorEmpleadoOficioDTO> registrosDuplicados = new ArrayList<>();
        List<NominaMotorEmpleadoOficioDTO> registrosOmitidosPorEmpleado = new ArrayList<>();
        List<NominaMotorEmpleadoOficioDTO> registrosOmitidosPorPercepcion = new ArrayList<>();
        List<NominaMotorEmpleadoOficioDTO> registrosOmitidosPorAmbos = new ArrayList<>();

        Map<String, Integer> omitidosPorEmpleado = new HashMap<>();
        Map<String, Integer> omitidosPorPercepcion = new HashMap<>();

        try {
            percepcionesExcluidasData = parametrosNominaSevice
                    .obtenerPorId(ParametrosNomina.CLAVES_ESTATALES_EXCLUIDAS_CARGA_MASIVA.getId()).orElse(null);
        } catch (Exception e) {
            log.error("No se pudo cargar el parámetro de sistema para percepciones excluidas.", e);
        }

        Set<String> percepcionesExcluidas = new HashSet<>();
        if (percepcionesExcluidasData != null && percepcionesExcluidasData.getValor() != null) {
            String valoresDesdeDB = percepcionesExcluidasData.getValor();
            percepcionesExcluidas = Arrays.stream(valoresDesdeDB.split(","))
                    .map(String::trim)
                    .collect(Collectors.toSet());
        }

        List<String> numerosEmpleados = dtos.stream()
                .map(NominaMotorEmpleadoOficioDTO::getEmpleadoId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Integer> empleadoIdMap = loadEmpleadoIdMap(numerosEmpleados);

        List<String> clavesEstatales = dtos.stream()
                .map(NominaMotorEmpleadoOficioDTO::getPercepcion_id)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Long> percepcionIdMap = loadPercepcionIdMap(clavesEstatales);

        Set<String> existingRecords = loadExistingRecords();
        List<Object[]> batchParams = new ArrayList<>();

        for (NominaMotorEmpleadoOficioDTO dto : dtos) {
            String codigoEstatal = dto.getPercepcion_id();
            String empleadoId = dto.getEmpleadoId();

            if (percepcionesExcluidas.contains(codigoEstatal)) {
                omitidosPorPercepcion.merge(codigoEstatal, 1, Integer::sum);
                registrosExcluidos.add(dto);
                continue;
            }

            String recordKey = empleadoId + "-" + codigoEstatal + "-" + dto.getDesde() + "-" + dto.getHasta();
            if (existingRecords.contains(recordKey)) {
                registrosDuplicados.add(dto);
                continue;
            }

            boolean empleadoExiste = empleadoIdMap.containsKey(empleadoId);
            boolean percepcionExiste = percepcionIdMap.containsKey(codigoEstatal);

            if (empleadoExiste && percepcionExiste) {
                batchParams.add(new Object[] {
                        empleadoIdMap.get(empleadoId),
                        percepcionIdMap.get(codigoEstatal),
                        dto.getDesde(),
                        dto.getHasta(),
                        dto.getMonto(),
                        dto.getOficio(),
                        dto.getNum_oficio(),
                        dto.getTipo_calculo()
                });
                existingRecords.add(recordKey);
            } else {
                if (!empleadoExiste && !percepcionExiste) {
                    registrosOmitidosPorAmbos.add(dto);
                    omitidosPorEmpleado.merge(empleadoId, 1, Integer::sum);
                    omitidosPorPercepcion.merge(codigoEstatal, 1, Integer::sum);
                } else if (!empleadoExiste) {
                    registrosOmitidosPorEmpleado.add(dto);
                    omitidosPorEmpleado.merge(empleadoId, 1, Integer::sum);
                } else {
                    registrosOmitidosPorPercepcion.add(dto);
                    omitidosPorPercepcion.merge(codigoEstatal, 1, Integer::sum);
                }
            }
        }

        if (!batchParams.isEmpty()) {
            int[] results = jdbcTemplate.batchUpdate(
                    "INSERT INTO nomina_motor_empleado_por_oficio (empleado_id, percepcion_id, desde, hasta, monto, oficio, num_oficio, tipo_calculo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    batchParams);
            totalInsertados = Arrays.stream(results).sum();
        }

        int totalOmitidos = registrosExcluidos.size() + registrosDuplicados.size() +
                registrosOmitidosPorEmpleado.size() + registrosOmitidosPorPercepcion.size() +
                registrosOmitidosPorAmbos.size();

        CargaMasivaResponse response = new CargaMasivaResponse();
        response.setTotalInsertados(totalInsertados);
        response.setTotalOmitidos(totalOmitidos);
        response.setRegistrosExcluidosPorCodigo(registrosExcluidos);
        response.setRegistrosDuplicados(registrosDuplicados);
        response.setOmitidosPorEmpleado(registrosOmitidosPorEmpleado);
        response.setOmitidosPorPercepcion(registrosOmitidosPorPercepcion);
        response.setOmitidosPorAmbos(registrosOmitidosPorAmbos);
        response.setConteoOmitidosPorEmpleado(omitidosPorEmpleado);
        response.setConteoOmitidosPorPercepcion(omitidosPorPercepcion);

        return response;
    }

    public List<NominaMotorEmpleadoOficioDTO> getNominaMotorEmpleadoOficioByEmpleadoId(Integer empleadoId) {
        List<NominaMotorEmpleadoOficio> entities = empleadoOficioRepository
                .findAllByEmpleadoId_IdNumeroEmpleado(empleadoId);
        return entities.stream().map(entity -> {
            NominaMotorEmpleadoOficioDTO dto = new NominaMotorEmpleadoOficioDTO();
            dto.setDesde(entity.getDesde());
            dto.setHasta(entity.getHasta());
            dto.setMonto(entity.getMonto());
            dto.setOficio(entity.getOficio());
            dto.setNum_oficio(entity.getNum_oficio());
            dto.setTipo_calculo(entity.getTipo_calculo());
            dto.setEmpleadoId(
                    entity.getEmpleadoId() != null ? String.valueOf(entity.getEmpleadoId().getIdNumeroEmpleado())
                            : null);
            dto.setPercepcion_id(
                    entity.getPercepcion_id() != null ? String.valueOf(entity.getPercepcion_id().getId()) : null);
            return dto;
        }).collect(Collectors.toList());
    }
}