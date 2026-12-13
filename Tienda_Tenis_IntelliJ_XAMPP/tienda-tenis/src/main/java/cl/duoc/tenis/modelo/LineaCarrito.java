package cl.duoc.tenis.modelo;

import java.math.BigDecimal;

public record LineaCarrito(Tipo tipo, long id, String sku, String descripcion, int cantidad, BigDecimal unitario) {
    public enum Tipo { PRODUCTO, ARMADO }
    public BigDecimal subtotal() { return unitario.multiply(BigDecimal.valueOf(cantidad)); }
}
