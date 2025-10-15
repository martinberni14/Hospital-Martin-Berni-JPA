package org.example.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa una sala física dentro de un departamento del hospital,
 * como un consultorio, quirófano o sala de emergencias.
 */
@Entity
@Table(name = "salas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Setter
public class SalaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numero; // Ejemplo: "CARD-101", "TRAUMA-02"

    @Column(nullable = false)
    private String tipo; // Ejemplo: "Consultorio", "Quirófano", "Sala de Emergencias"

    // Relación ManyToOne: Muchas salas pertenecen a un departamento.
    // Esta entidad (SalaEntity) es la dueña de la relación.
    // Se creará una columna 'departamento_id' en la tabla 'salas'.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id", nullable = false)
    private DepartamentoEntity departamento;

    // Relación OneToMany: Una sala puede tener muchas citas programadas.
    // 'mappedBy = "sala"' indica que la entidad CitaEntity es la dueña de la relación.
    // No se creará una columna en esta tabla; la FK estará en la tabla 'citas'.
    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CitaEntity> citas = new ArrayList<>();

    @Builder
    public SalaEntity(String numero, String tipo, DepartamentoEntity departamento) {
        this.numero = Objects.requireNonNull(numero, "El número de sala no puede ser null");
        this.tipo = Objects.requireNonNull(tipo, "El tipo de sala no puede ser null");
        this.departamento = Objects.requireNonNull(departamento, "El departamento no puede ser null");
    }

    /**
     * Mwtodo helper para agregar una cita a la sala y mantener la consistencia bidireccional.
     * @param cita La cita a agregar.
     */
    public void addCita(CitaEntity cita) {
        if (cita != null) {
            this.citas.add(cita);
            cita.setSala(this); // Sincronización bidireccional
        }
    }



    @Override
    public String toString() {
        return "SalaEntity{" +
                "id=" + id +
                ", numero='" + numero + '\'' +
                ", tipo='" + tipo + '\'' +
                ", departamento=" + (departamento != null ? departamento.getNombre() : "N/A") +
                '}';
    }


}



