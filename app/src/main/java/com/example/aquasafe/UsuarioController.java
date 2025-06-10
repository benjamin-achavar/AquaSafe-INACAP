package com.example.aquasafe;

import java.util.ArrayList;
import java.util.List;

public class UsuarioController {
    private List<Usuario> listaUsuarios;

    public UsuarioController() {
        this.listaUsuarios = new ArrayList<>();
        listaUsuarios.add(new Usuario("admin","1234"));
    }

    public boolean verificarUsuario(String nombreUsuario, String contrasena) {
        for (Usuario usuario : listaUsuarios) {
            if (usuario.getNombreUsuario().equals(nombreUsuario) && usuario.getContrasena().equals(contrasena)) {
                return true;
            }
        }
        return false;
    }

    public void agregarUsuario(Usuario usuario) {
        listaUsuarios.add(usuario);
    }

    public List<Usuario> getUsuarios() {
        return listaUsuarios;
    }
}

