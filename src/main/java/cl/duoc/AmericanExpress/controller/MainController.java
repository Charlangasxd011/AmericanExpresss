package cl.duoc.AmericanExpress.controller;

import cl.duoc.AmericanExpress.repository.EncomiendaRepository;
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
import java.util.List;
import cl.duoc.AmericanExpress.model.IProteccionEspecial;
public class MainController {

    private EncomiendaRepository repository;
    private List<Nave> naves;
    public void setRepository(EncomiendaRepository repository)
    {
        this.repository = repository;
        cargarNaves();
        cargarTabla();
    }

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
    @FXML private TableColumn<Encomienda, String> colNave;
    @FXML private TableColumn<Encomienda, String> colCapitan;
    @FXML private TableColumn<Encomienda, String> colDetalles;
    @FXML private TableColumn<Encomienda, String> colProteccion;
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
                        "En orbita",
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
        cbTipo.valueProperty().addListener(
                (obs, oldValue, newValue) -> actualizarCamposPorTipo()
        );
        cbTipoNave.valueProperty().addListener(
                (obs, oldValue, newValue) -> actualizarDatosNave()
        );
        cbPeligrosidad.valueProperty().addListener(
                (obs, oldValue, newValue) -> actualizarEquipamiento()
        );
        txtNombreNave.setEditable(false);
        txtNombreCapitan.setEditable(false);
        chkEscudo.setDisable(true);
        chkArmas.setDisable(true);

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
        colNave.setCellValueFactory(
                c -> new SimpleStringProperty(
                        c.getValue().getNombreNaveEnvio()
                )
        );

        colCapitan.setCellValueFactory(
                c -> new SimpleStringProperty(
                        c.getValue().getNombreCapitanEnvio()
                )
        );

        colDetalles.setCellValueFactory(c ->
        {
            Encomienda e = c.getValue();

            if (e instanceof Paquete paquete)
            {
                return new SimpleStringProperty(
                        paquete.getPeso() + " ton. / " +
                                (paquete.isFragilidad() ? "Frágil" : "No frágil")
                );
            }
            else if (e instanceof Criatura criatura)
            {
                return new SimpleStringProperty(
                        criatura.getCantidadCriatura() + " / " +
                                criatura.getTipoCriatura() + " / " +
                                (criatura.getHostilidadCriatura() ? "Hostil" : "Pacífica")
                );
            }

            return new SimpleStringProperty("");
        });

