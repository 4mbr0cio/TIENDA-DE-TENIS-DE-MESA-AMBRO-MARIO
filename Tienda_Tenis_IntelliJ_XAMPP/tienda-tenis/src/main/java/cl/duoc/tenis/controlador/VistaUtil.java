package cl.duoc.tenis.controlador;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.*;

final class VistaUtil {
    private VistaUtil() {}

    static BigDecimal decimal(String entrada, String campo, boolean opcional) {
        String s = entrada == null ? "" : entrada.strip();
        if (s.isEmpty() && opcional) return BigDecimal.ZERO;
        if (!s.matches("[0-9]+([.,][0-9]+)?")) throw new IllegalArgumentException(campo + ": ingresa un número sin separador de miles.");
        return new BigDecimal(s.replace(',', '.'));
    }

    static int entero(String entrada, String campo, int minimo) {
        try {
            int n = decimal(entrada, campo, false).intValueExact();
            if (n < minimo) throw new ArithmeticException();
            return n;
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(campo + ": ingresa un entero de " + minimo + " o más.");
        }
    }

    static String pesos(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor);
    }

    static <S,T> void columna(TableColumn<S,T> c, Function<S,T> valor) {
        c.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(valor.apply(d.getValue())));
    }

    static String mensajeSql(SQLException e) {
        if (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState())) return "Ya existe un producto con ese SKU.";
        String s = e.getSQLState() == null ? "" : e.getSQLState();
        if (s.startsWith("08") || s.startsWith("28") || e.getErrorCode() == 1045)
            return "No se pudo conectar. Inicia MySQL y revisa el puerto, usuario y contraseña.";
        if (e.getErrorCode() == 1049 || e.getErrorCode() == 1146 || s.equals("42S02"))
            return "Falta crear el esquema. Ejecuta 01_crear_base.sql y 02_esquema.sql.";
        if (s.startsWith("23")) return "La base rechazó el cambio por una restricción de datos.";
        return "La base de datos no pudo completar la operación. Código " + e.getErrorCode() + ".";
    }

    static boolean confirmar(Control origen, String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText(null);
        alerta.initOwner(origen.getScene().getWindow());
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
