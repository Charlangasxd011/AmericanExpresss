package cl.duoc.AmericanExpress.controller;

import cl.duoc.AmericanExpress.dao.EncomiendaDAO;
import cl.duoc.AmericanExpress.dao.EncomiendaDAOImpl;
import cl.duoc.AmericanExpress.dao.PersistenciaException;
import cl.duoc.AmericanExpress.model.Criatura;
import cl.duoc.AmericanExpress.model.Encomienda;
import cl.duoc.AmericanExpress.model.Nave;
import cl.duoc.AmericanExpress.model.Paquete;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    private final EncomiendaDAO dao = new EncomiendaDAOImpl();

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<String> cbPeligrosidad;
    @FXML private ComboBox<Integer> cbTipoNave;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDestino;
    @FXML private TextField txtAniosLuz;

    @FXML private TextField txtNombreNave;
    @FXML private TextField txtNombreCapitan;

    @FXML private TextField txtPeso;

    @FXML private TextField txtCantidadCriatura;
    @FXML private TextField txtTipoCriatura;

    @FXML private CheckBox chkEscudo;
    @FXML private CheckBox chkArmas;

    @FXML private CheckBox chkFragilidad;
    @FXML private CheckBox chkHostilidad;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Encomienda> tabla;

    @FXML private TableColumn<Encomienda, Integer> colId;
    @FXML private TableColumn<Encomienda, String> colTipo;
    @FXML private TableColumn<Encomienda, String> colCodigo;
    @FXML private TableColumn<Encomienda, String> colDestino;
    @FXML private TableColumn<Encomienda, String> colEstado;
    @FXML private TableColumn<Encomienda, String> colCosto;

    @FXML private Label lblMensaje;

    private Encomienda encomiendaEnEdicion;

    @FXML
    private void initialize() {

        cbTipo.setItems(
                FXCollections.observableArrayList(
                        "Paquete",
                        "Criatura"
                )
        );

        cbEstado.setItems(
                FXCollections.observableArrayList(
                        "Recibido",
                        "En órbita",
                        "Entregado"
                )
        );

        cbPeligrosidad.setItems(
                FXCollections.observableArrayList(
                        "Hostil",
                        "Neutral",
                        "Pacifico"
                )
        );

        cbTipoNave.setItems(
                FXCollections.observableArrayList(
                        1,
                        2
                )
        );

        cbTipo.valueProperty().addListener(
                (obs, oldValue, newValue) -> actualizarCamposPorTipo()
        );

        colId.setCellValueFactory(
                c -> new SimpleObjectProperty<>(c.getValue().getId())
        );

        colTipo.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getTipo())
        );

        colCodigo.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getCodigo())
        );

        colDestino.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getDestino())
        );

        colEstado.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getEstado())
        );

        colCosto.setCellValueFactory(
                c -> new SimpleStringProperty(
                        String.valueOf(c.getValue().calcularCostoEnvio())
                )
        );

        cargarTabla();
        limpiarFormulario();
    }

    @FXML
    private void onRegistrar() {

        try {

            Encomienda encomienda = crearEncomiendaDesdeFormulario();

            if (encomiendaEnEdicion == null) {

                dao.insertar(encomienda);

                mostrarExito("Encomienda registrada correctamente.");

            } else {

                encomienda.setId(encomiendaEnEdicion.getId());

                dao.actualizar(encomienda);

                mostrarExito("Encomienda actualizada correctamente.");
            }

            cargarTabla();
            limpiarFormulario();

        } catch (Exception e) {

            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {

        Encomienda seleccionada =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarError("Seleccione una encomienda.");
            return;
        }

        encomiendaEnEdicion = seleccionada;

        cbTipo.setValue(seleccionada.getTipo());
        txtCodigo.setText(seleccionada.getCodigo());
        txtDestino.setText(seleccionada.getDestino());
        txtAniosLuz.setText(
                String.valueOf(
                        seleccionada.getAniosLuzFueraGalaxia()
                )
        );

        cbEstado.setValue(seleccionada.getEstado());
        cbPeligrosidad.setValue(
                seleccionada.getPeligrosidadDestino()
        );

        cbTipoNave.setValue(
                seleccionada.getNave().getTipoNave()
        );

        txtNombreNave.setText(
                seleccionada.getNave().getNombreNave()
        );

        txtNombreCapitan.setText(
                seleccionada.getNave().getNombreCapitan()
        );

        chkEscudo.setSelected(
                seleccionada.getNave().isTieneEscudo()
        );

        chkArmas.setSelected(
                seleccionada.getNave().isTieneArmas()
        );

        if (seleccionada instanceof Paquete paquete) {

            txtPeso.setText(
                    String.valueOf(paquete.getPeso())
            );

            chkFragilidad.setSelected(
                    paquete.isFragilidad()
            );

        } else if (seleccionada instanceof Criatura criatura) {

            txtCantidadCriatura.setText(
                    String.valueOf(
                            criatura.getCantidadCriatura()
                    )
            );

            txtTipoCriatura.setText(
                    criatura.getTipoCriatura()
            );

            chkHostilidad.setSelected(
                    criatura.getHostilidadCriatura()
            );
        }

        btnRegistrar.setText("Guardar cambios");
    }

    @FXML
    private void onEliminar() {

        Encomienda seleccionada =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarError("Seleccione una encomienda.");
            return;
        }

        try {

            dao.eliminar(seleccionada.getId());

            cargarTabla();

            mostrarExito("Registro eliminado.");

        } catch (PersistenciaException e) {

            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {

        limpiarFormulario();
    }

    private Encomienda crearEncomiendaDesdeFormulario() {

        int tipoNave = cbTipoNave.getValue();

        int tonelaje = tipoNave == 1 ? 50 : 25;

        Nave nave = new Nave(
                tipoNave,
                txtNombreNave.getText(),
                txtNombreCapitan.getText(),
                tonelaje,
                chkEscudo.isSelected(),
                chkArmas.isSelected()
        );

        String tipo = cbTipo.getValue();

        if ("Paquete".equals(tipo)) {

            return new Paquete(
                    0,
                    txtCodigo.getText(),
                    txtDestino.getText(),
                    nave,
                    cbEstado.getValue(),
                    cbPeligrosidad.getValue(),
                    Integer.parseInt(txtAniosLuz.getText()),
                    Integer.parseInt(txtPeso.getText()),
                    chkFragilidad.isSelected()
            );
        }

        return new Criatura(
                0,
                txtCodigo.getText(),
                txtDestino.getText(),
                nave,
                cbEstado.getValue(),
                cbPeligrosidad.getValue(),
                Integer.parseInt(txtAniosLuz.getText()),
                Integer.parseInt(txtCantidadCriatura.getText()),
                txtTipoCriatura.getText(),
                chkHostilidad.isSelected()
        );
    }

    private void cargarTabla() {

        try {

            tabla.setItems(
                    FXCollections.observableArrayList(
                            dao.obtenerTodos()
                    )
            );

        } catch (PersistenciaException e) {

            mostrarError(e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {

        boolean paquete =
                "Paquete".equals(cbTipo.getValue());

        txtPeso.setDisable(!paquete);
        chkFragilidad.setDisable(!paquete);

        txtCantidadCriatura.setDisable(paquete);
        txtTipoCriatura.setDisable(paquete);
        chkHostilidad.setDisable(paquete);
    }

    private void limpiarFormulario() {

        encomiendaEnEdicion = null;

        cbTipo.setValue(null);
        cbEstado.setValue(null);
        cbPeligrosidad.setValue(null);
        cbTipoNave.setValue(null);

        txtCodigo.clear();
        txtDestino.clear();
        txtAniosLuz.clear();

        txtNombreNave.clear();
        txtNombreCapitan.clear();

        txtPeso.clear();

        txtCantidadCriatura.clear();
        txtTipoCriatura.clear();

        chkEscudo.setSelected(false);
        chkArmas.setSelected(false);
        chkFragilidad.setSelected(false);
        chkHostilidad.setSelected(false);

        btnRegistrar.setText("Registrar");

        actualizarCamposPorTipo();
    }

    private void mostrarExito(String mensaje) {

        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {

        lblMensaje.setText(mensaje);
    }
}