package rh.core.persistence.model;

import jakarta.persistence.*;

@Entity
@Table(name = "nomina_motor_puestos_cat")
public class MotorNominaPuestoCatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "puesto_name")
    private String name;

    public MotorNominaPuestoCatEntity(String name) {
        this.name = name;
    }

    public MotorNominaPuestoCatEntity() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
