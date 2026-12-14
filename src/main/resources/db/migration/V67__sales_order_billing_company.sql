-- V67: Empresa que factura la orden de venta (RDM_MEDICAL o DISPOCOL).
-- Se permite NULL para no afectar las órdenes existentes ni las creadas desde cotización.
ALTER TABLE sales_order
    ADD COLUMN IF NOT EXISTS billing_company VARCHAR(30);
