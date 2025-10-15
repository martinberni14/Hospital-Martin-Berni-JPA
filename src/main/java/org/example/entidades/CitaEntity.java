package org.example.entidades;

import jakarta.persistence.*;
import lombok.*;
import org.example.enums.EstadoCita;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "citas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CitaEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCita estado;

    @Setter
    @Lob
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "paciente_id", nullable = false)
    private PacienteEntity paciente;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "medico_id", nullable = false)
    private MedicoEntity medico;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "sala_id", nullable = false)
    private SalaEntity sala;

    @Builder
    public CitaEntity(LocalDateTime fechaHora, BigDecimal costo, PacienteEntity paciente, MedicoEntity medico, SalaEntity sala, String observaciones) {
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha y hora no pueden ser null");
        this.costo = Objects.requireNonNull(costo, "El costo no puede ser null");
        this.estado = EstadoCita.PROGRAMADA;
        this.observaciones = observaciones;
        this.paciente = Objects.requireNonNull(paciente, "El paciente no puede ser null");
        this.medico = Objects.requireNonNull(medico, "El médico no puede ser null");
        this.sala = Objects.requireNonNull(sala, "La sala no puede ser null");
    }

    // Setters para bidireccionalidad
    void setPaciente(PacienteEntity paciente) { this.paciente = paciente; }
    void setMedico(MedicoEntity medico) { this.medico = medico; }
    void setSala(SalaEntity sala) { this.sala = sala; }


    //MÉTODOS CSV

    /**
     * Convierte la instancia actual de la Cita a un formato de línea CSV.
     * Se guardan los IDs de las entidades relacionadas para poder reconstruirlas después.
     * @return Una cadena de texto con los valores separados por comas.
     */
    public String toCsvString() {
        // Formato: id,fechaHora,costo,estado,observaciones,paciente_id,medico_id,sala_id
        String obs = (observaciones != null && !observaciones.isEmpty()) ? observaciones.replace(",", ";") : "N/A";
        return String.join(",",
                String.valueOf(this.id),
                this.fechaHora.toString(),
                this.costo.toString(),
                this.estado.name(),
                obs,
                String.valueOf(this.paciente.getIdPaciente()),
                String.valueOf(this.medico.getIdMedico()),
                String.valueOf(this.sala.getId())
        );
    }

    /**
     * Método estático para crear una instancia de CitaEntity a partir de una línea CSV.
     * Este enfoque es eficiente porque busca las entidades en listas ya cargadas en memoria,
     * en lugar de hacer consultas a la base de datos por cada ID.
     *
     * @param csvLine La línea de texto del archivo CSV.
     * @param pacientes Lista de todos los pacientes disponibles.
     * @param medicos Lista de todos los médicos disponibles.
     * @param salas Lista de todas las salas disponibles.
     * @return Una nueva instancia de CitaEntity.
     * @throws IllegalArgumentException si algún ID no se encuentra o los datos son inválidos.
     */
    public static CitaEntity fromCsvString(String csvLine, List<PacienteEntity> pacientes, List<MedicoEntity> medicos, List<SalaEntity> salas) {
        String[] fields = csvLine.split(",");
        if (fields.length < 8) {
            throw new IllegalArgumentException("Línea CSV inválida. Se esperan 8 campos.");
        }

        // Parseo de IDs
        Long pacienteId = Long.parseLong(fields[5]);
        Long medicoId = Long.parseLong(fields[6]);
        Long salaId = Long.parseLong(fields[7]);

        // Búsqueda de entidades en las listas
        PacienteEntity paciente = pacientes.stream()
                .filter(p -> p.getIdPaciente().equals(pacienteId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el paciente con ID: " + pacienteId));

        MedicoEntity medico = medicos.stream()
                .filter(m -> m.getIdMedico().equals(medicoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el médico con ID: " + medicoId));

        SalaEntity sala = salas.stream()
                .filter(s -> s.getId().equals(salaId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró la sala con ID: " + salaId));

        // Parseo del resto de los campos
        LocalDateTime fechaHora = LocalDateTime.parse(fields[1]);
        BigDecimal costo = new BigDecimal(fields[2]);
        EstadoCita estado = EstadoCita.valueOf(fields[3]);
        String observaciones = fields[4].equals("N/A") ? null : fields[4];

        // Creación de la cita con el Builder
        CitaEntity cita = CitaEntity.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .observaciones(observaciones)
                .build();

        // Ajustamos el estado y el ID que no se setean en el builder
        cita.estado = estado;
        cita.id = Long.parseLong(fields[0]);

        return cita;
    }


    @Override
    public String toString() {
        return "CitaEntity{id=" + id + ", fechaHora=" + fechaHora + ", estado=" + estado + "}";
    }
}