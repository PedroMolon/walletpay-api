CREATE TABLE tb_transactions (
    id UUID PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    amount NUMERIC(10, 2) NOT NULL,
    source_wallet_id UUID,
    target_wallet_id UUID,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_source_wallet_id FOREIGN KEY (source_wallet_id) REFERENCES tb_wallets(id) ON DELETE RESTRICT,
    CONSTRAINT fk_target_wallet_id FOREIGN KEY (target_wallet_id) REFERENCES tb_wallets(id) ON DELETE RESTRICT,
    CONSTRAINT chk_transactions_amount_positive CHECK ( amount > 0 ),
    CONSTRAINT chk_transactions_different_wallets CHECK ( source_wallet_id IS DISTINCT FROM target_wallet_id)
);

CREATE INDEX idx_transactions_source_wallet_created ON tb_transactions (source_wallet_id, created_at DESC);
CREATE INDEX idx_transactions_target_wallet_created ON tb_transactions (target_wallet_id, created_at DESC);