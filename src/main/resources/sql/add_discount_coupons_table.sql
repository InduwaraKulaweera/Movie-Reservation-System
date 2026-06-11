-- Create discount_coupons table
CREATE TABLE IF NOT EXISTS discount_coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coupon_code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(500),
    discount_type ENUM('PERCENTAGE', 'FIXED_AMOUNT') NOT NULL,
    discount_value DECIMAL(10, 2) NOT NULL,
    minimum_amount DECIMAL(10, 2),
    maximum_discount DECIMAL(10, 2),
    usage_limit INT,
    times_used INT NOT NULL DEFAULT 0,
    valid_from DATE NOT NULL,
    valid_until DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_coupon_code (coupon_code),
    INDEX idx_valid_dates (valid_from, valid_until),
    INDEX idx_is_active (is_active)
);

-- Add columns to payments table for coupon tracking
ALTER TABLE payments ADD COLUMN IF NOT EXISTS coupon_code VARCHAR(20);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS discount_coupon_id BIGINT;

-- Add foreign key constraint if not exists
ALTER TABLE payments ADD CONSTRAINT IF NOT EXISTS fk_payment_coupon 
    FOREIGN KEY (discount_coupon_id) 
    REFERENCES discount_coupons(id) 
    ON DELETE SET NULL;

-- Create index on payments for coupon_code
CREATE INDEX IF NOT EXISTS idx_payment_coupon_code ON payments(coupon_code);
CREATE INDEX IF NOT EXISTS idx_payment_discount_coupon ON payments(discount_coupon_id);
