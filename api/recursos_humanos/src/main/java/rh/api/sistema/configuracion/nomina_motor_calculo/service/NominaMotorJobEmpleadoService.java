package rh.api.sistema.configuracion.nomina_motor_calculo.service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaConstants;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorJobEmpleadoEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.EmpleadoNominaDTO;
import rh.api.sistema.configuracion.nomina_motor_calculo.mapper.NominaMotorJobEmpleadoMapper;
import rh.api.sistema.configuracion.nomina_motor_calculo.repository.NominaMotorJobEmpleadoRepository;
import rh.api.sistema.configuracion.nomina_motor_calculo.util.JpaInsertSqlBuilder;

@Service
@RequiredArgsConstructor
public class NominaMotorJobEmpleadoService {

    private final NominaMotorJobEmpleadoRepository repository;
    private final JdbcTemplate jdbcTemplate;
    private final NominaMotorJobEmpleadoMapper nominaMotorJobEmpleadoMapper;
    /**
     * Guarda la lista de empleados asociados a un jobId.
     */
    @Transactional
    public void guardarEmpleadosPorJobId(String jobId, List<EmpleadoNominaDTO> empleados) {
        String sql= JpaInsertSqlBuilder.buildInsertSql(NominaMotorJobEmpleadoEntity.class);
        jdbcTemplate.batchUpdate(
                sql,
                new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement ps, int i) throws SQLException {
                        EmpleadoNominaDTO empleado = empleados.get(i);
                        ps.setString(1, jobId);
                        ps.setLong(2, empleado.getIdEmpleado());
                        ps.setLong(3, empleado.getIdPlaza());
                    }

                    @Override
                    public int getBatchSize() {
                        return empleados.size();
                    }
                });
    }

    /**
     * Obtiene la lista de DTOs por jobId.
     */
    public List<EmpleadoNominaDTO> findEmpleadosByJobId(String jobId) {
        int page = 0;
        int size = NominaConstants.TAMANIO_SUBLOTE;
        
        List<EmpleadoNominaDTO> resultado = new ArrayList<>();
        Page<NominaMotorJobEmpleadoEntity> empleadosPage;

        do {
            empleadosPage = repository.findByJobId(jobId, PageRequest.of(page, size));
            resultado.addAll(
                empleadosPage.stream()
                    .map(e -> {
                        EmpleadoNominaDTO dto = new EmpleadoNominaDTO();
                        dto.setIdEmpleado(e.getIdEmpleado());
                        dto.setIdPlaza(e.getIdPlaza());
                        return dto;
                    })
                    .collect(Collectors.toList())
            );
            page++;
        } while (!empleadosPage.isEmpty());
        return resultado;
    }

    /**
     * Elimina todos los empleados asociados a un jobId.
     */
    @Transactional
    public void eliminarEmpleadosPorJobId(String jobId) {
        repository.deleteByJobId(jobId);
    }

    public int countEmpleadosByJobId(String jobId) {
        return repository.countByJobId(jobId);
    }


    public List<EmpleadoNominaDTO> reprocesoEmpleados(
            String jobId, List<EmpleadoNominaDTO> empleados) {


        if (empleados == null || empleados.isEmpty()) {
            return Collections.emptyList();
        }

         // Armar bloque VALUES
         String values = empleados.stream()
         .map(e -> "(" + e.getIdEmpleado() + "," + e.getIdPlaza() + ")")
         .collect(Collectors.joining(", "));

         String sql =
         "SELECT e.* " +
         "FROM nomina_motor_job_empleado e " +
         "WHERE e.jobid = ? " +
         "AND EXISTS (" +
         "   SELECT 1 " +
         "   FROM (VALUES " + values + ") AS v(id_empleado, id_plaza) " +
         "   WHERE v.id_empleado = e.id_empleado " +
         "   AND v.id_plaza = e.id_plaza" +
         ")";

         List<NominaMotorJobEmpleadoEntity> entities = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(NominaMotorJobEmpleadoEntity.class), jobId);
         return nominaMotorJobEmpleadoMapper.toDtoList(entities);
    }

    public int countReprocesoEmpleados(
        String jobId, List<EmpleadoNominaDTO> empleados) {

        if (empleados == null || empleados.isEmpty()) {
            return 0;
        }

         // Armar bloque VALUES
         String values = empleados.stream()
         .map(e -> "(" + e.getIdEmpleado() + "," + e.getIdPlaza() + ")")
         .collect(Collectors.joining(", "));

         String sql =
         "SELECT COUNT(*) " +
         "FROM nomina_motor_job_empleado e " +
         "WHERE e.jobid = ? " +
         "AND EXISTS (" +
         "   SELECT 1 " +
         "   FROM (VALUES " + values + ") AS v(id_empleado, id_plaza) " +
         "   WHERE v.id_empleado = e.id_empleado " +
         "   AND v.id_plaza = e.id_plaza" +
         ")";

        return jdbcTemplate.queryForObject(sql, Integer.class, jobId);
    }

}
