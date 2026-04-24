package com.padron.model;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Ciudadano extends Persona {

    private String telefono;
    private String email;
    private String estadoCivil;

    public Ciudadano() {
        super(); // llama al constructor vacío de Persona
    }

    public Ciudadano(String dni, String nombre, String direccion,
                     String telefono, String email, String estadoCivil) {
        super(dni, nombre, direccion); // ✅ HERENCIA — inicializa atributos del padre
        this.telefono = telefono;
        this.email = email;
        this.estadoCivil = estadoCivil;
    }

    @Override
    public String mostrarInfo() {
        return String.format(
            "Ciudadano [DNI: %s | Nombre: %s | Dirección: %s | Tel: %s | Email: %s | Estado: %s]",
            getDni(), getNombre(), getDireccion(), telefono, email, estadoCivil
        );
    }
    @Override
    public String toString() {
        return mostrarInfo();
    }
}
