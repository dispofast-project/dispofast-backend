-- ============================================================
-- V66: IAM – Seed permissions for the "Compras" (purchases) module
-- ------------------------------------------------------------
-- V63 (purchases_base) introduced the purchase_orders /
-- purchase_order_items tables and PurchaseOrderController /
-- PurchaseOrderItemController were wired to require the
-- PURCHASES_VIEW / PURCHASES_CREATE / PURCHASES_EDIT authorities
-- (see @PreAuthorize on those controllers), and the frontend's
-- "Compras" sidebar item / routes require PURCHASES_VIEW as well.
--
-- However those permission rows were never inserted into the
-- `permissions` catalog (V14 only seeded PURCHASE_ORDERS_* for the
-- unrelated "Despachos" / shipping module), so no role — including
-- ADMIN — ever held PURCHASES_VIEW. That is what produced the
-- "Acceso denegado" (403) even for admin users and the missing
-- "Compras" entry in the sidebar (it's hidden client-side when the
-- authority is absent).
-- ============================================================

-- 1. Seed the missing permissions
--    (PURCHASES_DELETE included for naming-convention consistency
--    with every other module, even though no DELETE endpoint
--    exists yet.)
-- ------------------------------------------------------------
INSERT INTO permissions (name) VALUES
    ('PURCHASES_VIEW'),
    ('PURCHASES_CREATE'),
    ('PURCHASES_EDIT'),
    ('PURCHASES_DELETE')
ON CONFLICT (name) DO NOTHING;

-- 2. ADMIN: acceso total (misma regla que V14 §2 — todos los
--    permisos, incluidos los que se agreguen a futuro).
-- ------------------------------------------------------------
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM   roles r
CROSS  JOIN permissions p
WHERE  r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
