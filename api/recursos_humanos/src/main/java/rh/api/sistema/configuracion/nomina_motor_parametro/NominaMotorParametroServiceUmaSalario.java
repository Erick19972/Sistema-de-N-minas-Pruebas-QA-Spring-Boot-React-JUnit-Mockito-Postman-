package rh.api.sistema.configuracion.nomina_motor_parametro;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rh.core.persistence.model.NominaMotorParametroEntity;

import java.util.List;
import java.util.Optional;

@Service
public class NominaMotorParametroServiceUmaSalario {

    @Autowired
    private NominaMotorParametroRepository repository;

    // 1. Obtener todos los parámetros (sin filtro EN GENERAL)
    public List<NominaMotorParametroEntity> obtenerTodos() {
        return repository.findAll();
    }

    // 2. Obtener parámetros activos (estatus = 1)
    public List<NominaMotorParametroEntity> obtenerActivos() {
        return repository.findByEstatus(1);
    }

    // 3. Obtener parámetro por ID
    public Optional<NominaMotorParametroEntity> obtenerPorId(Integer id) {
        return repository.findById(id);
    }

    // 4. Guardar o actualizar un parámetro (alta o update directo)
    public NominaMotorParametroEntity guardar(NominaMotorParametroEntity entidad) {
        return repository.save(entidad);
    }

    // 5. Modificar un parámetro solo si existe (más seguro que guardar directo)
    public NominaMotorParametroEntity modificar(NominaMotorParametroEntity entidad) {
        Optional<NominaMotorParametroEntity> existente = repository.findById(entidad.getId());
        if (existente.isPresent()) {
            return repository.save(entidad);
        } else {
            throw new RuntimeException("No se encontró el parámetro con ID: " + entidad.getId());
        }
    }

    // 6. Eliminar parámetro por ID
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    // ============================
    // Lógica específica: UMA y SMG
    // ============================

    // 7. Obtener UMA (clave = "UMA", estatus = 1)
    public Optional<NominaMotorParametroEntity> obtenerUMA() {
        return repository.findByClaveIgnoreCaseAndEstatus("MONTO_UMA_MENSUAL", 1);
    }

    // 8. Obtener Salario Mínimo General (clave = "SALARIO_MINIMO", estatus = 1)
    public Optional<NominaMotorParametroEntity> obtenerSalarioMinimo() {
        return repository.findByClaveIgnoreCaseAndEstatus("SALARIO_MINIMO", 1);
    }
}
