package rh.core.persistence.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "nomina_motor_clave_federal_cat")
@AllArgsConstructor
public class MotorNominaClaveFederalCatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "cvefed")
    private String cvefed;

    public MotorNominaClaveFederalCatEntity(String cvefed) {
        this.cvefed = cvefed;
    }

    public MotorNominaClaveFederalCatEntity() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCvefed() {
        return cvefed;
    }

    public void setCvefed(String cvefed) {
        this.cvefed = cvefed;
    }
}
