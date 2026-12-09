package controller;

import app.App;
import dao.OrdenJardineriaMySQLDAO;
import dao.SolicitanteMySQLDAO;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.OrdenJardineria;
import repository.VerdeUrbanoRepository;

public class MainController {
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private TableView<OrdenJardineria> tablaOrdenes;
    @FXML
    private TableColumn<OrdenJardineria, String> colCodigo, colTipo, colSolicitante, colEstado;
    @FXML
    private TableColumn<OrdenJardineria, Number> colValor;
    @FXML
    private Label lblEstado;

    private final VerdeUrbanoRepository repo =
            new VerdeUrbanoRepository(new OrdenJardineriaMySQLDAO(), new SolicitanteMySQLDAO());

    private final ObservableList<OrdenJardineria> listaMaestra = FXCollections.observableArrayList();
    private final ObservableList<OrdenJardineria> listaFiltrada = FXCollections.observableArrayList();
    private String codigoConfirmarEliminar = null;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSolicitante().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularValor()));

        tablaOrdenes.setItems(listaFiltrada);

        cmbFiltroTipo.getItems().addAll("Todos", "Poda", "Riego");
        cmbFiltroTipo.getSelectionModel().selectFirst();

        txtBuscar.textProperty().addListener((obs, ant, act) -> filtrar());
        cmbFiltroTipo.setOnAction(e -> filtrar());
        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, ant, act) -> codigoConfirmarEliminar = null);

        cargar();
    }

    @FXML
    private void cargar() {
        try {
            listaMaestra.setAll(repo.listarOrdenes());
            filtrar();
            lblEstado.setText("Persistencia: MySQL");
        } catch (Exception e) {
            error(e);
        }
    }

    private void filtrar() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();

        listaFiltrada.clear();
        for (OrdenJardineria o : listaMaestra) {
            boolean coincideTipo = tipo == null || "Todos".equals(tipo) || o.getTipo().equalsIgnoreCase(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || o.getCodigo().toLowerCase().contains(texto)
                    || o.getSolicitante().getNombre().toLowerCase().contains(texto);
            if (coincideTipo && coincideTexto) {
                listaFiltrada.add(o);
            }
        }
    }

    @FXML
    private void abrirNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void abrirEditarSolicitud() {
        try {
            OrdenJardineria v = tablaOrdenes.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione un registro");
            if (v.estaFinalizada()) throw new IllegalArgumentException("Una solicitud finalizada no puede editarse");
            abrirFormulario(v);
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void avanzarEstado() {
        try {
            OrdenJardineria v = tablaOrdenes.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione un registro");
            repo.avanzarEstadoOrden(v);
            cargar();
            lblEstado.setText("Estado actualizado");
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void eliminarSolicitud() {
        try {
            OrdenJardineria v = tablaOrdenes.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione un registro");
            if (v.estaFinalizada()) throw new IllegalArgumentException("Una solicitud finalizada no puede eliminarse");

            if (!v.getCodigo().equals(codigoConfirmarEliminar)) {
                codigoConfirmarEliminar = v.getCodigo();
                lblEstado.setText("Presione Eliminar nuevamente para confirmar borrado de " + v.getCodigo());
                return;
            }

            codigoConfirmarEliminar = null;
            repo.eliminarOrden(v);
            cargar();
            lblEstado.setText("Registro eliminado");
        } catch (Exception e) {
            error(e);
        }
    }

    private void abrirFormulario(OrdenJardineria ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/solicitud-form.fxml"));
            Scene scene = new Scene(loader.load());

            SolicitudFormController form = loader.getController();
            form.cargarDatos(repo, ordenEditar);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(ordenEditar == null ? "Nueva Solicitud" : "Editar " + ordenEditar.getCodigo());
            stage.setScene(scene);
            stage.showAndWait();

            if (form.isGuardado()) {
                cargar();
                lblEstado.setText("Registro guardado");
            }
        } catch (Exception e) {
            error(e);
        }
    }

    private void error(Exception e) {
        lblEstado.setText("Error: " + e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