        colProteccion.setCellValueFactory(c ->
        {
            if (c.getValue() instanceof IProteccionEspecial proteccion)
            {
                return new SimpleStringProperty(
                        proteccion.requiereProteccionEspecial() ? "Sí" : "No"
                );
            }

            return new SimpleStringProperty("No");
        });
        colEstado.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getEstado())
        );

        colCosto.setCellValueFactory(
                c -> new SimpleStringProperty(
                        String.valueOf(c.getValue().calcularCostoEnvio())
                )
        );

        limpiarFormulario();
    }

    @FXML
    private void onRegistrar() {

        try {

            Encomienda encomienda = crearEncomiendaDesdeFormulario();
            validarCapacidad(encomienda);
            for (Encomienda e : repository.obtenerTodos())
            {
                if (e.getCodigo().equals(encomienda.getCodigo())
                        && encomiendaEnEdicion == null)
                {
                    throw new IllegalArgumentException("El código ingresado ya existe.");
                }
            }
            if (encomiendaEnEdicion == null) {

                repository.insertar(encomienda);

                mostrarExito("Encomienda registrada correctamente.");

            } else {

                encomienda.setId(encomiendaEnEdicion.getId());

                repository.actualizar(encomienda);

                mostrarExito("Encomienda actualizada correctamente.");
            }

            cargarTabla();
            limpiarFormulario();
            cargarNaves();

        } catch (NumberFormatException e) {

            mostrarError("Debe ingresar números enteros en los campos numéricos.");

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

        if ("Entregado".equals(seleccionada.getEstado()))
        {
            mostrarError("No se puede editar una encomienda entregada.");
            return;
        }

        encomiendaEnEdicion = seleccionada;

        cbTipo.setDisable(true);
        txtCodigo.setEditable(false);

        cbTipo.setValue(seleccionada.getTipo());
        txtCodigo.setText(seleccionada.getCodigo());
        txtDestino.setText(seleccionada.getDestino());
        txtAniosLuz.setText(
                String.valueOf(seleccionada.getAniosLuzFueraGalaxia())
        );

        cbEstado.setDisable(false);

        if ("Recibido".equals(seleccionada.getEstado()))
        {
            cbEstado.setItems(
                    FXCollections.observableArrayList(
                            "Recibido", "En orbita"
                    )
            );
        }
        else if ("En orbita".equals(seleccionada.getEstado()))
        {
            cbEstado.setItems(
                    FXCollections.observableArrayList(
                            "En orbita", "Entregado"
                    )
            );
        }

        cbEstado.setValue(seleccionada.getEstado());
        cbPeligrosidad.setValue(seleccionada.getPeligrosidadDestino());

        cbTipoNave.setValue(seleccionada.getNave().getTipoNave());

        actualizarDatosNave();

        txtNombreNave.setText(seleccionada.getNombreNaveEnvio());
        txtNombreCapitan.setText(seleccionada.getNombreCapitanEnvio());

        chkEscudo.setSelected(seleccionada.isActivarEscudo());
        chkArmas.setSelected(seleccionada.isActivarArmas());

        if (seleccionada instanceof Paquete paquete)
        {
            txtPeso.setText(String.valueOf(paquete.getPeso()));
            chkFragilidad.setSelected(paquete.isFragilidad());
        }
        else if (seleccionada instanceof Criatura criatura)
        {
            txtCantidadCriatura.setText(
                    String.valueOf(criatura.getCantidadCriatura())
            );

            txtTipoCriatura.setText(criatura.getTipoCriatura());
            chkHostilidad.setSelected(criatura.getHostilidadCriatura());
        }

        boolean enOrbita = "En orbita".equals(seleccionada.getEstado());

        txtDestino.setEditable(!enOrbita);
        txtAniosLuz.setEditable(!enOrbita);
        cbPeligrosidad.setDisable(enOrbita);
        cbTipoNave.setDisable(enOrbita);

        if (enOrbita)
        {
            txtNombreNave.setEditable(false);
            txtNombreCapitan.setEditable(false);
            chkEscudo.setDisable(true);
            chkArmas.setDisable(true);

            txtPeso.setDisable(true);
            chkFragilidad.setDisable(true);
            txtCantidadCriatura.setDisable(true);
            txtTipoCriatura.setDisable(true);
            chkHostilidad.setDisable(true);
        }
        else
        {
            actualizarCamposPorTipo();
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
        if (!"Recibido".equals(seleccionada.getEstado()))
        {
            mostrarError("Solo se pueden eliminar encomiendas recibidas.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar encomienda");
        confirmacion.setContentText("¿Está seguro de eliminar esta encomienda?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
        {
            return;
        }
        try {

            repository.eliminar(seleccionada.getId());
            limpiarFormulario();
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

        Nave nave = null;

        if (cbTipoNave.getValue() == null || naves == null)
        {
            throw new IllegalArgumentException("Debe seleccionar una nave.");
        }

        for (Nave n : naves)
        {
            if (n.getTipoNave() == cbTipoNave.getValue())
            {
                nave = n;
                break;
            }
        }

        if (nave == null)
        {
            throw new IllegalArgumentException("Nave no encontrada.");
        }

        String tipo = cbTipo.getValue();
        if (tipo == null)
        {
            throw new IllegalArgumentException("Debe seleccionar un tipo de encomienda.");
        }
        String codigo = txtCodigo.getText();
        if (txtDestino.getText().trim().isEmpty())
        {
            throw new IllegalArgumentException("Debe ingresar un destino.");
        }

        if (cbPeligrosidad.getValue() == null)
        {
            throw new IllegalArgumentException("Debe seleccionar la peligrosidad del destino.");
        }
        if ("Paquete".equals(tipo) && !codigo.matches("[0-9]{3}CD"))
        {
            throw new IllegalArgumentException("El código del paquete debe tener el formato 001CD.");
        }

        if ("Criatura".equals(tipo) && !codigo.matches("KTR[0-9]{3}"))
        {
            throw new IllegalArgumentException("El código de la criatura debe tener el formato KTR001.");
        }
        Encomienda encomienda;

        if ("Paquete".equals(tipo))
        {
            encomienda = new Paquete(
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
        else
        {
            if (txtTipoCriatura.getText().trim().isEmpty())
            {
                throw new IllegalArgumentException("Debe ingresar el tipo de criatura.");
            }

            encomienda = new Criatura(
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

        encomienda.setActivarEscudo(chkEscudo.isSelected());
        encomienda.setActivarArmas(chkArmas.isSelected());
        encomienda.setNombreNaveEnvio(txtNombreNave.getText().trim());
        encomienda.setNombreCapitanEnvio(txtNombreCapitan.getText().trim());

        return encomienda;
    }
    private void validarCapacidad(Encomienda encomienda)
            throws PersistenciaException
    {
        int pesoTotal = 0;
        int cantidadTotal = 0;

        if ("Entregado".equals(encomienda.getEstado()))
        {
            return;
        }

        for (Encomienda e : repository.obtenerTodos())
        {
            if ("Entregado".equals(e.getEstado()))
            {
                continue;
            }

            if (encomiendaEnEdicion != null
                    && e.getId() == encomiendaEnEdicion.getId())
            {
                continue;
            }

            if (e.getNave().getTipoNave() ==
                    encomienda.getNave().getTipoNave())
            {
                if (e instanceof Paquete paquete)
                {
                    pesoTotal += paquete.getPeso();
                }
                else if (e instanceof Criatura criatura)
                {
                    cantidadTotal += criatura.getCantidadCriatura();
                }
            }
        }

        if (encomienda instanceof Paquete paquete)
        {
            pesoTotal += paquete.getPeso();
        }
        else if (encomienda instanceof Criatura criatura)
        {
            cantidadTotal += criatura.getCantidadCriatura();
        }

        if (pesoTotal > encomienda.getNave().getTonelaje())
        {
            throw new IllegalArgumentException("La nave supera su capacidad de tonelaje.");
        }

        if (cantidadTotal > 5)
        {
            throw new IllegalArgumentException("La nave no puede transportar más de 5 criaturas.");
        }
        if (cantidadTotal == 5 && pesoTotal > 0)
        {
            throw new IllegalArgumentException("Una nave con 5 criaturas no puede transportar paquetes.");
        }

        if (pesoTotal == encomienda.getNave().getTonelaje()
                && cantidadTotal > 0)
        {
            throw new IllegalArgumentException("Una nave con tonelaje completo no puede transportar criaturas.");
        }
    }
    private void cargarTabla() {

        try {

            tabla.setItems(
                    FXCollections.observableArrayList(
                            repository.obtenerTodos()
                    )
            );

        } catch (PersistenciaException e) {

            mostrarError(e.getMessage());
        }
    }
    private void cargarNaves()
    {
        try
        {
            naves = repository.obtenerNaves();
            cbTipoNave.getItems().clear();

            for (Nave nave : naves)
            {
                cbTipoNave.getItems().add(nave.getTipoNave());
            }
        }
        catch (PersistenciaException e)
        {
            mostrarError(e.getMessage());
        }
    }
    private void actualizarDatosNave()
    {
        txtNombreNave.setEditable(false);
        txtNombreCapitan.setEditable(false);

        chkEscudo.setSelected(false);
        chkArmas.setSelected(false);

        chkEscudo.setDisable(true);
        chkArmas.setDisable(true);

        if (cbTipoNave.getValue() == null || naves == null)
        {
            return;
        }

        for (Nave nave : naves)
        {
            if (nave.getTipoNave() == cbTipoNave.getValue())
            {
                txtNombreNave.setText(nave.getNombreNave());
                txtNombreCapitan.setText(nave.getNombreCapitan());

                actualizarEquipamiento();

                boolean naveLibre = true;

                try
                {
                    for (Encomienda e : repository.obtenerTodos())
                    {
                        if (e.getNave().getTipoNave() == nave.getTipoNave()
                                && !"Entregado".equals(e.getEstado()))
                        {
                            naveLibre = false;
                            break;
                        }
                    }

                    txtNombreNave.setEditable(naveLibre);
                    txtNombreCapitan.setEditable(naveLibre);
                }
                catch (PersistenciaException e)
                {
                    mostrarError(e.getMessage());
                }

                break;
            }
        }
    }
    private void actualizarCamposPorTipo()
    {
        boolean paquete = "Paquete".equals(cbTipo.getValue());
        boolean criatura = "Criatura".equals(cbTipo.getValue());

        txtPeso.setDisable(!paquete);
        chkFragilidad.setDisable(!paquete);

        txtCantidadCriatura.setDisable(!criatura);
        txtTipoCriatura.setDisable(!criatura);
        chkHostilidad.setDisable(!criatura);
    }
    private void actualizarEquipamiento()
    {
        chkEscudo.setDisable(true);
        chkArmas.setDisable(true);

        if (cbTipoNave.getValue() == null || naves == null
                || cbPeligrosidad.getValue() == null
                || "Pacifico".equals(cbPeligrosidad.getValue()))
        {
            chkEscudo.setSelected(false);
            chkArmas.setSelected(false);
            return;
        }

        for (Nave nave : naves)
        {
            if (nave.getTipoNave() == cbTipoNave.getValue())
            {
                chkEscudo.setDisable(!nave.isTieneEscudo());
                chkArmas.setDisable(!nave.isTieneArmas());
                break;
            }
        }
    }
    private void limpiarFormulario() {

        encomiendaEnEdicion = null;
        cbTipo.setDisable(false);
        txtCodigo.setEditable(true);

        txtDestino.setEditable(true);
        txtAniosLuz.setEditable(true);
        cbPeligrosidad.setDisable(false);
        cbTipoNave.setDisable(false);

        cbTipo.setValue(null);

        cbEstado.setItems(
                FXCollections.observableArrayList("Recibido")
        );

        cbEstado.setValue("Recibido");
        cbEstado.setDisable(true);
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