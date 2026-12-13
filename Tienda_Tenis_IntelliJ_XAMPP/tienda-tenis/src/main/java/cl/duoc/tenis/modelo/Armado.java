package cl.duoc.tenis.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class Armado {
    private final Goma derecha;
    private final Goma reves;
    private final Madero madero;
    private final BigDecimal costoServicio;
    private final BigDecimal descuento;

    public Armado(Goma derecha, Goma reves, Madero madero, BigDecimal costoServicio, BigDecimal descuento) {
        if (derecha == null || reves == null || madero == null)
            throw new IllegalArgumentException("Selecciona las dos gomas y el madero.");
        this.derecha = derecha;
        this.reves = reves;
        this.madero = madero;
        this.costoServicio = Producto.monto(costoServicio, true);
        this.descuento = validarDescuento(descuento);
    }

    public static BigDecimal validarDescuento(BigDecimal pct) {
        if (pct == null || pct.signum() < 0 || pct.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100 %.");
        try { return pct.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException e) { throw new IllegalArgumentException("El descuento admite hasta dos decimales.", e); }
    }

    public BigDecimal total() {
        BigDecimal base = getCostoServicio();
        for (Producto componente : componentes()) base = base.add(componente.subtotal());
        return base.multiply(BigDecimal.ONE.subtract(descuento.movePointLeft(2)))
                .setScale(0, RoundingMode.HALF_UP);
    }

    public List<Producto> componentes() { return List.of(derecha, reves, madero); }
    public Goma getDerecha() { return derecha; }
    public Goma getReves() { return reves; }
    public Madero getMadero() { return madero; }
    public BigDecimal getCostoServicio() { return costoServicio; }
    public BigDecimal getDescuento() { return descuento; }
    public String descripcion() { return "Armado: " + derecha.getNombre() + " + " + reves.getNombre() + " + " + madero.getNombre(); }
}
