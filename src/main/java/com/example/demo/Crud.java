package com.example.demo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.sql.*;

public class Crud implements UsuariosManejo{
    private static final String URL = "jdbc:mariadb://localhost:3307/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    @Override
    public void agregarUsuario(Usuario usuario){
        String nuevoUsuario = "INSERT INTO Personas (nombre) VALUES (?)";
        try (Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conexion.prepareStatement(nuevoUsuario, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long personaId = generatedKeys.getLong(1);

                    String sqlDir = "INSERT INTO Direcciones (personaId, direccion) VALUES (?, ?)";
                    try (PreparedStatement psDir = conexion.prepareStatement(sqlDir)) {
                        psDir.setLong(1, personaId);
                        psDir.setString(2, usuario.getDireccion());
                        psDir.executeUpdate();
                    }

                    String sqlTel = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
                    try (PreparedStatement psTel = conexion.prepareStatement(sqlTel)) {
                        psTel.setLong(1, personaId);
                        psTel.setString(2, usuario.getTelefono());
                        psTel.executeUpdate();
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void eliminarUsuario(Usuario seleccionado) {
        if (seleccionado != null) {
            String sql = "DELETE FROM Personas WHERE id = ?";
            try (Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(seleccionado.getId()));
                ps.executeUpdate();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } else {
            new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para eliminar").showAndWait();
        }
    }

    @Override
    public void modificarUsuario(Usuario seleccionado, TextField direccion, TextField telefono, TextField nombre) {

        try (Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD)) {

            try (PreparedStatement ps = conexion.prepareStatement("UPDATE Personas SET nombre=? WHERE id=?")) {
                ps.setString(1, nombre.getText());
                ps.setInt(2, Integer.parseInt(seleccionado.getId()));
                ps.executeUpdate();
            }

            try (PreparedStatement psDelDir = conexion.prepareStatement("DELETE FROM Direcciones WHERE personaId=?")) {
                psDelDir.setInt(1, Integer.parseInt(seleccionado.getId()));
                psDelDir.executeUpdate();
            }
            if (!direccion.getText().trim().isEmpty()) {
                String[] direcciones = direccion.getText().split(",");
                for (String dir : direcciones) {
                    dir = dir.trim();
                    if (!dir.isEmpty()) {
                        String sqlInsertDir = "INSERT INTO Direcciones (personaId, direccion) VALUES (?, ?)";
                        try (PreparedStatement psDir = conexion.prepareStatement(sqlInsertDir)) {
                            psDir.setInt(1, Integer.parseInt(seleccionado.getId()));
                            psDir.setString(2, dir);
                            psDir.executeUpdate();
                        }
                    }
                }
            }

            try (PreparedStatement psDelTel = conexion.prepareStatement("DELETE FROM Telefonos WHERE personaId=?")) {
                psDelTel.setInt(1, Integer.parseInt(seleccionado.getId()));
                psDelTel.executeUpdate();
            }

            if (!telefono.getText().trim().isEmpty()) {
                String[] telefonos = telefono.getText().split(",");
                for (String tel : telefonos) {
                    tel = tel.trim();
                    if (!tel.isEmpty()) {
                        String sqlInsertTel = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
                        try (PreparedStatement psTel = conexion.prepareStatement(sqlInsertTel)) {
                            psTel.setInt(1, Integer.parseInt(seleccionado.getId()));
                            psTel.setString(2, tel);
                            psTel.executeUpdate();
                        }
                    }
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void agregarTelefono(Usuario seleccionado, String tel) {
        String sqlTel = "INSERT INTO Telefonos (personaId, telefono) VALUES (?,?)";

        try (Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement psTel = conexion.prepareStatement(sqlTel)) {

            psTel.setInt(1, Integer.parseInt(seleccionado.getId()));
            psTel.setString(2, tel);
            psTel.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void agregarDireccion(Usuario seleccionado, TextField direccion) {
        String sqlTel = "INSERT INTO direcciones (personaId, direccion) VALUES (?,?)";

        try (Connection conexion = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement psDir = conexion.prepareStatement(sqlTel)) {

            psDir.setInt(1, Integer.parseInt(seleccionado.getId()));
            psDir.setString(2, direccion.getText());
            psDir.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public ObservableList<Usuario> obtenerTodos() {
        ObservableList<Usuario> listaUsuarios;
        listaUsuarios = FXCollections.observableArrayList();
        listaUsuarios.clear();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Personas")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");

                Statement stmtDir = conn.createStatement();
                ResultSet rsDir = stmtDir.executeQuery("SELECT direccion FROM direcciones WHERE personaId = " + id);
                StringBuilder direcciones = new StringBuilder();
                while (rsDir.next()) {
                    if (direcciones.length() > 0) direcciones.append(", ");
                    direcciones.append(rsDir.getString("direccion"));
                }
                rsDir.close();
                stmtDir.close();

                Statement stmtTel = conn.createStatement();
                ResultSet rsTel = stmtTel.executeQuery("SELECT telefono FROM Telefonos WHERE personaId = " + id);

                StringBuilder telefonos = new StringBuilder();
                while (rsTel.next()) {
                    if (telefonos.length() > 0) telefonos.append(", ");
                    telefonos.append(rsTel.getString("telefono"));
                }
                rsTel.close();
                stmtTel.close();

                listaUsuarios.add(new Usuario(
                        String.valueOf(id),
                        String.valueOf(id),
                        nombre,
                        direcciones.toString(),
                        telefonos.toString()
                ));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return listaUsuarios;
    }
}
