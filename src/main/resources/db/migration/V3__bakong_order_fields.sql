-- Bakong KHQR fields (optional for CASH orders)
ALTER TABLE orders ADD COLUMN IF NOT EXISTS bill_number VARCHAR(50);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS currency VARCHAR(3) NOT NULL DEFAULT 'USD';
ALTER TABLE orders ADD COLUMN IF NOT EXISTS qr_string TEXT;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS md5_hash VARCHAR(32);

CREATE UNIQUE INDEX IF NOT EXISTS uq_orders_bill_number ON orders (bill_number) WHERE bill_number IS NOT NULL;
