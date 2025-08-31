package com.example.demo;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class GUIFX extends Application {
    private TextField nombre;
    private TextField direccion;
    private TextField telefono;
    private Button altaBoton, bajaBoton, modifBoton, agregarTel, agregarDir;
    private TableView<Usuario> tabla;
    private ObservableList<Usuario> listaUsuarios;
    private Crud u;

    private static final String URL = "jdbc:mariadb://localhost:3307/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    @Override
    public void start(Stage stage) {
        u = new Crud();
        BorderPane panelPrincipal = new BorderPane();

        GridPane panelOpciones = new GridPane();
        panelOpciones.setHgap(10);
        panelOpciones.setVgap(10);
        panelOpciones.setPadding(new Insets(10));

        nombre = new TextField();
        direccion = new TextField();
        telefono = new TextField();

        panelOpciones.add(new Label("Nombre:"), 0, 0);
        panelOpciones.add(nombre, 1, 0);
        panelOpciones.add(new Label("Dirección:"), 0, 1);
        panelOpciones.add(direccion, 1, 1);
        panelOpciones.add(new Label("Teléfono:"), 0, 2);
        panelOpciones.add(telefono, 1, 2);

        altaBoton = new Button("Alta");
        altaBoton.setDisable(true);
        panelOpciones.add(altaBoton, 1, 3);

        nombre.textProperty().addListener((obs, oldVal, newVal) -> validarCampos());
        direccion.textProperty().addListener((obs, oldVal, newVal) -> validarCampos());

        VBox panelUsuarios = new VBox(10);
        panelUsuarios.setPadding(new Insets(10));

        HBox panelBotones = new HBox(10);
        bajaBoton = new Button("Baja");
        modifBoton = new Button("Modificar Usuario");
        agregarTel = new Button("Agregar Teléfono");
        agregarDir = new Button("Agregar Dirección");
        panelBotones.getChildren().addAll(bajaBoton, modifBoton, agregarTel, agregarDir);

        tabla = new TableView<>();
        listaUsuarios = FXCollections.observableArrayList();

        TableColumn<Usuario, String> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Usuario, String> colPersonaId = new TableColumn<>("Persona Id");
        colPersonaId.setCellValueFactory(new PropertyValueFactory<>("personaId"));

        TableColumn<Usuario, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<Usuario, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        TableColumn<Usuario, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        tabla.getColumns().addAll(colId, colPersonaId, colNombre, colDireccion, colTelefono);
        tabla.setItems(listaUsuarios);

        panelUsuarios.getChildren().addAll(panelBotones, tabla);

        panelPrincipal.setLeft(panelOpciones);
        panelPrincipal.setCenter(panelUsuarios);

        altaBoton.setOnAction(e ->{
            Usuario usuario = new Usuario(null, null, nombre.getText(), direccion.getText(), telefono.getText());
            u.agregarUsuario(usuario);
            tabla.setItems(u.obtenerTodos());

            nombre.clear();
            direccion.clear();
            telefono.clear();
        });

        bajaBoton.setOnAction(e -> {
            Usuario seleccionado = tabla.getSelectionModel().getSelectedItem();
            u.eliminarUsuario(seleccionado);
            tabla.setItems(u.obtenerTodos());
        });

        modifBoton.setOnAction(e -> {
            Usuario seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para modificar").showAndWait();
                return;
            }

            Stage ventanaModif = new Stage();
            ventanaModif.initModality(Modality.APPLICATION_MODAL);
            ventanaModif.setTitle("Modificar Usuario");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));

            TextField campoNombre = new TextField(seleccionado.getNombre());
            TextField campoDireccion = new TextField(seleccionado.getDireccion());
            TextField campoTelefono = new TextField(seleccionado.getTelefono());

            grid.add(new Label("Nombre:"), 0, 0);
            grid.add(campoNombre, 1, 0);
            grid.add(new Label("Dirección:"), 0, 1);
            grid.add(campoDireccion, 1, 1);
            grid.add(new Label("Teléfono:"), 0, 2);
            grid.add(campoTelefono, 1, 2);

            HBox botones = new HBox(10);
            botones.setAlignment(Pos.CENTER);
            Button guardar = new Button("Guardar");
            Button cancelar = new Button("Cancelar");
            botones.getChildren().addAll(guardar, cancelar);

            VBox layout = new VBox(10, grid, botones);
            layout.setPadding(new Insets(10));

            guardar.setOnAction(ev -> {
                u.modificarUsuario(seleccionado, campoDireccion, campoTelefono, campoNombre);
                new Alert(Alert.AlertType.INFORMATION, "Usuario actualizado correctamente").showAndWait();
                tabla.setItems(u.obtenerTodos());
                ventanaModif.close();
            });

            cancelar.setOnAction(ev -> ventanaModif.close());

            ventanaModif.setScene(new Scene(layout));
            ventanaModif.showAndWait();
        });

        agregarTel.setOnAction(e -> {
            Usuario usuarioSelect = tabla.getSelectionModel().getSelectedItem();

            if(usuarioSelect == null){
                new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para modificar").showAndWait();
                return;
            }

            Stage ventanaModif = new Stage();
            ventanaModif.initModality(Modality.APPLICATION_MODAL);
            ventanaModif.setTitle("Agregar Teléfono");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));

            TextField campoTelefono = new TextField();

            grid.add(new Label("Teléfono:"), 0, 2);
            grid.add(campoTelefono, 1, 2);

            HBox botones = new HBox(10);
            botones.setAlignment(Pos.CENTER);
            Button guardar = new Button("Guardar");
            Button cancelar = new Button("Cancelar");
            botones.getChildren().addAll(guardar, cancelar);

            VBox layout = new VBox(10, grid, botones);
            layout.setPadding(new Insets(10));

            guardar.setOnAction(ev -> {
                u.agregarTelefono(usuarioSelect, campoTelefono.getText());
                new Alert(Alert.AlertType.INFORMATION, "Teléfono agregado correctamente").showAndWait();
                tabla.setItems(u.obtenerTodos());
                ventanaModif.close();
            });

            cancelar.setOnAction(ev -> ventanaModif.close());
            ventanaModif.setScene(new Scene(layout));
            ventanaModif.showAndWait();
        });

        agregarDir.setOnAction(e -> {
            Usuario usuarioSelect = tabla.getSelectionModel().getSelectedItem();

            if(usuarioSelect == null){
                new Alert(Alert.AlertType.WARNING, "Selecciona un usuario para modificar").showAndWait();
                return;
            }

            Stage ventanaModif = new Stage();
            ventanaModif.initModality(Modality.APPLICATION_MODAL);
            ventanaModif.setTitle("Agregar Dirección");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(10));

            TextField campoDir = new TextField();

            grid.add(new Label("Dirección:"), 0, 2);
            grid.add(campoDir, 1, 2);

            HBox botones = new HBox(10);
            botones.setAlignment(Pos.CENTER);
            Button guardar = new Button("Guardar");
            Button cancelar = new Button("Cancelar");
            botones.getChildren().addAll(guardar, cancelar);

            VBox layout = new VBox(10, grid, botones);
            layout.setPadding(new Insets(10));

            guardar.setOnAction(ev -> {
                u.agregarDireccion(usuarioSelect, campoDir);
                new Alert(Alert.AlertType.INFORMATION, "Dirección agregada correctamente").showAndWait();
                tabla.setItems(u.obtenerTodos());
                ventanaModif.close();
            });

            cancelar.setOnAction(ev -> ventanaModif.close());
            ventanaModif.setScene(new Scene(layout));
            ventanaModif.showAndWait();
        });

        tabla.setItems(u.obtenerTodos());

        Scene scene = new Scene(panelPrincipal, 1000, 500);
        stage.setTitle("CRUD JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    private void validarCampos() {
        boolean nombreOk = nombre.getText().trim().matches(".*\\b\\w{3,}\\b.*");
        boolean direccionOk = direccion.getText().trim().matches(".*\\b\\w{3,}\\b.*");
        altaBoton.setDisable(!(nombreOk && direccionOk));
    }

    public static void main(String[] args) {
        launch(args);
    }
}

