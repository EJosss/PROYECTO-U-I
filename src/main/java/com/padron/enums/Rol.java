package com.padron.enums;
public enum Rol {
    ADMIN("Administrador"),
    CONSULTOR("Consultor");
    private final String descripcion;
    Rol(String descripcion) {
        this.descripcion = descripcion;
    }
    public String getDescripcion() {
        return descripcion;
    }
    @Override
    public String toString() {
        return descripcion;
    }
}
