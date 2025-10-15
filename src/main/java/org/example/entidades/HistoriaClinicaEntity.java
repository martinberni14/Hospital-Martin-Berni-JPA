package org.example.entidades;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa la historia clínica única de un paciente.
 * Contiene información médica vital como diagnósticos, tratamientos y alergias.
 */

@Entity
@Table(name = "historias_clinicas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = "pacienteEntity") // Evita recursión infinita en el toString
public class HistoriaClinicaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numeroHistoria;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    // Relación OneToOne con Paciente (inversa)
    // PacienteEntity es el dueño de la relación
    @OneToOne(mappedBy = "historiaClinicaEntity", optional = false)
    private PacienteEntity pacienteEntity;

    // Colección de Strings para Diagnósticos
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "diagnosticos", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "diagnostico")
    private List<String> diagnosticos = new ArrayList<>();

    // Colección de Strings para Tratamientos
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "tratamientos", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "tratamiento")
    private List<String> tratamientos = new ArrayList<>();

    // Colección de Strings para Alergias
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "alergias", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "alergia")
    private List<String> alergias = new ArrayList<>();

    /**
     * Constructor que se debe usar para crear una nueva historia clínica.
     * Se asocia a un paciente y genera automáticamente los valores iniciales.
     * @param pacienteEntity El paciente al que pertenece la historia clínica.
     */
    public HistoriaClinicaEntity(PacienteEntity pacienteEntity) {
        Objects.requireNonNull(pacienteEntity, "La historia clínica debe estar asociada a un paciente.");
        this.fechaCreacion = LocalDateTime.now();
        // Generación del número de historia único según el formato especificado
        this.numeroHistoria = "HC-" + pacienteEntity.getDni() + "-" + System.currentTimeMillis();
        setPacienteEntity(pacienteEntity);
    }

    //Métodos Helper

    /**
     * Establece la relación bidireccional con el paciente.
     * @param p El paciente dueño de esta historia clínica.
     */
    public void setPacienteEntity(PacienteEntity p) {
        this.pacienteEntity = p;
        if (p != null && p.getHistoriaClinicaEntity() != this) {
            p.setHistoriaClinica(this);
        }
    }

    /**
     * Agrega un nuevo diagnóstico a la lista[cite: 512].
     * @param diagnostico El diagnóstico a registrar.
     */
    public void agregarDiagnostico(String diagnostico) {
        if (diagnostico != null && !diagnostico.trim().isEmpty()) {
            this.diagnosticos.add(diagnostico);
        }
    }

    /**
     * Agrega un nuevo tratamiento a la lista[cite: 512].
     * @param tratamiento El tratamiento a registrar.
     */
    public void agregarTratamiento(String tratamiento) {
        if (tratamiento != null && !tratamiento.trim().isEmpty()) {
            this.tratamientos.add(tratamiento);
        }
    }

    /**
     * Agrega una nueva alergia a la lista[cite: 512].
     * @param alergia La alergia a registrar.
     */
    public void agregarAlergia(String alergia) {
        if (alergia != null && !alergia.trim().isEmpty()) {
            this.alergias.add(alergia);
        }
    }
}