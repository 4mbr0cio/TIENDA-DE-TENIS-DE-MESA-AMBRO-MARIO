package cl.duoc.tenis.modelo;

import java.math.BigDecimal;

public final class Madero extends Producto implements ComponenteArmable {
    public Madero(Long id, String sku, Marca marca, String nombre, String color, BigDecimal precio, int stock) {
        super(id, sku, marca, nombre, color, precio, stock);
    }
    @Override public TipoProducto getTipo() { return TipoProducto.MADERO; }
    @Override public String getDescripcion() { return "Madero: " + nombreCompleto(); }
    @Override public String posicionArmado() { return "Base"; }
}
