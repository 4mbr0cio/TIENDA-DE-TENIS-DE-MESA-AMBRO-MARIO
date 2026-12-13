package cl.duoc.tenis.controlador;

import cl.duoc.tenis.datos.TiendaRepository;
import cl.duoc.tenis.modelo.LineaCarrito;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.SQLException;

public final class CarritoController {
    @FXML private TableView<LineaCarrito> tabla;
    @FXML private TableColumn<LineaCarrito,String> colSku, colDescripcion, colUnitario, colSubtotal;
    @FXML private TableColumn<LineaCarrito,Integer> colCantidad;
    @FXML private Label total, estado;
    @FXML private Button quitarBtn, vaciarBtn, volverBtn;
    private TiendaRepository repo;

    @FXML private void initialize() {
        tabla.setPlaceholder(new Label("El carrito está vacío"));
        quitarBtn.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        vaciarBtn.disableProperty().bind(javafx.beans.binding.Bindings.isEmpty(tabla.getItems()));
        volverBtn.setCancelButton(true);
        VistaUtil.columna(colSku, LineaCarrito::sku);
        VistaUtil.columna(colDescripcion, LineaCarrito::descripcion);
        VistaUtil.columna(colCantidad, LineaCarrito::cantidad);
        VistaUtil.columna(colUnitario, l -> VistaUtil.pesos(l.unitario()));
        VistaUtil.columna(colSubtotal, l -> VistaUtil.pesos(l.subtotal()));
    }

    public void configurar(TiendaRepository repo) {
        this.repo = repo;
        try { recargar(); }
        catch (SQLException e) { estado.setText(VistaUtil.mensajeSql(e)); }
    }

    private void recargar() throws SQLException {
        tabla.getItems().setAll(repo.carrito());
        total.setText("Total: " + VistaUtil.pesos(repo.total(tabla.getItems())));
        estado.setText("");
    }

    @FXML private void quitar() {
        LineaCarrito linea = tabla.getSelectionModel().getSelectedItem();
        if (linea == null) { estado.setText("Selecciona una línea del carrito."); return; }
        try { repo.quitar(linea); recargar(); }
        catch (IllegalArgumentException e) { estado.setText(e.getMessage()); }
        catch (SQLException e) { estado.setText(VistaUtil.mensajeSql(e)); }
    }

    @FXML private void vaciar() {
        if (tabla.getItems().isEmpty() || !VistaUtil.confirmar(tabla,"¿Vaciar el carrito de compra?")) return;
        try { repo.vaciarCarrito(); recargar(); }
        catch (SQLException e) { estado.setText(VistaUtil.mensajeSql(e)); }
    }

    @FXML private void cerrar() { ((Stage) tabla.getScene().getWindow()).close(); }
}
