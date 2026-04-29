package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "nomina_motor_parametro")
public class NominaMotorParametroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "clave")
    private String clave;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "desde")
    private Integer desde; // Cambiado de Double a Integer

    @Column(name = "hasta")
    private Integer hasta; // Cambiado de Double a Integer

    @Column(name = "tipodato")
    private String tipodato;

    @Column(name = "valor")
    private String valor;

    @Column(name = "salario_minimo")
    private Double salarioMinimo;

    @Column(name = "salario_minimo_mensual")
    private Double salarioMinimoMensual;

    @Column(name = "valor_uma_mensual")
    private Double valorUmaMensual;

    // Campo faltante para filtrar parámetros activos
    @Column(name = "estatus")
    private Integer estatus;
}
