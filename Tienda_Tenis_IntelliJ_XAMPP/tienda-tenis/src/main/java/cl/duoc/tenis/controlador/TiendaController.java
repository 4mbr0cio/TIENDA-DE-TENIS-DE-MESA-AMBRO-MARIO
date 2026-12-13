package cl.duoc.tenis.controlador;

import cl.duoc.tenis.Aplicacion;
import cl.duoc.tenis.datos.TiendaRepository;
import cl.duoc.tenis.modelo.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public final class TiendaController {
    @FXML private TextField sku, marca, nombre, precio, stock, costo, descuento, totalArmado, cantidad, buscar;
    @FXML private ComboBox<TipoProducto> tipo;
    @FXML private ComboBox<String> color;
    @FXML private ComboBox<Goma> derecha, reves;
    @FXML private ComboBox<Madero> madero;
    @FXML private CheckBox armado, socio;
    @FXML private Label estado;
    @FXML private Button nuevoBtn, guardarBtn, actualizarBtn, eliminarBtn;
    @FXML private Button buscarBtn, agregarBtn, verCarritoBtn, recargarBtn;
    @FXML private TableView<Producto> catalogo;
    @FXML private TableColumn<Producto,Long> colId;
    @FXML private TableColumn<Producto,Integer> colStock;
    @FXML private TableColumn<Producto,String> colSku, colDescripcion, colPrecio, colValor;

    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private final FilteredList<Producto> filtrados = new FilteredList<>(productos);
    private TiendaRepository repo;
    private Producto seleccionado;

    @FXML private void initialize() {
        nuevoBtn.setTooltip(new Tooltip("Limpia el formulario para crear un producto"));
        guardarBtn.setTooltip(new Tooltip("Guarda un producto nuevo"));
        actualizarBtn.setTooltip(new Tooltip("Guarda los cambios del producto seleccionado"));
        eliminarBtn.setTooltip(new Tooltip("Elimina el producto seleccionado después de confirmar"));
        buscarBtn.setTooltip(new Tooltip("El catálogo se filtra mientras escribes"));
        agregarBtn.setTooltip(new Tooltip("Agrega el producto seleccionado o el armado de paleta"));
        verCarritoBtn.setTooltip(new Tooltip("Abre el detalle del carrito de compra"));
        recargarBtn.setTooltip(new Tooltip("Borra la búsqueda y vuelve a leer el catálogo"));
        tipo.getItems().setAll(TipoProducto.values());
        color.getItems().setAll("Negro","Rojo","Azul","Verde","Natural");
        catalogo.setPlaceholder(new Label("No hay productos para mostrar"));
        SortedList<Producto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(catalogo.comparatorProperty());
        catalogo.setItems(ordenados);
        buscar.textProperty().addListener((o, anterior, actual) -> buscarProductos());
        VistaUtil.columna(colId, Producto::getId);
        VistaUtil.columna(colSku, Producto::getSku);
        VistaUtil.columna(colDescripcion, Producto::getDescripcion);
        VistaUtil.columna(colStock, Producto::getStock);
        VistaUtil.columna(colPrecio, p -> VistaUtil.pesos(p.subtotal()));
        VistaUtil.columna(colValor, p -> VistaUtil.pesos(p.subtotal(p.getStock())));
        catalogo.getSelectionModel().selectedItemProperty().addListener((o,a,p) -> seleccionar(p));
        armado.selectedProperty().addListener((o,a,b) -> controlesArmado());
        socio.selectedProperty().addListener((o,a,b) -> controlesArmado());
        derecha.valueProperty().addListener((o,a,b) -> actualizarVistaArmado());
        reves.valueProperty().addListener((o,a,b) -> actualizarVistaArmado());
        madero.valueProperty().addListener((o,a,b) -> actualizarVistaArmado());
        costo.textProperty().addListener((o,a,b) -> actualizarVistaArmado());
        descuento.textProperty().addListener((o,a,b) -> actualizarVistaArmado());
        controlesArmado();
    }

    public void configurar(TiendaRepository repo) {
        this.repo = repo;
        recargar();
    }

    @FXML private void recargar() {
        procesar(() -> {
            buscar.clear();
            cargar();
            informar("Catálogo cargado: " + catalogo.getItems().size() + " producto(s).");
        });
    }

    private void cargar() throws SQLException {
        List<Producto> todos = repo.listar();
        catalogo.getSelectionModel().clearSelection();
        productos.setAll(todos);
        List<Goma> gomas = todos.stream().filter(Goma.class::isInstance).map(Goma.class::cast).toList();
        List<Madero> maderos = todos.stream().filter(Madero.class::isInstance).map(Madero.class::cast).toList();
        derecha.setValue(null); reves.setValue(null); madero.setValue(null);
        derecha.getItems().setAll(gomas);
        reves.getItems().setAll(gomas);
        madero.getItems().setAll(maderos);
    }

    @FXML private void buscarProductos() {
        if (repo == null) return;
        catalogo.getSelectionModel().clearSelection();
        filtrados.setPredicate(repo.criterioBusqueda(buscar.getText()));
        informar("Resultados: " + filtrados.size());
    }

    @FXML private void nuevo() {
        catalogo.getSelectionModel().clearSelection();
        seleccionado = null;
        sku.clear(); marca.clear(); nombre.clear(); precio.clear(); stock.clear();
        tipo.setValue(null); color.setValue(null); color.getEditor().clear(); cantidad.setText("1");
        sku.requestFocus();
        informar("Completa los datos y pulsa Guardar.");
    }

    @FXML private void guardar() {
        procesar(() -> {
            if (seleccionado != null) throw new IllegalArgumentException("Pulsa Nuevo antes de crear otro producto.");
            long id = repo.crear(leer(null));
            cargar();
            nuevo();
            informar("Producto guardado (ID " + id + ").");
        });
    }

    @FXML private void actualizar() {
        procesar(() -> {
            long id = seleccionado().getId();
            repo.actualizar(leer(id));
            cargar();
            nuevo();
            informar("Producto actualizado.");
        });
    }

    @FXML private void eliminar() {
        procesar(() -> {
            Producto p = seleccionado();
            if (!VistaUtil.confirmar(catalogo, "¿Eliminar el producto " + p.getSku() + "?")) return;
            repo.eliminar(p.getId());
            cargar();
            nuevo();
            informar("Producto eliminado.");
        });
    }

    @FXML private void agregar() {
        procesar(() -> {
            if (armado.isSelected()) {
                repo.agregarAlCarrito(leerArmado());
                informar("Armado agregado al carrito.");
            } else {
                int unidades = VistaUtil.entero(cantidad.getText(), "Cantidad", 1);
                repo.agregarAlCarrito(seleccionado().getId(), unidades);
                informar("Producto agregado al carrito.");
            }
        });
    }

    @FXML private void verCarrito() {
        try {
            FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource("carrito.fxml"));
            Scene scene = new Scene(loader.load());
            CarritoController controller = loader.getController();
            controller.configurar(repo);
            Stage ventana = new Stage();
            ventana.setTitle("Carrito de compra");
            ventana.initOwner(catalogo.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(scene);
            ventana.showAndWait();
        } catch (IOException e) {
            informar("No se pudo abrir la vista del carrito.");
        }
    }

    private void seleccionar(Producto p) {
        seleccionado = p;
        if (p == null) return;
        sku.setText(p.getSku()); marca.setText(p.getMarca().getNombre()); nombre.setText(p.getNombre());
        tipo.setValue(p.getTipo()); color.setValue(p.getColor());
        color.getEditor().setText(p.getColor() == null ? "" : p.getColor());
        precio.setText(p.getPrecio().toPlainString()); stock.setText(Integer.toString(p.getStock()));
    }

    private Producto seleccionado() {
        if (seleccionado == null) throw new IllegalArgumentException("Selecciona un producto de la tabla.");
        return seleccionado;
    }

    private Producto leer(Long id) {
        return Producto.crear(tipo.getValue(), id, sku.getText(), new Marca(null, marca.getText()),
            nombre.getText(), color.getEditor().getText(), VistaUtil.decimal(precio.getText(), "Precio", false),
            VistaUtil.entero(stock.getText(), "Stock", 0));
    }

    private Armado leerArmado() {
        BigDecimal pct = socio.isSelected() ? VistaUtil.decimal(descuento.getText(), "Descuento", false) : BigDecimal.ZERO;
        return new Armado(derecha.getValue(), reves.getValue(), madero.getValue(),
            VistaUtil.decimal(costo.getText(), "Costo de armado", true), pct);
    }

    private void controlesArmado() {
        boolean activo = armado.isSelected();
        derecha.setDisable(!activo); reves.setDisable(!activo); madero.setDisable(!activo);
        costo.setDisable(!activo); socio.setDisable(!activo);
        descuento.setDisable(!activo || !socio.isSelected());
        cantidad.setDisable(activo);
        actualizarVistaArmado();
    }

    private void actualizarVistaArmado() {
        if (!armado.isSelected()) { totalArmado.clear(); return; }
        try { totalArmado.setText(VistaUtil.pesos(leerArmado().total())); }
        catch (IllegalArgumentException e) { totalArmado.clear(); }
    }

    private void informar(String mensaje) { estado.setText(mensaje); }

    @FunctionalInterface private interface Accion { void ejecutar() throws SQLException; }
    private void procesar(Accion accion) {
        if (repo == null) return;
        try { accion.ejecutar(); }
        catch (IllegalArgumentException e) { informar(e.getMessage()); }
        catch (SQLException e) { informar(VistaUtil.mensajeSql(e)); }
    }
}
