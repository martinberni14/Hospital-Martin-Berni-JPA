package org.example.embedded;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import jakarta.validation.constraints.Pattern;
import lombok.ToString;

@Embeddable
@ToString
public class Matricula implements Serializable {

    @Pattern(regexp="^MP-\\d{4,6}$", message="Formato inválido. Debe ser MP- seguido de 4 a 6 dígitos.")
    @Column(name="matricula_val", nullable=false, length=9) // Ajustamos length a 9 (MP- + 6 dígitos)
    private String value;


    protected Matricula() {} // Requerido por JPA

    public Matricula(String value) {
        String v = value == null ? null : value.trim().toUpperCase();

        if (v == null || !v.matches("^MP-\\d{4,6}$")) {
            throw new IllegalArgumentException("Matrícula inválida: " + v + ". El formato debe ser MP-XXXXXX");
        }
        this.value = v;
    }

    public static Matricula of(String raw) {
        return new Matricula(raw);
    }

    public String getValue(){ return value; }

    @Override public boolean equals(Object o){ return o instanceof Matricula m && value.equals(m.value); }
    @Override public int hashCode(){ return value.hashCode(); }
}

