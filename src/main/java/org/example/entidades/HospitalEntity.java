package org.example.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hospitales") // Es una buena práctica nombrar las tablas en plural
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Requerido por JPA
@AllArgsConstructor // Le da a @Builder el constructor que necesita
@Builder
public class HospitalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    private String telefono;

    // Relación OneToMany con DepartamentoEntity
    // CascadeType.ALL: Las operaciones se propagan a las entidades hijas.
    // orphanRemoval=true: Si un departamento se elimina de esta lista, se elimina de la BD.
    @Builder.Default
    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DepartamentoEntity> departamentos = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "hospitalEntity",cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    private List<PacienteEntity> pacientes = new ArrayList<>();

    /**
     * Método helper para agregar un departamento al hospital y establecer la relación bidireccional.
     * @param departamento El departamento a agregar.
     */
    public void agregarDepartamento(DepartamentoEntity departamento) {
        if (departamento != null) {
            this.departamentos.add(departamento);
            departamento.setHospital(this); // Sincronización bidireccional
        }
    }

    /**
     * Método helper para agregar un paciente al hospital y establecer la relación bidireccional.
     * @param paciente El paciente a agregar.
     */
    public void agregarPaciente(PacienteEntity paciente) {
        if (paciente != null) {
            this.pacientes.add(paciente);
            paciente.setHospitalEntity(this); // Sincronización bidireccional
        }
    }




    @Override
    public String toString() {
        return "HospitalEntity{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", direccion='" + direccion + '\'' +
                ", telefono='" + telefono + '\'' +
                '}';
    }




}
