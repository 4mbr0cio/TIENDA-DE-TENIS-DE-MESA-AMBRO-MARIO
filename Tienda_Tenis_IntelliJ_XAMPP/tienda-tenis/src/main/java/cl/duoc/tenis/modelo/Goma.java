package cl.duoc.tenis.modelo;

import java.math.BigDecimal;

public final class Goma extends Producto implements ComponenteArmable {
    public Goma(Long id, String sku, Marca marca, String nombre, String color, BigDecimal precio, int stock) {
        super(id, sku, marca, nombre, texto(color, "Color de la goma", 32), precio, stock);
    }
    @Override public TipoProducto getTipo() { return TipoProducto.GOMA; }
    @Override public String getDescripcion() { return nombreCompleto() + " (" + getColor() + ")"; }
    @Override public String posicionArmado() { return "Derecha o revés"; }
}
