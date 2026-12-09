package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.OrdenJardineria;
import model.Poda;
import model.Riego;
import model.Solicitante;
import repository.VerdeUrbanoRepository;

public class SolicitudFormController {
    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo, txtDescripcion, txtVisitas, txtPlantas, txtSolCodigo, txtSolNombre, txtSolCorreo;
    @FXML
    private ComboBox<String> cmbEstado, cmbTipo, cmbAltura, cmbSistema, cmbSector;
    @FXML
    private ComboBox<Solicitante> cmbSolicitante;
    @FXML
    private CheckBox chkNuevoSolicitante;

    private VerdeUrbanoRepository repo;
    private OrdenJardineria ordenEditar;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Poda", "Riego");
        cmbTipo.getSelectionModel().selectFirst();
        cmbTipo.setOnAction(e -> actualizarCamposTipo());

        cmbAltura.getItems().addAll("bajo", "alto");
        cmbAltura.getSelectionModel().selectFirst();

        cmbSistema.getItems().addAll("goteo", "aspersion");
        cmbSistema.getSelectionModel().selectFirst();

        cmbSector.getItems().addAll("interior", "exterior");
        cmbSector.getSelectionModel().selectFirst();

        chkNuevoSolicitante.setOnAction(e -> actualizarCamposSolicitante());
        actualizarCamposTipo();
        actualizarCamposSolicitante();
    }

    public void cargarDatos(VerdeUrbanoRepository repo, OrdenJardineria ordenEditar) {
        this.repo = repo;
        this.ordenEditar = ordenEditar;

        try {
            cmbSolicitante.setItems(FXCollections.observableArrayList(repo.listarSolicitantes()));
            if (!cmbSolicitante.getItems().isEmpty()) {
                cmbSolicitante.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            error(e);
        }

        if (ordenEditar == null) {
            lblTitulo.setText("Nueva Solicitud");
            cmbEstado.setItems(FXCollections.observableArrayList(OrdenJardineria.ESTADO_PENDIENTE));
            cmbEstado.getSelectionModel().selectFirst();
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar Solicitud");
            txtCodigo.setText(ordenEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(ordenEditar.getDescripcion());
            txtVisitas.setText(String.valueOf(ordenEditar.getCantidadVisitas()));

            String siguiente = ordenEditar.getSiguienteEstado();
            if (siguiente != null) {
                cmbEstado.setItems(FXCollections.observableArrayList(ordenEditar.getEstado(), siguiente));
            } else {
                cmbEstado.setItems(FXCollections.observableArrayList(ordenEditar.getEstado()));
            }
            cmbEstado.setValue(ordenEditar.getEstado());

            cmbTipo.setValue(ordenEditar.getTipo());
            actualizarCamposTipo();

            if (ordenEditar instanceof Poda p) {
                txtPlantas.setText(String.valueOf(p.getPlantas()));
                cmbAltura.setValue(p.getAltura());
            } else if (ordenEditar instanceof Riego r) {
                cmbSistema.setValue(r.getSistema());
                cmbSector.setValue(r.getSector());
            }
            cmbSolicitante.setValue(ordenEditar.getSolicitante());
        }
    }

    private void actualizarCamposTipo() {
        boolean esPoda = "Poda".equals(cmbTipo.getValue());
        txtPlantas.setDisable(!esPoda);
        cmbAltura.setDisable(!esPoda);
        cmbSistema.setDisable(esPoda);
        cmbSector.setDisable(esPoda);
    }

    private void actualizarCamposSolicitante() {
        boolean nuevo = chkNuevoSolicitante.isSelected();
        cmbSolicitante.setDisable(nuevo);
        txtSolCodigo.setDisable(!nuevo);
        txtSolNombre.setDisable(!nuevo);
        txtSolCorreo.setDisable(!nuevo);
    }

    private OrdenJardineria leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String visitasTxt = txtVisitas.getText().trim();
        if (codigo.isEmpty() || descripcion.isEmpty() || visitasTxt.isEmpty()) {
            throw new IllegalArgumentException("Complete los campos");
        }

        int visitas;
        try {
            visitas = Integer.parseInt(visitasTxt);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cantidad de visitas inválida");
        }

        Solicitante solicitante = leerSolicitante();
        String estado = cmbEstado.getValue();

        if ("Poda".equals(cmbTipo.getValue())) {
            String plantasTxt = txtPlantas.getText().trim();
            if (plantasTxt.isEmpty()) throw new IllegalArgumentException("Complete los campos");
            int plantas;
            try {
                plantas = Integer.parseInt(plantasTxt);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cantidad de plantas inválida");
            }
            return new Poda(codigo, descripcion, visitas, estado, solicitante, plantas, cmbAltura.getValue());
        } else {
            return new Riego(codigo, descripcion, visitas, estado, solicitante, cmbSistema.getValue(), cmbSector.getValue());
        }
    }

    private Solicitante leerSolicitante() {
        if (chkNuevoSolicitante.isSelected()) {
            Solicitante nuevo = new Solicitante(
                    txtSolCodigo.getText().trim(),
                    txtSolNombre.getText().trim(),
                    txtSolCorreo.getText().trim()
            );
            repo.registrarSolicitante(nuevo);
            return nuevo;
        }
        Solicitante seleccionado = cmbSolicitante.getValue();
        if (seleccionado == null) throw new IllegalArgumentException("Seleccione un solicitante");
        return seleccionado;
    }

    @FXML
    private void guardar() {
        try {
            OrdenJardineria orden = leerFormulario();
            if (ordenEditar == null) {
                repo.registrarOrden(orden);
            } else {
                repo.actualizarOrden(orden);
            }
            guardado = true;
            cerrar();
        } catch (Exception e) {
            error(e);
        }
    }

    @FXML
    private void cancelar() {
        guardado = false;
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void error(Exception e) {
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
