package cl.duoc.digitalfix.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Un repuesto y la cantidad que se desconto para una orden (ORDER_STOCK_USAGE_LINE). */
@Embeddable
public class LineaDeConsumo {

    @Column(name = "PART_ID", nullable = false)
    private Long repuestoId;

    @Column(name = "CANTIDAD", nullable = false)
    private int cantidad;

    protected LineaDeConsumo() { }

    public LineaDeConsumo(Long repuestoId, int cantidad) {
        this.repuestoId = repuestoId;
        this.cantidad = cantidad;
    }

    public Long getRepuestoId() { return repuestoId; }
    public int getCantidad() { return cantidad; }
}
