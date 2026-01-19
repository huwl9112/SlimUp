-- SlimUp Database Schema
-- Version: V1
-- Description: Initial schema creation

-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    phone VARCHAR(11) NOT NULL UNIQUE,
    nickname VARCHAR(20) NOT NULL,
    avatar_url VARCHAR(255),
    initial_weight DECIMAL(5,2) NOT NULL,
    current_weight DECIMAL(5,2) NOT NULL,
    target_loss DECIMAL(4,2) NOT NULL,
    face_feature TEXT,
    reminder_time TIME DEFAULT '21:00',
    status SMALLINT DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_phone ON users(phone);
CREATE INDEX idx_user_status ON users(status);

-- 追踪计划表
CREATE TABLE tracking_plans (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    mode VARCHAR(10) NOT NULL CHECK (mode IN ('free', 'paid')),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    start_weight DECIMAL(5,2) NOT NULL,
    target_weight DECIMAL(5,2) NOT NULL,
    final_weight DECIMAL(5,2),
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    reminder_time TIME DEFAULT '21:00',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_plan_user ON tracking_plans(user_id);
CREATE INDEX idx_plan_status ON tracking_plans(status);
CREATE INDEX idx_plan_end_date ON tracking_plans(end_date);

-- 打卡记录表
CREATE TABLE check_ins (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES tracking_plans(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    photo_url VARCHAR(255) NOT NULL,
    check_date DATE NOT NULL,
    check_time TIMESTAMP NOT NULL,
    face_verified BOOLEAN DEFAULT FALSE,
    face_score DECIMAL(5,2),
    note VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(plan_id, check_date)
);

CREATE INDEX idx_checkin_plan_date ON check_ins(plan_id, check_date);
CREATE INDEX idx_checkin_user_date ON check_ins(user_id, check_date);

-- 保证金表
CREATE TABLE deposits (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    plan_id BIGINT UNIQUE REFERENCES tracking_plans(id),
    amount DECIMAL(10,2) NOT NULL DEFAULT 100.00,
    status VARCHAR(20) NOT NULL DEFAULT 'frozen',
    payment_channel VARCHAR(20) NOT NULL DEFAULT 'alipay',
    transaction_id VARCHAR(64) NOT NULL,
    refund_id VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    settled_at TIMESTAMP
);

CREATE INDEX idx_deposit_user ON deposits(user_id);
CREATE INDEX idx_deposit_status ON deposits(status);

-- 奖励池表
CREATE TABLE reward_pool (
    id BIGINT PRIMARY KEY DEFAULT 1,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_in DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_out DECIMAL(12,2) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 初始化奖励池
INSERT INTO reward_pool (id, balance, total_in, total_out) VALUES (1, 0, 0, 0);

-- 奖励记录表
CREATE TABLE rewards (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    pool_id BIGINT REFERENCES reward_pool(id),
    plan_id BIGINT REFERENCES tracking_plans(id),
    amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP
);

CREATE INDEX idx_reward_user ON rewards(user_id);
CREATE INDEX idx_reward_status ON rewards(status);

-- 提醒日志表
CREATE TABLE reminder_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    plan_id BIGINT NOT NULL REFERENCES tracking_plans(id),
    reminder_date DATE NOT NULL,
    call_time TIMESTAMP NOT NULL,
    call_status VARCHAR(20) NOT NULL,
    call_duration INT DEFAULT 0,
    attempt_count INT NOT NULL,
    call_id VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reminder_user_date ON reminder_logs(user_id, reminder_date);
CREATE INDEX idx_reminder_plan_date ON reminder_logs(plan_id, reminder_date);
