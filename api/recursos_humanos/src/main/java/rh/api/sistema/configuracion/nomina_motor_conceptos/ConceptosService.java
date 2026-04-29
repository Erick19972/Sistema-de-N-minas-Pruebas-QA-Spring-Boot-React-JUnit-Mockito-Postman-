package rh.api.sistema.configuracion.nomina_motor_conceptos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.MotorNominaPercepcionEntity;
import rh.core.persistence.repository.NominaMotorEmpleadoOficioRepository;
import rh.core.persistence.repository.NominaMotorPerceptionRepository;
import rh.core.persistence.repository.NominaMotorTabuladorConPlanRepository;
import rh.core.persistence.repository.TipoNominaConceptoRepository;
import rh.core.persistence.repository.specification.MotorNominaPercepcionSpecification;

@Service
public class ConceptosService {

    @Autowired
    NominaMotorPerceptionRepository conceptosRepository;

    public MotorNominaPercepcionEntity createConcepto(MotorNominaPercepcionEntity request) {

        conceptosRepository.save(request);
        return request;

    }

    public MotorNominaPercepcionEntity getConceptById(Long id) {

        return conceptosRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encuentra Concepto con ese id: " + id));

    }

    @Transactional(readOnly = true)
    public List<MotorNominaPercepcionEntity> getAllConcept() {
        return conceptosRepository.findAll();
    }

    public Page<MotorNominaPercepcionEntity> getConceptByFilter(String cvefed, String cveEstatal, String descripcion,
            String tipoConcepto, String tipo, Pageable pageable) {

        Specification<MotorNominaPercepcionEntity> spec = MotorNominaPercepcionSpecification.withFilters(
                cvefed, cveEstatal, descripcion, tipoConcepto, tipo);

        return conceptosRepository.findAll(spec, pageable);
    }

    public List<MotorNominaPercepcionEntity> findAllByTipoNotVariable(String tipoCalculo, String claveFederal,
            String claveEstatal, String descripcion) {
        claveFederal = (claveFederal == null || claveFederal.isBlank()) ? null : "%" + claveFederal + "%";
        claveEstatal = (claveEstatal == null || claveEstatal.isBlank()) ? null : "%" + claveEstatal + "%";
        descripcion = (descripcion == null || descripcion.isBlank()) ? null : "%" + descripcion + "%";
        return conceptosRepository.findByTipoNotVariableAndFilters(tipoCalculo, claveFederal, claveEstatal,
                descripcion);
    }

    public MotorNominaPercepcionEntity updateConcepto(MotorNominaPercepcionEntity request) {

        MotorNominaPercepcionEntity entity = conceptosRepository.findById(request.getId()).orElseThrow(
                () -> new IllegalArgumentException("No se encuentra el Concepto con ese Id:" + request.getId()));

        entity.setDescripcion(request.getDescripcion());
        entity.setTipo(request.getTipo());
        entity.setTipoConcepto(request.getTipoConcepto());
        entity.setCodigoEstatal(request.getCodigoEstatal());
        entity.setCodigoFederal(request.getCodigoFederal());
        entity.setGravaIsr(request.getGravaIsr());
        entity.setIdRegla(request.getIdRegla());
        entity.setPeriodicidad(request.getPeriodicidad());
        entity.setFormulaDescription(request.getFormulaDescription());
        entity.setEsPiramidal(request.getEsPiramidal());
        entity.setIsrExento(request.getIsrExento());
        entity.setIsrGravable(request.getIsrGravable());
        entity.setIsrParcial(request.getIsrParcial());
        entity.setIsstezac(request.getIsstezac());
        entity.setOrdenEjecucion(request.getOrdenEjecucion());
        entity.setSdi_no_integra(request.getSdi_no_integra());
        entity.setSdiIntegra(request.getSdiIntegra());
        entity.setSdiParcial(request.getSdiParcial());
        entity.setTipoTablaIsr(request.getTipoTablaIsr());
        entity.setValorParcialIsr(request.getValorParcialIsr());
        entity.setValorParcialSdi(request.getValorParcialSdi());
        entity.setValorReferenciaEconomica(request.getValorReferenciaEconomica());
        entity.setTipoTabulador(request.getTipoTabulador());
        entity.setVisibleRecibo(request.getVisibleRecibo());
        entity.setDescuentoTerceros(request.getDescuentoTerceros());
        entity.setTipoCalculo(request.getTipoCalculo());
        entity.setMontoOficio(request.getMontoOficio());
        entity.setEsAgrupado(request.getEsAgrupado());
        entity.setIsrPersonalizado(request.getIsrPersonalizado());
        entity.setIdReglaIsrPersonalizado(request.getIdReglaIsrPersonalizado());

        conceptosRepository.saveAndFlush(entity);
        return request;

    }

    @Transactional
    public void eliminarConcepto(Long id) {
        if (conceptosRepository.existsById(id)) {
            conceptosRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("No se encuentra el Concepto con el id: " + id);
        }
    }

}
