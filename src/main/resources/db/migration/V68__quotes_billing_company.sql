-- V68: Empresa que factura la cotización (RDM_MEDICAL o DISPOCOL).
-- Se permite NULL: las cotizaciones existentes se tratan como DISPOCOL.
ALTER TABLE quotes
    ADD COLUMN IF NOT EXISTS billing_company VARCHAR(30);
