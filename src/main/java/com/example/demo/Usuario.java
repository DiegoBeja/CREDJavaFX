package com.example.demo;

import javafx.beans.property.SimpleStringProperty;

public class Usuario {
    private final SimpleStringProperty id;
    private final SimpleStringProperty personaId;
    private final SimpleStringProperty nombre;
    private final SimpleStringProperty direccion;
    private final SimpleStringProperty telefono;

    public Usuario(String id, String personaId, String nombre, String direccion, String telefono) {
        this.id = new SimpleStringProperty(id);
        this.personaId = new SimpleStringProperty(personaId);
        this.nombre = new SimpleStringProperty(nombre);
        this.direccion = new SimpleStringProperty(direccion);
        this.telefono = new SimpleStringProperty(telefono);
    }

    public String getId() { return id.get(); }
    public String getPersonaId() { return personaId.get(); }
    public String getNombre() { return nombre.get(); }
    public String getDireccion() { return direccion.get(); }
    public String getTelefono() { return telefono.get(); }
}