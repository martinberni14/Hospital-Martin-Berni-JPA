package org.example.entidades;

import org.example.enums.Especialidad;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa un Departamento de un Hospital.
 */
@Entity
@Table(name = "departamentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Setter
public class DepartamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Especialidad especialidad;

    // Relación ManyToOne con HospitalEntity
    // Es la dueña de la relación. La columna 'hospital_id' se creará en esta tabla.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", nullable = false)
    private HospitalEntity hospital;

    @OneToMany(mappedBy = "departamento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<MedicoEntity> medicos = new ArrayList<>();

    @OneToMany(mappedBy = "departamento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SalaEntity> salas = new ArrayList<>();


    @Builder
    public DepartamentoEntity(String nombre, Especialidad especialidad) {
        this.nombre = Objects.requireNonNull(nombre, "El nombre del departamento no puede ser null");
        this.especialidad = Objects.requireNonNull(especialidad, "La especialidad no puede ser null");
    }


    void setHospital(HospitalEntity hospital) {
        this.hospital = hospital;
    }

    /**
     * Metodo helper para agregar un médico al departamento y validar la especialidad.
     * @param medico El médico a agregar.
     */
    public void agregarMedico(MedicoEntity medico) {
        if (medico != null) {
            // Validación de especialidad compatible
            if (!medico.getEspecialidadMedico().equals(this.especialidad)) {
                throw new IllegalArgumentException("La especialidad del médico (" + medico.getEspecialidadMedico() +
                        ") no es compatible con la del departamento (" + this.especialidad + ")");
            }
            this.medicos.add(medico);
            medico.setDepartamento(this);
        }
    }

    /**
     * Método Factory para crear una nueva Sala y asociarla directamente a este Departamento.
     * Este enfoque asegura que la relación bidireccional se establezca correctamente.
     *
     * @param numero El número identificador de la sala (ej: "CARD-101").
     * @param tipo El tipo de sala (ej: "Consultorio", "Quirófano").
     * @return La nueva instancia de SalaEntity ya vinculada a este departamento.
     */
    public SalaEntity crearSala(String numero, String tipo) {
        // Se utiliza el Builder de SalaEntity para crear la instancia,
        // pasando 'this' para establecer la relación en el constructor de la sala.
        SalaEntity nuevaSala = SalaEntity.builder()
                .numero(numero)
                .tipo(tipo)
                .departamento(this) //
                .build();

        // Se añade la nueva sala a la lista de salas del departamento
        // para mantener el estado del objeto consistente en memoria.
        this.salas.add(nuevaSala);

        // Se retorna la sala recién creada.
        return nuevaSala;
    }


    @Override
    public String toString() {
        return "DepartamentoEntity{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", especialidad=" + especialidad +
                '}';
    }
}