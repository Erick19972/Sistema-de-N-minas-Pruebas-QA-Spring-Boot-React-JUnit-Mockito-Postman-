package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Entity
@Table(name = "tc_colonias")
public class TipoCatalogoColoniasEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "c_id")
    private Long id;

    @Column(name = "c_nombre")
    private String nombre;

    @Column(name = "c_tipo_asentamiento")
    private String tipoAsentamiento;

    @Column(name = "c_municipio")
    private Integer municipio;

    @Column(name = "c_codigo_postal")
    private String codigoPostal;

    @Column(name = "c_localidad")
    private String localidad;

    @Column(name = "c_id_estado")
    private Integer idEstado; // Este campo sí existe en la DB ✅
}
