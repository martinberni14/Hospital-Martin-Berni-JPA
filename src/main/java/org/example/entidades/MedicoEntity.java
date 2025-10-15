package org.example.entidades;

import org.example.embedded.Matricula;
import org.example.enums.Especialidad;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@ToString(callSuper = true)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "matricula_val")) //Me asegura que no hayan 2 valores de matricula_val iguales
public class MedicoEntity extends PersonaEntity {

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long idMedico;

    //Matricula
    @Embedded //Todos los campos de la clase matricula seran clumnas de la clase medico
    @AttributeOverride(name="value",
            column=@Column(name="matricula_val", nullable=false, length=9))
    @Valid // <- para que se valide el embebido
    @NotNull
    private Matricula matricula;

    //Enum
    @Enumerated(EnumType.STRING)
    @Column(name = "especialidadMedico", nullable = false, length = 50)
    @NotNull
    private Especialidad especialidadMedico;

    //Relacion con Cita
    @OneToMany(mappedBy = "medico",cascade = CascadeType.ALL,fetch = FetchType.LAZY,orphanRemoval = true)
    private List<CitaEntity> citas;

    //Relacion con depto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id")
    private DepartamentoEntity departamento;

    //Helper para manter bidirecionabilidad

    public void agregarCita(CitaEntity cita) {citas.add(cita); cita.setMedico(this);}

    public void quitarCita(CitaEntity cita) {citas.remove(cita);cita.setMedico(null);}


    @PrePersist
    @PreUpdate
    private void validateInvariantes() {
        java.util.Objects.requireNonNull(especialidadMedico, "La especialidad es obligatoria");
        java.util.Objects.requireNonNull(matricula, "La matrícula es obligatoria");
    }

    protected MedicoEntity(MedicoEntityBuilder<?, ?> builder) {
        super(builder);

        this.matricula = builder.matricula;
        this.especialidadMedico = builder.especialidadMedico;

        this.citas = new ArrayList<>();
    }


}




