-- Devolucion de stock al cancelar una orden que ya lo tenia descontado.
--
-- Se guarda que repuestos y cuantos se descontaron en cada orden: al cancelar
-- se devuelve exactamente eso, aunque la receta del servicio haya cambiado
-- entretanto. DEVUELTO_EN hace idempotente la devolucion: si el evento
-- CANCELADA llega dos veces, el stock se devuelve una sola.

CREATE TABLE ORDER_STOCK_USAGE_LINE (
    USAGE_ID  NUMBER     NOT NULL,
    PART_ID   NUMBER     NOT NULL,
    CANTIDAD  NUMBER(10) NOT NULL,
    CONSTRAINT FK_OSUL_USAGE FOREIGN KEY (USAGE_ID) REFERENCES ORDER_STOCK_USAGE (ID),
    CONSTRAINT CK_OSUL_CANTIDAD CHECK (CANTIDAD > 0)
);

CREATE INDEX IX_OSUL_USAGE ON ORDER_STOCK_USAGE_LINE (USAGE_ID);

ALTER TABLE ORDER_STOCK_USAGE ADD (
    DEVUELTO_EN           TIMESTAMP,
    DEVOLUCION_EVENT_KEY  VARCHAR2(64)
);

COMMENT ON TABLE ORDER_STOCK_USAGE_LINE IS 'Repuestos y cantidades descontados por cada orden';
COMMENT ON COLUMN ORDER_STOCK_USAGE.DEVUELTO_EN IS 'Cuando se devolvio el stock al cancelarse la orden';
