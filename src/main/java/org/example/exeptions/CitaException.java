package org.example.exeptions;

/**
 * Excepción personalizada para manejar errores relacionados con la lógica de negocio de las citas.
 * Por ejemplo, cuando una regla de validación no se cumple.
 */
public class CitaException extends Exception {

    public CitaException(String message) {
        super(message);
    }

    public CitaException(String message, Throwable cause) {
        super(message, cause);
    }
}