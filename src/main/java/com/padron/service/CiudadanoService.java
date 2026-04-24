package com.padron.service;
import com.padron.model.Ciudadano;
import com.padron.model.Persona;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
public class CiudadanoService implements OperacionesCRUD<Ciudadano, String> {
    private final List<Ciudadano> ciudadanos = new ArrayList<>();
    public CiudadanoService() {
        cargarDatosDePrueba();
    }
    private void cargarDatosDePrueba() {
        ciudadanos.add(new Ciudadano("12345678", "Ana García López",    "Av. Sol 123, Lima",      "987654321", "ana@email.com",    "Casada"));
        ciudadanos.add(new Ciudadano("87654321", "Carlos Quispe Mamani","Jr. Luna 456, Cusco",    "976543210", "carlos@email.com", "Soltero"));
        ciudadanos.add(new Ciudadano("11223344", "María Torres Flores", "Calle Mar 789, Arequipa","965432109", "maria@email.com",  "Divorciada"));
        ciudadanos.add(new Ciudadano("44332211", "José Huanca Ramos",   "Psj. Norte 321, Puno",   "954321098", "jose@email.com",   "Casado"));
        ciudadanos.add(new Ciudadano("55667788", "Lucía Mamani Coyla",  "Av. Titicaca 654, Juliaca","943210987","lucia@email.com","Soltera"));
    }
    @Override
    public void crear(Ciudadano ciudadano) {
        if (ciudadano == null) {
            throw new IllegalArgumentException("El ciudadano no puede ser nulo.");
        }
        if (existeDni(ciudadano.getDni())) {
            throw new IllegalArgumentException("Ya existe un ciudadano con DNI: " + ciudadano.getDni());
        }
        ciudadanos.add(ciudadano);
    }
    @Override
    public List<Ciudadano> listarTodos() {
        return new ArrayList<>(ciudadanos); // copia defensiva
    }
    @Override
    public boolean actualizar(String dni, Ciudadano actualizado) {
        for (int i = 0; i < ciudadanos.size(); i++) {
            if (ciudadanos.get(i).getDni().equals(dni)) {
                ciudadanos.set(i, actualizado);
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean eliminar(String dni) {
        return ciudadanos.removeIf(c -> c.getDni().equals(dni));
    }
    @Override
    public Optional<Ciudadano> buscarPorId(String dni) {
        return ciudadanos.stream()
                .filter(c -> c.getDni().equals(dni))
                .findFirst();
    }
    @Override
    public List<Ciudadano> buscar(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return listarTodos();
        }
        String texto = criterio.toLowerCase().trim();
        return ciudadanos.stream()
                .filter(c ->
                    c.getDni().toLowerCase().contains(texto) ||
                    c.getNombre().toLowerCase().contains(texto) ||
                    c.getDireccion().toLowerCase().contains(texto) ||
                    c.getEmail().toLowerCase().contains(texto)
                )
                .collect(Collectors.toList());
    }
    public void imprimirTodosConPolimorfismo() {
        for (Persona p : ciudadanos) {  // referencia tipo PADRE
            System.out.println(p.mostrarInfo()); // ejecuta método de CIUDADANO
        }
    }
    private boolean existeDni(String dni) {
        return ciudadanos.stream().anyMatch(c -> c.getDni().equals(dni));
    }

    public int contarCiudadanos() {
        return ciudadanos.size();
    }
}
