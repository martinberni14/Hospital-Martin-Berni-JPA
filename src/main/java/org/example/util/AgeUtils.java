package org.example.util;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

public final class AgeUtils {
    private AgeUtils() {}

    public static int calculateAge(LocalDate birthDate, Clock clock) {
        if (birthDate == null) throw new IllegalArgumentException("birthDate null");
        LocalDate today = LocalDate.now(clock);
        if (!birthDate.isBefore(today)) { // no aceptes hoy/futuro como "nacimiento"
            throw new IllegalArgumentException("birthDate debe ser pasado");
        }
        return Period.between(birthDate, today).getYears();
    }
}