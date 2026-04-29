package rh.core.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "contacto")
public class ContactoEntity {

    @Id
    @Column(name = "id_contacto")
    private Integer idContacto;

    @Column(name = "email")
    private String email;

    @Column(name = "movil")
    private String movil;

    @Column(name = "id_persona")
    private Integer idPersona;
}
