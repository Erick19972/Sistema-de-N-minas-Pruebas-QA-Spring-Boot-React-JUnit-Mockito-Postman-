package rh.core.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.api.sistema.configuracion.nomina_motor_empleado_oficio.dto.PensionAlimenticiaBeneficiarioProyection;
import rh.core.persistence.model.NominaMotorBeneficiarioPensionAlimenticiaEntity;

@Repository
public interface NominaMotorBeneficiarioPensionAlimenticiaRepository
        extends JpaRepository<NominaMotorBeneficiarioPensionAlimenticiaEntity, Long> {
        
        Optional<NominaMotorBeneficiarioPensionAlimenticiaEntity> findByEmpleadoPorOficioId(Long empleadoPorOficioId);

//     @Query(value = """
//             SELECT
//                  ben.id         AS id,
//                  ben.rfc_beneficiario  AS rfc_beneficiario,
//                  ben.banco    AS banco,
//                  ben.numero_cuenta  AS numeroCuenta,
//                  ben.importe AS importe,
//                  ben.numero_quincena_inicio AS num_quincena_inicio,
//                  ben.numero_quincena_fin     AS numero_quincena_fin,
//                 /* ben.aplicar_bonos AS aplicar_bonos,
//                  ben.aplicar_vacaciones AS aplicar_vacaciones,
//                  ben.aplicar_incapacidades  AS aplicar_incapacidades,
//                  ben.aplicar_pagos_extras AS aplicar_pagos_extras,
//                  ben.aplicar_aguinaldo AS aplicar_aguinaldo ,*/
//                  ben.tipo_calculo AS tipo_calculo,
//                  ben.formula AS formula
//              FROM nomina_motor_beneficiario_pension_alimenticia ben
//              INNER JOIN nomina_motor_beneficiario_empleado_por_oficio benemp ON ben.id = benemp.beneficiario_id
//              INNER JOIN nomina_motor_empleado_por_oficio emo ON benemp.empleado_por_oficio_id = emo.id
//              WHERE
//                  benemp.empleado_por_oficio_id  = :idEmpleadoOficio
//             """, nativeQuery = true)
//     List<PensionAlimenticiaBeneficiarioProyection> listaBeneficiariosByEmpleadoOficioId(
//             @Param("idEmpleadoOficio") Long idEmpleadoOficio);

}
