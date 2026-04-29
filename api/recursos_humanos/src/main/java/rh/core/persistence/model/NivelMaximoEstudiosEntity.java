package rh.core.persistence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@Entity
@Table(name = "nivel_maximo_de_estudios")
@AllArgsConstructor
@NoArgsConstructor
public class NivelMaximoEstudiosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String codigo;

    private String estudios;

}
