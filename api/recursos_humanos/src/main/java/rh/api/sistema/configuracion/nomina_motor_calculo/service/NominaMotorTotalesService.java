package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPQLQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesConceptosTrazaEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.QNominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.QNominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.ConceptoDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaMotorTotalesDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.TotalesAgrupadosDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorTotalesMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.model.ResultadoNomina;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorTotalesConceptosRepository;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorTotalesRepository;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.NominaMotorTotalesPredicateBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominaMotorTotalesService {
    private final NominaMotorTotalesRepository totalesRepo;
    private final NominaMotorTotalesConceptosRepository conceptoRepo;
    private final NominaMotorTotalesMapper mapper;
    private final JdbcTemplate jdbcTemplate;
    private final JPAQueryFactory queryFactory;
    @Transactional(readOnly = true)
    public List<NominaMotorTotalesDTO> findAllByJobId(String jobId) {
        return totalesRepo.findByJobId(jobId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional
    public void persistirCalculoNomina(ResultadoNomina resultadoNomina,boolean reprocesamiento,Integer quincena) {

    
         // 1. Construir y persistir el total nuevo
        NominaMotorTotalesEntity totales = construirTotales(resultadoNomina,quincena);
     
        totalesRepo.save(totales);

         // 2. Construir percepciones y deducciones
        List<NominaMotorTotalesConceptosEntity> conceptos = new ArrayList<>();
        conceptos.addAll(construirConceptos(resultadoNomina.getPercepciones(), TipoConcepto.PERCEPCION, totales,quincena));
        conceptos.addAll(construirConceptos(resultadoNomina.getDeducciones(), TipoConcepto.DEDUCCION, totales,quincena));
        conceptos.addAll(construirConceptos(resultadoNomina.getPercepcionesNoVisiblesRecibo(), TipoConcepto.PERCEPCION, totales,quincena));

        // 3. Guardar conceptos en batch
        guardarConceptosBatch(conceptos, resultadoNomina.getJobId());

    }

    private NominaMotorTotalesEntity construirTotales(ResultadoNomina resultadoNomina, Integer quincena) {
        NominaMotorTotalesEntity totales = new NominaMotorTotalesEntity();
        totales.setTotalDeducciones(resultadoNomina.getTotalDeducciones());
        totales.setTotalPercepciones(resultadoNomina.getTotalPercepciones());
        totales.setTotalNeto(resultadoNomina.getNeto());
        totales.setJobId(resultadoNomina.getJobId());
        totales.setSubjobid(resultadoNomina.getSubJobId());
        totales.setEmpleadoId(resultadoNomina.getPlaza().getEmpleadoId());
        totales.setPlazaId(resultadoNomina.getPlaza().getPlazaId());
        totales.setFechaHoraRegistro(LocalDateTime.now());

        totales.setNumeroEmpleado(resultadoNomina.getPlaza().getNumeroEmpleado());
        totales.setClaveCct(resultadoNomina.getPlaza().getClaveCct());
        totales.setRfc(resultadoNomina.getPlaza().getRfc());
        totales.setNombre(resultadoNomina.getPlaza().getNombre());
        totales.setPrimerApellido(resultadoNomina.getPlaza().getPrimerApellido());
        totales.setSegundoApellido(resultadoNomina.getPlaza().getSegundoApellido());
        totales.setEmail(resultadoNomina.getPlaza().getEmail());
        totales.setNss(resultadoNomina.getPlaza().getNss());
        totales.setCurp(resultadoNomina.getPlaza().getCurp());
        totales.setDescPuesto(resultadoNomina.getPlaza().getDescPuesto());
        totales.setDescClaveFederal(resultadoNomina.getPlaza().getDescClaveFederal());
        totales.setDescCategoria(resultadoNomina.getPlaza().getDescCategoria());
        totales.setDesde(quincena);
        totales.setHasta(quincena);
        totales.setStatus(NominaStatus.PRE_NOMINA);
        totales.setCuentaClabe(resultadoNomina.getPlaza().getCuentaClabe());
        totales.setBanco(resultadoNomina.getPlaza().getBanco() );
        totales.setCodigoPostal(resultadoNomina.getPlaza().getCodigoPostal() );
        totales.setTipoEmpleado(resultadoNomina.getPlaza().getTipoEmpleado() );
        totales.setRegion(resultadoNomina.getPlaza().getRegion() );
        totales.setHabilitado(resultadoNomina.getPlaza().getHabilitado() );
        totales.setZonaEscolar(resultadoNomina.getPlaza().getZonaEscolar() );
        totales.setCctZona(resultadoNomina.getPlaza().getCctZona() );
        totales.setCctRegion(resultadoNomina.getPlaza().getCctRegion() );
        totales.setNombreModelo(resultadoNomina.getPlaza().getNombreModelo() );
        totales.setSubNombreModelo(resultadoNomina.getPlaza().getSubNombreModelo() );
        boolean hayTrazas =
        tieneTrazas(resultadoNomina.getPercepciones()) ||
        tieneTrazas(resultadoNomina.getDeducciones()) ||
        tieneTrazas(resultadoNomina.getPercepcionesNoVisiblesRecibo());
        if (hayTrazas) {
            totales.setTraceLog(resultadoNomina.getTraceLog());
        }
        return totales;
    }

    private static boolean tieneTrazas(List<ConceptoDTO> lista) {
        if (lista == null || lista.isEmpty()) return false;
    
        for (ConceptoDTO c : lista) {
            if (c != null && c.getTraces() != null && !c.getTraces().isEmpty()) {
                return true; // detecta la primera traza
            }
        }
        return false;
    }

    private List<NominaMotorTotalesConceptosEntity> construirConceptos(List<ConceptoDTO> conceptosDTO,
            TipoConcepto tipo, NominaMotorTotalesEntity totales, Integer quincena) {
        List<NominaMotorTotalesConceptosEntity> conceptos = new ArrayList<>();
        for (ConceptoDTO dto : conceptosDTO) {
            NominaMotorTotalesConceptosEntity concepto = new NominaMotorTotalesConceptosEntity();
            concepto.setClaveEstatal(dto.getCodigoEstatal());
            concepto.setClaveFederal(dto.getCodigoFederal());
            concepto.setDescripcion(dto.getDescripcion());
            concepto.setMonto(dto.getMonto());
            concepto.setTipoConcepto(tipo);
            concepto.setTotalesNomina(totales);
            concepto.setDesde(dto.getDesde());
            concepto.setHasta(dto.getHasta());
            concepto.setVisibleRecibo(dto.getVisibleRecibo());
            concepto.setStatus(NominaStatus.PRE_NOMINA);
            concepto.setJobId(totales.getJobId());
            concepto.setPeriodoAplicacion(quincena);

            List<NominaMotorTotalesConceptosTrazaEntity> trazas = new ArrayList<>();

            if (dto.getTraces() != null && !dto.getTraces().isEmpty()) {
                for (String trazaStr : dto.getTraces()) {
                    NominaMotorTotalesConceptosTrazaEntity traza = new NominaMotorTotalesConceptosTrazaEntity();
                    traza.setTraceLog(trazaStr);
                    trazas.add(traza);
                }
            }
        
            concepto.setTrazas(trazas);

            conceptos.add(concepto);
        }
        return conceptos;
    }

    public List<TotalesAgrupadosDTO> findTotalsGroupedByCveEstatal(String jobId) {
        return conceptoRepo.findTotalsGroupedByCveEstatal(jobId);
    }


   

    private void guardarConceptosBatch(List<NominaMotorTotalesConceptosEntity> conceptos, String jobId) {
        int batchSize = NominaConstants.TAMANIO_SUBLOTE;
        for (int i = 0; i < conceptos.size(); i += batchSize) {
            int end = Math.min(i + batchSize, conceptos.size());
            List<NominaMotorTotalesConceptosEntity> sublist = conceptos.subList(i, end);
            persistirConceptosTrazasFuncion(sublist);
        }
    }

    private void persistirConceptos(List<NominaMotorTotalesConceptosEntity> sublist,String sql){
        jdbcTemplate.batchUpdate(sql,

        new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int j) throws SQLException {
                NominaMotorTotalesConceptosEntity c = sublist.get(j);
                ps.setLong(1, c.getTotalesNomina().getId());
                ps.setString(2, c.getTipoConcepto().getCodigo());
                ps.setString(3, c.getClaveEstatal());
                ps.setString(4, c.getClaveFederal());
                ps.setString(5, c.getDescripcion());
                ps.setBigDecimal(6, c.getMonto());
                ps.setInt(7, c.getDesde());
                ps.setInt(8, c.getHasta());
                ps.setBoolean(9, c.getVisibleRecibo());
                ps.setString(10, c.getStatus().toString());
                ps.setString(11, c.getJobId().toString());
                ps.setInt(12, c.getPeriodoAplicacion());
            }

            @Override
            public int getBatchSize() {
                return sublist.size();
            }
        });
    }
    private void persistirConceptosTrazas(List<NominaMotorTotalesConceptosEntity> sublist ,int batchSize,String sql ){
        List<Long> generatedIds = new ArrayList<>();
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.batchUpdate(
            // PreparedStatementCreator
            con -> con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS),

            new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int j) throws SQLException {
                    NominaMotorTotalesConceptosEntity c = sublist.get(j);
                    ps.setLong(1, c.getTotalesNomina().getId());
                    ps.setString(2, c.getTipoConcepto().getCodigo());
                    ps.setString(3, c.getClaveEstatal());
                    ps.setString(4, c.getClaveFederal());
                    ps.setString(5, c.getDescripcion());
                    ps.setBigDecimal(6, c.getMonto());
                    ps.setInt(7, c.getDesde());
                    ps.setInt(8, c.getHasta());
                    ps.setBoolean(9, c.getVisibleRecibo());
                    ps.setString(10, c.getStatus().toString());
                    ps.setString(11, c.getJobId().toString());
                    ps.setInt(12, c.getPeriodoAplicacion());
                }
    
                @Override
                public int getBatchSize() {
                    return sublist.size();
                }
            },
    
            keyHolder
        );
    
        generatedIds = keyHolder.getKeyList().stream()
        .map(m -> ((Number) m.get("id")).longValue())
        .collect(Collectors.toList());
       
        if (generatedIds.size() != sublist.size()) {
            throw new IllegalStateException("Número de IDs generados no coincide con los conceptos insertados");
        }
         
        //Vincular los IDs generados con sus trazas
        List<NominaMotorTotalesConceptosTrazaEntity> trazas = new ArrayList<>();

        for (int j = 0; j < sublist.size(); j++) {
            NominaMotorTotalesConceptosEntity concepto = sublist.get(j);
            Long conceptoId = generatedIds.get(j);
            concepto.setId(conceptoId);

            if (concepto.getTrazas() != null && !concepto.getTrazas().isEmpty()) {
                for (NominaMotorTotalesConceptosTrazaEntity t : concepto.getTrazas()) {
                    t.setConcepto(concepto);
                    trazas.add(t);
                }
            }
        }

        //Insertar las trazas asociadas
        if (!trazas.isEmpty()) {

            for (int k = 0; k < trazas.size(); k += batchSize) {
                int endTrazas = Math.min(k + batchSize, trazas.size());
                List<NominaMotorTotalesConceptosTrazaEntity> subTrazas = trazas.subList(k, endTrazas);
                jdbcTemplate.batchUpdate(NominaConstants.INSERT_NOMINA_MOTOR_TOTALES_CONCEPTOS_TRAZA, new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement ps, int idx) throws SQLException {
                        NominaMotorTotalesConceptosTrazaEntity t = subTrazas.get(idx);
                        ps.setLong(1, t.getConcepto().getId());
                        ps.setString(2, t.getTraceLog());
                        ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                    }

                    @Override
                    public int getBatchSize() {
                        return subTrazas.size();
                    }
                });
            }
        }
    }

    private void persistirConceptosTrazasFuncion(List<NominaMotorTotalesConceptosEntity> sublist ){

        jdbcTemplate.batchUpdate(NominaConstants.INSERT_NOMINA_MOTOR_TOTALES_CONCEPTOS_Y_TRAZA,

        new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int j) throws SQLException {
                NominaMotorTotalesConceptosEntity c = sublist.get(j);
                ps.setLong(1, c.getTotalesNomina().getId());
                ps.setString(2, c.getTipoConcepto().getCodigo());
                ps.setString(3, c.getClaveEstatal());
                ps.setString(4, c.getClaveFederal());
                ps.setString(5, c.getDescripcion());
                ps.setBigDecimal(6, c.getMonto());
                ps.setInt(7, c.getDesde());
                ps.setInt(8, c.getHasta());
                ps.setBoolean(9, c.getVisibleRecibo());
                ps.setString(10, c.getStatus().toString());
                ps.setString(11, c.getJobId().toString());
                ps.setInt(12, c.getPeriodoAplicacion());
       
                List<String> logs = c.getTrazas() != null
                        ? c.getTrazas()
                            .stream()
                            .map(NominaMotorTotalesConceptosTrazaEntity::getTraceLog) // extrae el texto
                            .filter(Objects::nonNull)
                            .toList()
                        : List.of();

                String[] trazasArray = logs.toArray(new String[0]);

                ps.setArray(13, ps.getConnection().createArrayOf("text", trazasArray));

            }

            @Override
            public int getBatchSize() {
                return sublist.size();
            }
        });

    }

    public List<NominaMotorTotalesEntity> buscarPorJobEmpleadoPlaza(String jobId, Long empleadoId, Long plazaId) {
        return totalesRepo.findByJobIdAndEmpleadoIdAndPlazaId(jobId, empleadoId, plazaId);
    }

    public Page<NominaMotorTotalesDTO> buscarPorFiltros(FiltrosBusquedaRequest filtros,Pageable pageable) {
        QNominaMotorTotalesEntity qTotales = QNominaMotorTotalesEntity.nominaMotorTotalesEntity;
        QNominaMotorTotalesConceptosEntity qConceptos = QNominaMotorTotalesConceptosEntity.nominaMotorTotalesConceptosEntity;

        Predicate predicate = NominaMotorTotalesPredicateBuilder.build(filtros, qTotales, qConceptos);

        JPQLQuery<NominaMotorTotalesEntity> query = queryFactory
                .selectFrom(qTotales)
                .leftJoin(qTotales.conceptos, qConceptos).fetchJoin()
                .where(predicate)
                .distinct()
                ;

        QueryResults<NominaMotorTotalesEntity> result = query
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetchResults();

        List<NominaMotorTotalesDTO> dtos =  result.getResults().stream()
            .map(mapper::toDto)
            .toList();

        return new PageImpl<>(dtos, pageable, result.getTotal());
    }


    @Transactional
    public int actualizarStatusTotales(Long id, NominaStatus status) {
        return totalesRepo.updateStatusById(id, status);
    }

    @Transactional
    public int actualizarStatusTotalesPorJobId(String jobId, NominaStatus status) {
        return totalesRepo.updateStatusByJobId(jobId, status);
    }
    @Transactional
    public int actualizarStatusTotales(Collection<Long> ids, NominaStatus status) {
        if (ids == null || ids.isEmpty()) return 0;
        return totalesRepo.updateStatusByIdIn(ids, status);
    }

    @Transactional
    public int actualizarStatusConceptos(Long id, NominaStatus status) {
        return conceptoRepo.updateStatusById(id, status);
    }

    @Transactional
    public int actualizarStatusConceptosPorJobId(String jobId, NominaStatus status) {
        return conceptoRepo.updateStatusByJobId(jobId, status);
    }

    @Transactional
    public int actualizarStatusConceptos(Collection<Long> ids, NominaStatus status) {
        if (ids == null || ids.isEmpty()) return 0;
        return conceptoRepo.updateStatusByIdIn(ids, status);
    }

    @Transactional
    public void eliminarTotalesByJobId(String jobId) {
        log.debug("Eliminando conceptos de nómina para jobId={}", jobId);
        int conceptosEliminados = conceptoRepo.deleteByJobId(jobId);
        log.debug("Conceptos eliminados: {}", conceptosEliminados);

        log.debug("Eliminando totales de nómina para jobId={}", jobId);
        int totalesEliminados = totalesRepo.deleteByJobId(jobId);
        log.debug("Totales eliminados: {}", totalesEliminados);

    }


    @Transactional
    public void eliminarTotalesByListEmpleados(String jobId,List<EmpleadoNominaDTO> empleados) {


        if (empleados == null || empleados.isEmpty()) {
            return;
        }

         // Armar bloque VALUES
         String values = empleados.stream()
         .map(e -> "(" + e.getIdEmpleado() + "," + e.getIdPlaza() + ")")
         .collect(Collectors.joining(", "));

         String sql =
         "SELECT e.* " +
         "FROM nomina_motor_totales e " +
         "WHERE e.job_id = ? " +
         "AND EXISTS (" +
         "   SELECT 1 " +
         "   FROM (VALUES " + values + ") AS v(empleado_id, plaza_id) " +
         "   WHERE v.empleado_id = e.empleado_id " +
         "   AND v.plaza_id = e.plaza_id" +
         ")";
    
        List<NominaMotorTotalesEntity> totalesEntities = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(NominaMotorTotalesEntity.class), jobId);
        
        List<Long> ids = totalesEntities.stream()
         .map(NominaMotorTotalesEntity::getId)
         .toList();
        
        totalesEntities.clear();
        int chunkSize = 1000;

        for (int i = 0; i < ids.size(); i += chunkSize) {
            List<Long> subList = ids.subList(i, Math.min(i + chunkSize, ids.size()));
    
            String idsStr = subList.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
    
            // Borrar primero los conceptos ligados
            jdbcTemplate.update("DELETE FROM nomina_motor_totales_conceptos WHERE totales_nomina_id IN (" + idsStr + ")");
    
            // Borrar después los totales
            jdbcTemplate.update("DELETE FROM nomina_motor_totales WHERE id IN (" + idsStr + ")");
        }
    }

}
