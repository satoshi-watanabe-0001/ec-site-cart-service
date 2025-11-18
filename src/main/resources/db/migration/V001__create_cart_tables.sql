CREATE TABLE IF NOT EXISTS carts (
    cart_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID,
    session_id VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT chk_user_or_session CHECK (
        (user_id IS NOT NULL AND session_id IS NULL) OR
        (user_id IS NULL AND session_id IS NOT NULL)
    ),
    
    CONSTRAINT chk_status CHECK (status IN ('active', 'abandoned', 'converted'))
);

CREATE TABLE IF NOT EXISTS cart_items (
    cart_item_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cart_id UUID NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_cart FOREIGN KEY (cart_id) REFERENCES carts(cart_id) ON DELETE CASCADE,
    
    CONSTRAINT chk_quantity CHECK (quantity > 0 AND quantity <= 99),
    
    CONSTRAINT chk_unit_price CHECK (unit_price >= 0),
    
    CONSTRAINT uk_cart_product UNIQUE (cart_id, product_id)
);

CREATE INDEX idx_carts_user_id ON carts(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX idx_carts_session_id ON carts(session_id) WHERE session_id IS NOT NULL;
CREATE INDEX idx_carts_status ON carts(status);
CREATE INDEX idx_carts_expires_at ON carts(expires_at) WHERE expires_at IS NOT NULL;
CREATE INDEX idx_cart_items_cart_id ON cart_items(cart_id);
CREATE INDEX idx_cart_items_product_id ON cart_items(product_id);

COMMENT ON TABLE carts IS 'ショッピングカート情報を管理するテーブル';
COMMENT ON COLUMN carts.cart_id IS 'カートID（主キー）';
COMMENT ON COLUMN carts.user_id IS 'ユーザーID（認証済みユーザーの場合）';
COMMENT ON COLUMN carts.session_id IS 'セッションID（ゲストユーザーの場合）';
COMMENT ON COLUMN carts.status IS 'カートステータス（active: 有効, abandoned: 放棄, converted: 注文済み）';
COMMENT ON COLUMN carts.expires_at IS 'カート有効期限（ゲストカートの場合）';

COMMENT ON TABLE cart_items IS 'カート内の商品情報を管理するテーブル';
COMMENT ON COLUMN cart_items.cart_item_id IS 'カート商品ID（主キー）';
COMMENT ON COLUMN cart_items.cart_id IS 'カートID（外部キー）';
COMMENT ON COLUMN cart_items.product_id IS '商品ID';
COMMENT ON COLUMN cart_items.quantity IS '数量（1-99）';
COMMENT ON COLUMN cart_items.unit_price IS '単価';
