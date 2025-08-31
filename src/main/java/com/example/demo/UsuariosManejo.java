package com.example.demo;

import javafx.collections.ObservableList;
import javafx.scene.control.TextField;

public interface UsuariosManejo {
    void agregarUsuario(Usuario usuario);
    void eliminarUsuario(Usuario seleccionado);
    void modificarUsuario(Usuario nombre, TextField direccion, TextField tel, TextField nombreNuevo);
    void agregarTelefono(Usuario seleccionado, String tel);
    void agregarDireccion(Usuario seleccionado, TextField direccion);
    ObservableList<Usuario> obtenerTodos();
}
