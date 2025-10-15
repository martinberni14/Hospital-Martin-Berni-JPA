package org.example.enums;

public enum Especialidad {
    CARDIOLOGIA("Cardiologia"),
    NEUROLOGIA("Neurologia"),
    PEDIATRIA("Pediatria"),
    TRAUMATOLOGIA("Traumatologia"),
    GINECOLOGIA("Ginecologia"),
    UROLOGIA("Urologia"),
    OFTALMOLOGIA("Oftalmologia"),
    DERMATOLOGIA("Dermatologia"),
    PSIQUIATRIA("Psiquiatria"),
    MEDICINA_GENERAL("Medicina General"),
    CIRUGIA_GENERAL("Cirugia General"),
    ANESTESIOLOGIA("Anestesiologia");

    private final String descripcion;

    Especialidad(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
