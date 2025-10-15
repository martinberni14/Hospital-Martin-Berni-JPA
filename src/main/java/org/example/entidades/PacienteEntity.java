package org.example.entidades;

import jakarta.persistence.*;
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
public class PacienteEntity extends PersonaEntity{

    //Atributos
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY) Long idPaciente;

    private String telefono;
    private String direccion;

    //Relacion con Historia Clinica
    @OneToOne(optional = false,cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @JoinColumn(name = "Historia_clinica_id",unique = true,nullable = false)
    private HistoriaClinicaEntity historiaClinicaEntity;

    //Relacion con Hospital
    @ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    @JoinColumn(name = "Hospital_id")
    private HospitalEntity hospitalEntity;

    //Relacion con citas
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL,fetch = FetchType.LAZY,orphanRemoval = true)
    private List<CitaEntity> citas;

    //Helper para manter bidirecionabilidad
    public void agregarCita(CitaEntity cita) {
        citas.add(cita);
        cita.setPaciente(this);
    }

    public void quitarCita(CitaEntity cita) {
        citas.remove(cita);
        cita.setPaciente(null);
    }


    public void setHistoriaClinica(HistoriaClinicaEntity hc) {
        this.historiaClinicaEntity = hc;
        if (hc != null && hc.getPacienteEntity() != this) {
            hc.setPacienteEntity(this);
        }
    }

    //Para asegurarnos de crear una Hc antes de persistirla
    @PrePersist
    private void autoCrearHC() {
        if (this.historiaClinicaEntity == null) {
            // Llama al constructor que sí asigna los valores automáticos
            this.historiaClinicaEntity = new HistoriaClinicaEntity(this);
        }
    }

    protected PacienteEntity(PacienteEntityBuilder<?, ?> builder) {
        super(builder);
        this.telefono = builder.telefono;
        this.direccion = builder.direccion;
        this.citas = new ArrayList<>();
    }


}











