package cl.duoc.inmobiliaria.controller;

import cl.duoc.inmobiliaria.model.Casa;
import cl.duoc.inmobiliaria.model.Departamento;
import cl.duoc.inmobiliaria.model.Vivienda;
import cl.duoc.inmobiliaria.repository.ViviendaRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.ArrayList;

public class ViviendaController {
    @FXML
    private Label labelAlerta;
    @FXML
    private Button buttonRegisto;
    @FXML
    private Button buttonCancelar;
    @FXML
    private ComboBox<String> comboBoxTipo;
    @FXML
    private TextField textFieldCodigo;
    @FXML
    private TextField textFieldSuperficie;
    @FXML
    private TextField textFieldHabitaciones;
    @FXML
    private TextField textFieldPiso;
    @FXML
    private CheckBox checkBoxGasto;
    @FXML
    private CheckBox checkBoxEstacionamiento;
    @FXML
    private CheckBox checkBoxPatio;
    @FXML
    private TableView <Vivienda> tableViewVivienda;
    @FXML
    private TableColumn <Vivienda, String> tableColumnCodigo;
    @FXML
    private TableColumn <Vivienda, Double> tableColumnSuperficie;
    @FXML
    private TableColumn <Vivienda, Integer> tableColumnHabitaciones;
    @FXML
    private TableColumn <Vivienda, Double> tableColumnCostoArriendo;
    @FXML
    private TableColumn <Vivienda, String> tableColumnTipo;

    //ESTE ARRAY ES MUY IMPORTANTEEEEEEEEEEEE
    ArrayList<Vivienda> viviendas = new ArrayList<>();

public void initialize() throws SQLException {
 //INITIALIZE PARA INICIAR LOS DATOS DE NUESTRO PROGRAMA APENAS ABRA
    comboBoxTipo.getItems().addAll("Casa","Departamento");
    comboBoxTipo.setOnAction(event -> {
        String seleccion = comboBoxTipo.getValue();
        if("Casa".equals(seleccion)){
            checkBoxGasto.setDisable(true);
            checkBoxEstacionamiento.setDisable(true);
            checkBoxPatio.setDisable(false);
            textFieldPiso.setDisable(true);
            labelAlerta.setText("¿Tiene patio?");
        }else{
                checkBoxGasto.setDisable(false);
                checkBoxEstacionamiento.setDisable(false);
                checkBoxPatio.setDisable(true);
                textFieldPiso.setDisable(false);
                labelAlerta.setText("Ingrese piso, si cuenta con estacionamiento asignado y si tiene gastos comunes al día");
        }
    });

}
@FXML
public void registrarVivienda(){

    //REGISTRAR UNA VIVIENDA, SI HAY UNA CONDICION EN EL INTERFACE(CONTRATO), VA UN IF Y SE EDITA
    try{
        if(comboBoxTipo.getValue()==null){
            labelAlerta.setText("El tipo de vivienda no puede estar vacío");
            return;
        }else{
            Vivienda V;
            String codigo= textFieldCodigo.getText();
            Double superficie= Double.valueOf(textFieldSuperficie.getText());
            int habitaciones= Integer.parseInt(textFieldHabitaciones.getText());


            String tipo = comboBoxTipo.getValue();
            if(tipo.equals("Casa")){
                boolean tienePatio= checkBoxPatio.isSelected();
                V = new Casa(codigo,superficie,habitaciones,tienePatio);

            }else{
                int piso= Integer.parseInt(textFieldPiso.getText());
                boolean gastoComunAlDia= checkBoxGasto.isSelected();

                V = new Departamento(codigo,superficie,habitaciones,piso,gastoComunAlDia);
                if(checkBoxEstacionamiento.isSelected()){
                    ((Departamento)V).asignarEstacionamiento();
                }
            }
            boolean res = new ViviendaRepository().agregarVivienda(V);
            if(res) {
                mostrarAlerta("Vivienda agregada.");
                limpiar();
                cargarTabla();
            }else{
                mostrarAlerta("Vivienda no registrada.");
            }

        }
    }catch (NumberFormatException ex){
        labelAlerta.setText("Debes ingresar numeros en los campos numericos.");
    } catch(Exception e){
        labelAlerta.setText("Debes registrar una vivienda");
    }
}
@FXML
    public void eliminarVivienda(){
    try{
        Vivienda v = tableViewVivienda.getSelectionModel().getSelectedItem();
        if(v==null){
            labelAlerta.setText("Error, debes seleccionar una vivienda de la columna");
            return;
        }else{
            boolean res = new ViviendaRepository().eliminarVivienda(v.getCodigo());{
             if(res){
                cargarTabla();
                mostrarAlerta("Vivienda eliminada.");
                limpiar();
            }else{
             mostrarAlerta("Debes seleccionar una vivienda");}
            }


        }
    } catch (Exception e) {
        labelAlerta.setText("Debes seleccionar una vivienda.");
    }
    }


public void limpiar(){
    comboBoxTipo.setValue(null);

    checkBoxEstacionamiento.setDisable(true);
    checkBoxPatio.setDisable(true);
    checkBoxGasto.setDisable(true);

    checkBoxEstacionamiento.setSelected(false);
    checkBoxPatio.setSelected(false);
    checkBoxGasto.setSelected(false);

    textFieldPiso.setText("");
    textFieldCodigo.setText("");
    textFieldHabitaciones.setText("");
    textFieldSuperficie.setText("");
    labelAlerta.setText("");
}

public void mostrarAlerta(String mensaje){
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setContentText(mensaje);
        alerta.show();
    }

public void cargarTabla() throws SQLException {
    tableColumnCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
    tableColumnTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
    tableColumnHabitaciones.setCellValueFactory(new PropertyValueFactory<>("habitaciones"));
    tableColumnCostoArriendo.setCellValueFactory(new PropertyValueFactory<>("costoArriendo"));

    ObservableList<Vivienda> data = FXCollections.observableArrayList(
            new ViviendaRepository().verViviendas()
    );
    tableViewVivienda.setItems(data);
}
}
