package cl.duoc.tenis.modelo;

import java.math.BigDecimal;

public final class Accesorio extends Producto {
    public Accesorio(Long id, String sku, Marca marca, String nombre, String color, BigDecimal precio, int stock) {
        super(id, sku, marca, nombre, color, precio, stock);
    }
    @Override public TipoProducto getTipo() { return TipoProducto.ACCESORIO; }
    @Override public String getDescripcion() { return "Accesorio: " + nombreCompleto(); }
}
