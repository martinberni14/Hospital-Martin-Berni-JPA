package org.example.entidades;

import org.example.enums.TipoDeSangre;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.util.AgeUtils;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

@ToString
@SuperBuilder
@Getter
@Setter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class PersonaEntity {


    @NotBlank
    @Column(nullable = false)
    private String nombre;

    @NotBlank
    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false, unique = true, length = 8)
    @Pattern(regexp = "\\d{8}", message = "DNI debe tener 7 u 8 dígitos")
    private String dni;

    @Past
    private LocalDate fehchaNacimiento;

    @Enumerated(EnumType.STRING)
    @JoinColumn(name = "Tipo_de_sangre_id")
    TipoDeSangre tipoDeSangre;

    protected PersonaEntity(String nombre, String apellido, String dni, LocalDate fechaNacimiento) {
        this.nombre = Objects.requireNonNull(nombre);
        this.apellido = Objects.requireNonNull(apellido);
        this.dni = validarDNI(dni);
        this.fehchaNacimiento = Objects.requireNonNull(fechaNacimiento);
    }

    public void setDni(String dni) { this.dni = validarDNI(dni); }

    public static String validarDNI(String raw) {
        if (raw == null) throw new IllegalArgumentException("DNI null");
        String limpio = raw.replaceAll("\\D", "");  // quita puntos/espacios/guiones
        if (!limpio.matches("\\d{8}"))
            throw new IllegalArgumentException("DNI debe tener 8 dígitos");
        if (limpio.chars().allMatch(c -> c=='0')) //Se fija que no sea solo 0
            throw new IllegalArgumentException("DNI inválido");
        return limpio;
    }

    @Transient
    public int  getEdad(Clock clock){
        return  AgeUtils.calculateAge(this.fehchaNacimiento,clock);
    }


}
