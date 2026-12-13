package cl.duoc.tenis;

import cl.duoc.tenis.controlador.*;
import cl.duoc.tenis.datos.*;
import cl.duoc.tenis.modelo.*;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class TiendaTest {
    private TiendaRepository base() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        Conexion conexion = () -> DriverManager.getConnection(url);
        try (Connection c = conexion.abrir(); Statement s = c.createStatement()) {
            String sql = Files.readString(Path.of("sql/02_esquema.sql")).replaceFirst("(?i)^USE tienda_tenis;", "");
            s.execute(sql);
            s.execute(sql); // La inicialización debe ser repetible.
        }
        return new TiendaRepository(new JdbcTiendaDao(conexion));
    }

    private Producto p(TipoProducto tipo, Long id, String sku, String marca, int precio, int stock) {
        return Producto.crear(tipo, id, sku, new Marca(null, marca), "Demo", "Negro",
            BigDecimal.valueOf(precio), stock);
    }

    @Test void crudYValidaciones() throws Exception {
        TiendaRepository r = base();
        long id = r.crear(p(TipoProducto.GOMA, null, "G-1", "Test", 5000, 3));
        Producto goma = r.buscar("g-1").getFirst();
        assertInstanceOf(Goma.class, goma);
        assertEquals(id, goma.getId());
        assertEquals(new BigDecimal("15000"), goma.subtotal(3));
        assertThrows(SQLException.class, () -> r.crear(p(TipoProducto.GOMA, null, "G-1", "Otra", 5000, 3)));
        r.actualizar(p(TipoProducto.MADERO, id, "M-1", "Test", 10000, 2));
        assertInstanceOf(Madero.class, r.listar().getFirst());
        r.actualizar(r.listar().getFirst()); // Guardar sin cambios también es válido.
        r.eliminar(id);
        assertTrue(r.listar().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> r.eliminar(id));
        assertThrows(IllegalArgumentException.class, () -> r.actualizar(p(TipoProducto.MADERO, id, "M-1", "Test", 10000, 2)));
        assertThrows(IllegalArgumentException.class, () -> p(TipoProducto.MADERO, null, "M-2", "Test", 0, 5));
    }

    @Test void cierraConexionEnConsultasYTransaccionesFallidas() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        AtomicInteger cierres = new AtomicInteger();
        Conexion conexion = new Conexion() {
            @Override public Connection abrir() throws SQLException { return DriverManager.getConnection(url); }
            @Override public void cerrar(Connection c) throws SQLException {
                Conexion.super.cerrar(c);
                if (c.isClosed()) cierres.incrementAndGet();
            }
        };
        try (Connection c = conexion.abrir(); Statement stmt = c.createStatement()) {
            stmt.execute(Files.readString(Path.of("sql/02_esquema.sql")).replaceFirst("(?i)^USE tienda_tenis;", ""));
        }
        TiendaRepository repositorio = new TiendaRepository(new JdbcTiendaDao(conexion));
        assertTrue(repositorio.listar().isEmpty());
        assertEquals(1, cierres.get());
        assertThrows(IllegalArgumentException.class, () -> repositorio.eliminar(999L));
        assertEquals(2, cierres.get());
        assertTrue(repositorio.listar().isEmpty());
        assertEquals(3, cierres.get());
    }

    @Test void reservaCarritoYArmado() throws Exception {
        TiendaRepository r = base();
        long gomaId = r.crear(p(TipoProducto.GOMA, null, "G-2", "Test", 4000, 3));
        r.crear(p(TipoProducto.MADERO, null, "M-2", "Test", 10000, 1));
        Goma goma = (Goma) r.buscar("G-2").getFirst();
        Madero madero = (Madero) r.buscar("M-2").getFirst();
        Armado a = new Armado(goma, goma, madero, new BigDecimal("2000"), new BigDecimal("10"));
        assertEquals(new BigDecimal("18000"), a.total());
        r.agregarAlCarrito(a);
        r.agregarAlCarrito(gomaId);
        assertThrows(IllegalArgumentException.class, () -> r.agregarAlCarrito(gomaId));
        assertThrows(IllegalArgumentException.class, () -> r.eliminar(gomaId));
        assertThrows(IllegalArgumentException.class, () -> r.actualizar(p(TipoProducto.GOMA,gomaId,"G-2","Test",4000,2)));
        assertEquals(2, r.carrito().size());
        assertEquals(new BigDecimal("22000"), r.total(r.carrito()));
        r.quitar(r.carrito().stream().filter(l -> l.tipo() == LineaCarrito.Tipo.ARMADO).findFirst().orElseThrow());
        r.agregarAlCarrito(gomaId, 2);
        assertEquals(3, r.carrito().getFirst().cantidad());
        r.vaciarCarrito();
        assertTrue(r.carrito().isEmpty());
        r.eliminar(gomaId);
    }

    @Test void interfazJavaFxBotonesYCarrito() throws Exception {
        if (System.getProperty("os.name").startsWith("Linux") && System.getenv("DISPLAY") == null) {
            System.setProperty("glass.platform", "Monocle");
            System.setProperty("monocle.platform", "Headless");
            System.setProperty("prism.order", "sw");
        }
        TiendaRepository repo = base();
        CompletableFuture<Void> salida = new CompletableFuture<>();
        Platform.startup(() -> {});
        Platform.runLater(() -> {
            Stage stage = new Stage();
            try {
                FXMLLoader f = new FXMLLoader(Aplicacion.class.getResource("tienda.fxml"));
                Scene scene = new Scene(f.load());
                ((TiendaController) f.getController()).configurar(repo);
                stage.setScene(scene); stage.show();
                text(scene,"#sku").setText("GUI-1");
                text(scene,"#marca").setText("Equipo");
                text(scene,"#nombre").setText("Funda");
                text(scene,"#precio").setText("5000");
                text(scene,"#stock").setText("4");
                @SuppressWarnings("unchecked")
                ComboBox<TipoProducto> tipo = (ComboBox<TipoProducto>) scene.lookup("#tipo");
                tipo.setValue(TipoProducto.ACCESORIO);
                fire(scene,"#guardarBtn");
                assertEquals(1,repo.listar().size());
                assertTrue(((Label)scene.lookup("#estado")).getText().startsWith("Producto guardado"));
                @SuppressWarnings("unchecked")
                TableView<Producto> catalogo = (TableView<Producto>) scene.lookup("#catalogo");
                catalogo.getSelectionModel().select(0);
                text(scene,"#precio").setText("6000");
                fire(scene,"#actualizarBtn");
                assertEquals(new BigDecimal("6000"),repo.listar().getFirst().getPrecio());
                text(scene,"#buscar").setText("sin coincidencias");
                assertTrue(catalogo.getItems().isEmpty()); // Sin pulsar Buscar ni Enter.
                text(scene,"#buscar").setText("  fuN ");
                assertEquals(1, catalogo.getItems().size());
                text(scene,"#buscar").clear();
                assertEquals(1, catalogo.getItems().size());
                fire(scene,"#recargarBtn");
                catalogo.getSelectionModel().select(0);
                text(scene,"#cantidad").setText("2");
                fire(scene,"#agregarBtn");
                assertEquals(new BigDecimal("12000"),repo.total(repo.carrito()));
                FXMLLoader carrito = new FXMLLoader(Aplicacion.class.getResource("carrito.fxml"));
                Scene otra = new Scene(carrito.load());
                ((CarritoController)carrito.getController()).configurar(repo);
                TableView<?> tablaCarrito = (TableView<?>) otra.lookup("#tabla");
                assertEquals(1, tablaCarrito.getItems().size());
                assertTrue(((Label) otra.lookup("#total")).getText().contains("12"));
                Button quitar = (Button) otra.lookup("#quitarBtn");
                assertTrue(quitar.isDisabled());
                tablaCarrito.getSelectionModel().select(0);
                assertFalse(quitar.isDisabled());
                quitar.fire();
                assertTrue(tablaCarrito.getItems().isEmpty());
                assertTrue(((Button) otra.lookup("#vaciarBtn")).isDisabled());
                assertTrue(((Button) otra.lookup("#volverBtn")).isCancelButton());
                salida.complete(null);
            } catch (Throwable e) {
                salida.completeExceptionally(e);
            } finally {
                stage.close();
            }
        });
        try { salida.get(20,TimeUnit.SECONDS); }
        finally { Platform.exit(); }
    }

    private TextField text(Scene scene,String selector) { return (TextField)scene.lookup(selector); }
    private void fire(Scene scene,String selector) { ((Button)scene.lookup(selector)).fire(); }
}
