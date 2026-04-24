package com.padron.service;
import com.padron.enums.Rol;
import com.padron.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public class AutenticacionService {
    private final List<Usuario> usuarios = new ArrayList<>();
    public AutenticacionService() {
        usuarios.add(new Usuario("admin", "123", Rol.ADMIN));
        usuarios.add(new Usuario("user",  "123", Rol.CONSULTOR));
    }
    public Optional<Usuario> autenticar(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        return usuarios.stream()
                .filter(u -> u.getUsername().equals(username.trim())
                          && u.getPassword().equals(password))
                .findFirst();
    }
}
