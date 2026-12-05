-- =====================================================================
-- V1: Java Mall Core E-Commerce Schema (PostgreSQL 16)
-- All monetary amounts stored in integer RMB cents (BIGINT)
-- =====================================================================

CREATE TABLE IF NOT EXISTS pms_category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(64) NOT NULL,
    slug        VARCHAR(64) NOT NULL UNIQUE,
    icon        VARCHAR(64),
    sort_order  INT NOT NULL DEFAULT 0,
    status      VARCHAR(16) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS pms_spu (
    id                  BIGSERIAL PRIMARY KEY,
    shop_id             BIGINT NOT NULL DEFAULT 1,
    category_id         BIGINT NOT NULL REFERENCES pms_category(id),
    brand_id            BIGINT NOT NULL DEFAULT 1,
    title               VARCHAR(160) NOT NULL,
    sub_title           VARCHAR(255) NOT NULL DEFAULT '',
    badge               VARCHAR(32) NOT NULL DEFAULT '',
    cover_image         VARCHAR(255) NOT NULL,
    description         TEXT NOT NULL DEFAULT '',
    highlights          TEXT NOT NULL DEFAULT '',
    official_min_price  BIGINT NOT NULL DEFAULT 0,
    min_price           BIGINT NOT NULL DEFAULT 0,
    sales_count         INT NOT NULL DEFAULT 0,
    sort_order          INT NOT NULL DEFAULT 0,
    status              VARCHAR(16) NOT NULL DEFAULT 'ON_SALE',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_pms_spu_cat_status ON pms_spu(category_id, status);

CREATE TABLE IF NOT EXISTS pms_sku (
    id              BIGSERIAL PRIMARY KEY,
    spu_id          BIGINT NOT NULL REFERENCES pms_spu(id),
    sku_code        VARCHAR(64) NOT NULL UNIQUE,
    spec_label      VARCHAR(160) NOT NULL,
    spec_json       TEXT NOT NULL DEFAULT '{}',
    official_price  BIGINT NOT NULL,
    price           BIGINT NOT NULL,
    image_url       VARCHAR(255),
    status          VARCHAR(16) NOT NULL DEFAULT 'ON_SALE'
);
CREATE INDEX IF NOT EXISTS idx_pms_sku_spu ON pms_sku(spu_id);

CREATE TABLE IF NOT EXISTS inv_sku_stock (
    id              BIGSERIAL PRIMARY KEY,
    sku_id          BIGINT NOT NULL REFERENCES pms_sku(id),
    warehouse_id    BIGINT NOT NULL DEFAULT 1,
    total_stock     INT NOT NULL DEFAULT 0,
    locked_stock    INT NOT NULL DEFAULT 0,
    version         INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_inv_sku_warehouse UNIQUE (sku_id, warehouse_id)
);

CREATE TABLE IF NOT EXISTS inv_stock_lock_log (
    id          BIGSERIAL PRIMARY KEY,
    order_no    VARCHAR(64) NOT NULL,
    sku_id      BIGINT NOT NULL REFERENCES pms_sku(id),
    qty         INT NOT NULL,
    status      VARCHAR(16) NOT NULL DEFAULT 'LOCKED',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_inv_lock_order_sku UNIQUE (order_no, sku_id)
);

CREATE TABLE IF NOT EXISTS ums_member (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64) NOT NULL UNIQUE,
    password_hash   VARCHAR(128) NOT NULL,
    nickname        VARCHAR(64) NOT NULL,
    phone           VARCHAR(32) NOT NULL DEFAULT '',
    role            VARCHAR(16) NOT NULL DEFAULT 'MEMBER',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ums_member_address (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES ums_member(id),
    receiver_name   VARCHAR(64) NOT NULL,
    receiver_phone  VARCHAR(32) NOT NULL,
    province        VARCHAR(32) NOT NULL DEFAULT '',
    city            VARCHAR(32) NOT NULL DEFAULT '',
    district        VARCHAR(32) NOT NULL DEFAULT '',
    detail_address  VARCHAR(255) NOT NULL,
    is_default      BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX IF NOT EXISTS idx_ums_addr_member ON ums_member_address(member_id);

CREATE TABLE IF NOT EXISTS mkt_coupon_template (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(128) NOT NULL,
    description     VARCHAR(255) NOT NULL DEFAULT '',
    min_threshold   BIGINT NOT NULL,
    discount_amount BIGINT NOT NULL,
    total_count     INT NOT NULL DEFAULT 1000,
    claimed_count   INT NOT NULL DEFAULT 0,
    valid_until     TIMESTAMPTZ NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS mkt_user_coupon (
    id          BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES mkt_coupon_template(id),
    member_id   BIGINT NOT NULL REFERENCES ums_member(id),
    status      VARCHAR(16) NOT NULL DEFAULT 'UNUSED',
    order_no    VARCHAR(64),
    claimed_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_mkt_uc_member_status ON mkt_user_coupon(member_id, status);

CREATE TABLE IF NOT EXISTS oms_cart_item (
    id          BIGSERIAL PRIMARY KEY,
    member_id   BIGINT NOT NULL REFERENCES ums_member(id),
    sku_id      BIGINT NOT NULL REFERENCES pms_sku(id),
    qty         INT NOT NULL DEFAULT 1,
    checked     BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_cart_member_sku UNIQUE (member_id, sku_id)
);

CREATE TABLE IF NOT EXISTS oms_order (
    id                  BIGSERIAL PRIMARY KEY,
    order_no            VARCHAR(64) NOT NULL UNIQUE,
    shop_id             BIGINT NOT NULL DEFAULT 1,
    member_id           BIGINT NOT NULL REFERENCES ums_member(id),
    order_status        VARCHAR(24) NOT NULL DEFAULT 'PENDING_PAY',
    total_amount        BIGINT NOT NULL,
    discount_amount     BIGINT NOT NULL DEFAULT 0,
    freight_amount      BIGINT NOT NULL DEFAULT 0,
    pay_amount          BIGINT NOT NULL,
    user_coupon_id      BIGINT,
    receiver_snapshot   TEXT NOT NULL,
    express_company     VARCHAR(64),
    express_no          VARCHAR(64),
    remark              VARCHAR(255) NOT NULL DEFAULT '',
    expire_time         TIMESTAMPTZ NOT NULL,
    pay_time            TIMESTAMPTZ,
    ship_time           TIMESTAMPTZ,
    receive_time        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_oms_order_member_status ON oms_order(member_id, order_status);
CREATE INDEX IF NOT EXISTS idx_oms_order_expire ON oms_order(order_status, expire_time);

CREATE TABLE IF NOT EXISTS oms_order_item (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT NOT NULL REFERENCES oms_order(id),
    order_no            VARCHAR(64) NOT NULL,
    spu_id              BIGINT NOT NULL,
    sku_id              BIGINT NOT NULL,
    spu_title           VARCHAR(160) NOT NULL,
    spec_label          VARCHAR(160) NOT NULL,
    sku_code            VARCHAR(64) NOT NULL,
    image_url           VARCHAR(255) NOT NULL,
    official_price      BIGINT NOT NULL,
    unit_price          BIGINT NOT NULL,
    qty                 INT NOT NULL,
    total_amount        BIGINT NOT NULL,
    discount_amount     BIGINT NOT NULL DEFAULT 0,
    pay_amount          BIGINT NOT NULL,
    refunded_amount     BIGINT NOT NULL DEFAULT 0,
    after_sale_status   VARCHAR(16) NOT NULL DEFAULT 'NONE'
);
CREATE INDEX IF NOT EXISTS idx_oms_item_order ON oms_order_item(order_id);

CREATE TABLE IF NOT EXISTS pay_record (
    id          BIGSERIAL PRIMARY KEY,
    pay_no      VARCHAR(64) NOT NULL UNIQUE,
    order_no    VARCHAR(64) NOT NULL,
    channel     VARCHAR(32) NOT NULL,
    amount      BIGINT NOT NULL,
    status      VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
    paid_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_pay_order ON pay_record(order_no);

CREATE TABLE IF NOT EXISTS oms_after_sale (
    id              BIGSERIAL PRIMARY KEY,
    after_sale_no   VARCHAR(64) NOT NULL UNIQUE,
    order_id        BIGINT NOT NULL REFERENCES oms_order(id),
    order_no        VARCHAR(64) NOT NULL,
    order_item_id   BIGINT NOT NULL REFERENCES oms_order_item(id),
    member_id       BIGINT NOT NULL REFERENCES ums_member(id),
    type            VARCHAR(24) NOT NULL DEFAULT 'REFUND_ONLY',
    apply_amount    BIGINT NOT NULL,
    reason          VARCHAR(255) NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    handled_at      TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS idx_as_order_item ON oms_after_sale(order_item_id);
