package cl.duoc.digitalfix.catalog.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro de que la orden ya paso por el descuento de stock, y con que
 * resultado. Tabla ORDER_STOCK_USAGE, una fila por orden.
 */
@Entity
@Table(name = "ORDER_STOCK_USAGE",
       uniqueConstraints = @UniqueConstraint(name = "UK_OSU_ORDEN",
                                             columnNames = {"COMPANY_ID", "ORDER_ID"}))
public class ConsumoDeOrden {

    public enum Resultado { DESCONTADO, STOCK_INSUFICIENTE, SIN_REPUESTOS, SERVICIO_NO_ENCONTRADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "COMPANY_ID", nullable = false)
    private Long companyId;

    @Column(name = "ORDER_ID", nullable = false)
    private Long ordenId;

    @Column(name = "SERVICE_ID")
    private Long servicioId;

    @Column(name = "EVENT_KEY", nullable = false, length = 64)
    private String eventKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "RESULTADO", nullable = false, length = 30)
    private Resultado resultado;

    @Column(name = "DETALLE", length = 500)
    private String detalle;

    @Column(name = "CREADO_EN", nullable = false)
    private Instant creadoEn;

    /** Lo que se desconto, para devolverlo tal cual si la orden se cancela. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ORDER_STOCK_USAGE_LINE", joinColumns = @JoinColumn(name = "USAGE_ID"))
    private List<LineaDeConsumo> lineas = new ArrayList<>();

    @Column(name = "DEVUELTO_EN")
    private Instant devueltoEn;

    @Column(name = "DEVOLUCION_EVENT_KEY", length = 64)
    private String devolucionEventKey;

    protected ConsumoDeOrden() { }

    public ConsumoDeOrden(Long companyId, Long ordenId, Long servicioId, String eventKey,
                          Resultado resultado, String detalle) {
        this.companyId = companyId;
        this.ordenId = ordenId;
        this.servicioId = servicioId;
        this.eventKey = eventKey;
        this.resultado = resultado;
        this.detalle = detalle == null || detalle.length() <= 500 ? detalle : detalle.substring(0, 500);
    }

    @PrePersist
    void alCrear() { this.creadoEn = Instant.now(); }

    public void agregarLinea(Long repuestoId, int cantidad) {
        lineas.add(new LineaDeConsumo(repuestoId, cantidad));
    }

    /** Hubo descuento y todavia no se devolvio. */
    public boolean tieneStockPorDevolver() {
        return resultado == Resultado.DESCONTADO && devueltoEn == null;
    }

    public void marcarDevuelto(String eventKey, String detalleDevolucion) {
        this.devueltoEn = Instant.now();
        this.devolucionEventKey = eventKey == null || eventKey.length() <= 64 ? eventKey : eventKey.substring(0, 64);
        String nuevo = (detalle == null ? "" : detalle + " | ") + "devuelto: " + detalleDevolucion;
        this.detalle = nuevo.length() <= 500 ? nuevo : nuevo.substring(0, 500);
    }

    public Long getId() { return id; }
    public Long getCompanyId() { return companyId; }
    public Long getOrdenId() { return ordenId; }
    public Long getServicioId() { return servicioId; }
    public String getEventKey() { return eventKey; }
    public Resultado getResultado() { return resultado; }
    public String getDetalle() { return detalle; }
    public Instant getCreadoEn() { return creadoEn; }
    public List<LineaDeConsumo> getLineas() { return List.copyOf(lineas); }
    public Instant getDevueltoEn() { return devueltoEn; }
    public String getDevolucionEventKey() { return devolucionEventKey; }
}
