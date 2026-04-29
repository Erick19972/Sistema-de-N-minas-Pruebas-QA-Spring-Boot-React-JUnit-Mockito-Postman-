package rh.api.sistema.configuracion.proceso_nomina;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.proceso_nomina.Dtos.EmpleadoFiltroDto;
import rh.core.persistence.repository.ProcesoNominaRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProcesoNominaService {

    private final ProcesoNominaRepository repo;

    public ProcesoNominaService(ProcesoNominaRepository repo) {
        this.repo = repo;
    }

    public List<EmpleadoFiltroDto> getEmpleadosConFiltros(
            Integer idRegistroEmpleado,
            String  numeroEmpleado,
            String rfc,
            String nombre,
            String primerApellido,
            String segundoApellido,
            String curp,
            String claveCct,
            String centroTrabajo,
            String plazaPresupuestal,
            String claveFederal,
            String puesto,
            String categoria,
            Integer modeloId,
            String modeloNombre,
            String codigoPago,
            String unidad,
            String subUnidad,
            Integer horas
    ) {
        List<Object[]> rows = repo.findEmpleadosConFiltrosNative( idRegistroEmpleado,
                numeroEmpleado, rfc, nombre, primerApellido, segundoApellido,
                curp, claveCct, centroTrabajo, plazaPresupuestal, claveFederal,
                puesto, categoria, modeloId, modeloNombre,
                codigoPago, unidad, subUnidad, horas
        );

        List<EmpleadoFiltroDto> lista = new ArrayList<>(rows.size());
        for (Object[] r : rows) {
            EmpleadoFiltroDto dto = new EmpleadoFiltroDto();
            if (r[0] instanceof Number) dto.setIdRegistroEmpleado(((Number) r[0]).intValue());
            dto.setNumeroEmpleado((String)      r[1]);
            dto.setRfc((String)                 r[2]);
            dto.setNombre((String)              r[3]);
            dto.setPrimerApellido((String)      r[4]);
            dto.setSegundoApellido((String)     r[5]);
            dto.setCurp((String)                r[6]);
            dto.setClaveCct((String)            r[7]);
            dto.setCentroTrabajo((String)       r[8]);
            dto.setRegion((String)              r[9]);
            dto.setCentroTrabajoRegion((String) r[10]);
            dto.setClaveZona((String)           r[11]);
            dto.setZonaEscolar((String)         r[12]);
            if (r[13] instanceof Number) dto.setPlazaId(((Number) r[13]).longValue());
            dto.setPlazaPresupuestal((String)   r[14]);
            dto.setClaveFederal((String)        r[15]);
            dto.setPuesto((String)              r[16]);
            dto.setCategoria((String)           r[17]);
            if (r[18] instanceof Number) dto.setModeloId(((Number) r[18]).intValue());
            dto.setTipoNomina((String)          r[19]);
            dto.setTipoModelo((String)          r[20]);
            dto.setModeloNombre((String)        r[21]);
            dto.setModeloSubNombre((String)     r[22]);
            dto.setCodigoPago((String)          r[23]);
            dto.setUnidad((String)              r[24]);
            dto.setSubUnidad((String)           r[25]);
            if (r[26] instanceof Number) dto.setHoras(((Number) r[26]).intValue());
            dto.setActividad((String)           r[27]);
            dto.setComponente((String)          r[28]);
            dto.setObjetivo((String)            r[29]);
            dto.setPrograma((String)            r[30]);
            dto.setProyecto((String)            r[31]);
            dto.setSubPrograma((String)         r[32]);
            dto.setUnid((String)                r[33]);

            lista.add(dto);
        }

        return lista;
    }
}
