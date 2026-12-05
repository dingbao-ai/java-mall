-- =====================================================================
-- V4: Database-level security & anti-race-condition constraints
-- =====================================================================

-- Deduplicate any prior race-claimed user coupons safely (keep earliest id)
DELETE FROM mkt_user_coupon a
USING mkt_user_coupon b
WHERE a.id > b.id
  AND a.member_id = b.member_id
  AND a.template_id = b.template_id;

-- Enforce at most one claimed voucher per template per member at DB layer
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_mkt_uc_member_template'
    ) THEN
        ALTER TABLE mkt_user_coupon
            ADD CONSTRAINT uk_mkt_uc_member_template UNIQUE (member_id, template_id);
    END IF;
END $$;
