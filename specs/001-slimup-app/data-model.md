# Data Model: 瘦了么减重追踪App

**Branch**: `001-slimup-app` | **Date**: 2026-01-14

## Entity Relationship Diagram

```
┌─────────────────┐       ┌─────────────────────┐       ┌────────────────┐
│      User       │──1:N──│    TrackingPlan     │──1:N──│    CheckIn     │
│                 │       │                     │       │                │
│  id (PK)        │       │  id (PK)            │       │  id (PK)       │
│  phone          │       │  user_id (FK)       │       │  plan_id (FK)  │
│  nickname       │       │  mode               │       │  user_id (FK)  │
│  avatar_url     │       │  start_date         │       │  photo_url     │
│  initial_weight │       │  end_date           │       │  check_date    │
│  current_weight │       │  start_weight       │       │  check_time    │
│  target_loss    │       │  target_weight      │       │  face_verified │
│  face_feature   │       │  status             │       │  face_score    │
│  reminder_time  │       │  reminder_time      │       │  note          │
│  created_at     │       │  created_at         │       │  created_at    │
│  updated_at     │       │  updated_at         │       └────────────────┘
└─────────────────┘       └─────────────────────┘
        │                         │
       1:N                       1:1
        │                         │
        ▼                         ▼
┌─────────────────┐       ┌─────────────────────┐
│     Reward      │       │      Deposit        │
│                 │       │                     │
│  id (PK)        │       │  id (PK)            │
│  user_id (FK)   │       │  user_id (FK)       │
│  pool_id (FK)   │       │  plan_id (FK)       │
│  amount         │       │  amount             │
│  reason         │       │  status             │
│  status         │       │  payment_channel    │
│  created_at     │       │  transaction_id     │
│  paid_at        │       │  refund_id          │
└─────────────────┘       │  created_at         │
        │                 │  settled_at         │
       N:1                └─────────────────────┘
        │
        ▼
┌─────────────────┐       ┌─────────────────────┐
│   RewardPool    │       │    ReminderLog      │
│                 │       │                     │
│  id (PK)        │       │  id (PK)            │
│  balance        │       │  user_id (FK)       │
│  total_in       │       │  plan_id (FK)       │
│  total_out      │       │  reminder_date      │
│  updated_at     │       │  call_time          │
└─────────────────┘       │  call_status        │
                          │  call_duration      │
                          │  attempt_count      │
                          │  created_at         │
                          └─────────────────────┘
```

---

## Entity Definitions

### 1. User (用户)

用户基本信息，包含认证和个人资料。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| phone | VARCHAR(11) | UNIQUE, NOT NULL | 手机号 |
| nickname | VARCHAR(20) | NOT NULL | 昵称，2-20字符 |
| avatar_url | VARCHAR(255) | NULL | 头像URL |
| initial_weight | DECIMAL(5,2) | NOT NULL | 初始体重(kg)，30-300 |
| current_weight | DECIMAL(5,2) | NOT NULL | 当前体重(kg) |
| target_loss | DECIMAL(4,2) | NOT NULL | 月度目标减重(kg)，1-30 |
| face_feature | TEXT | NULL | 人脸特征向量(加密Base64) |
| reminder_time | TIME | DEFAULT '21:00' | 默认提醒时间 |
| status | TINYINT | DEFAULT 1 | 状态：1=正常，0=禁用 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |

**Indexes**:
- `idx_user_phone` ON (phone) - 登录查询
- `idx_user_status` ON (status) - 状态筛选

**Validation Rules**:
- phone: 正则 `^1[3-9]\d{9}$`
- nickname: 长度2-20，允许中英文数字
- initial_weight/current_weight: 范围30.00-300.00
- target_loss: 范围1.00-30.00

---

### 2. TrackingPlan (追踪计划)

用户的减重追踪计划，每个用户同一时间只有一个活跃计划。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FK → User.id, NOT NULL | 用户ID |
| mode | VARCHAR(10) | NOT NULL | 模式：'free' / 'paid' |
| start_date | DATE | NOT NULL | 开始日期 |
| end_date | DATE | NOT NULL | 结束日期 |
| start_weight | DECIMAL(5,2) | NOT NULL | 计划开始体重 |
| target_weight | DECIMAL(5,2) | NOT NULL | 目标体重 |
| final_weight | DECIMAL(5,2) | NULL | 最终验证体重 |
| status | VARCHAR(20) | NOT NULL | 状态 |
| reminder_time | TIME | DEFAULT '21:00' | 提醒时间(付费模式) |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |

**Status Enum**:
- `active` - 进行中
- `pending_verify` - 待验证最终体重
- `completed_success` - 已完成-达标
- `completed_failed` - 已完成-未达标
- `cancelled` - 已取消

**Indexes**:
- `idx_plan_user` ON (user_id) - 用户计划查询
- `idx_plan_status` ON (status) - 状态筛选
- `idx_plan_end_date` ON (end_date) - 结算扫描

**Business Rules**:
- end_date = start_date + 30 days
- target_weight = start_weight - target_loss
- 同一用户只能有一个 `active` 状态的计划

---

### 3. CheckIn (打卡记录)

每日打卡记录。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| plan_id | BIGINT | FK → TrackingPlan.id, NOT NULL | 计划ID |
| user_id | BIGINT | FK → User.id, NOT NULL | 用户ID |
| photo_url | VARCHAR(255) | NOT NULL | 打卡照片URL |
| check_date | DATE | NOT NULL | 打卡日期 |
| check_time | TIMESTAMP | NOT NULL | 打卡时间 |
| face_verified | BOOLEAN | DEFAULT FALSE | 人脸验证结果 |
| face_score | DECIMAL(5,2) | NULL | 人脸相似度分数(0-100) |
| note | VARCHAR(200) | NULL | 打卡备注 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |

**Indexes**:
- `idx_checkin_plan_date` ON (plan_id, check_date) - 查询某天是否打卡
- `idx_checkin_user_date` ON (user_id, check_date) - 用户打卡记录
- `uk_checkin_plan_date` UNIQUE ON (plan_id, check_date) - 每天只能打卡一次

**Business Rules**:
- 每个plan_id + check_date组合唯一
- 免费模式：face_verified = false, face_score = null
- 付费模式：face_verified = (face_score >= 80)

---

### 4. Deposit (保证金)

保证金记录，与付费追踪计划1:1关联。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FK → User.id, NOT NULL | 用户ID |
| plan_id | BIGINT | FK → TrackingPlan.id, UNIQUE | 计划ID |
| amount | DECIMAL(10,2) | NOT NULL | 金额（固定100.00） |
| status | VARCHAR(20) | NOT NULL | 状态 |
| payment_channel | VARCHAR(20) | NOT NULL | 支付渠道：'alipay' |
| transaction_id | VARCHAR(64) | NOT NULL | 支付流水号 |
| refund_id | VARCHAR(64) | NULL | 退款流水号 |
| created_at | TIMESTAMP | NOT NULL | 缴纳时间 |
| settled_at | TIMESTAMP | NULL | 结算时间 |

**Status Enum**:
- `frozen` - 已冻结（支付成功）
- `refunding` - 退款中
- `refunded` - 已退还
- `forfeited` - 已没收（转入奖励池）

**Indexes**:
- `idx_deposit_user` ON (user_id)
- `idx_deposit_status` ON (status)
- `uk_deposit_plan` UNIQUE ON (plan_id)

---

### 5. RewardPool (奖励池)

全局奖励池，单条记录。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | 主键（固定为1） |
| balance | DECIMAL(12,2) | NOT NULL, DEFAULT 0 | 当前余额 |
| total_in | DECIMAL(12,2) | NOT NULL, DEFAULT 0 | 累计转入 |
| total_out | DECIMAL(12,2) | NOT NULL, DEFAULT 0 | 累计发放 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |

**Business Rules**:
- 全局唯一记录，id=1
- balance = total_in - total_out
- 每次资金变动需记录审计日志

---

### 6. Reward (奖励记录)

优秀用户奖励发放记录。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FK → User.id, NOT NULL | 用户ID |
| pool_id | BIGINT | FK → RewardPool.id | 奖励池ID |
| plan_id | BIGINT | FK → TrackingPlan.id | 关联计划 |
| amount | DECIMAL(10,2) | NOT NULL | 奖励金额 |
| reason | VARCHAR(100) | NOT NULL | 奖励原因 |
| status | VARCHAR(20) | NOT NULL | 状态 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| paid_at | TIMESTAMP | NULL | 发放时间 |

**Status Enum**:
- `pending` - 待发放
- `processing` - 发放中
- `paid` - 已发放
- `failed` - 发放失败

**Indexes**:
- `idx_reward_user` ON (user_id)
- `idx_reward_status` ON (status)

---

### 7. ReminderLog (提醒日志)

语音呼叫提醒记录。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FK → User.id, NOT NULL | 用户ID |
| plan_id | BIGINT | FK → TrackingPlan.id, NOT NULL | 计划ID |
| reminder_date | DATE | NOT NULL | 提醒日期 |
| call_time | TIMESTAMP | NOT NULL | 呼叫时间 |
| call_status | VARCHAR(20) | NOT NULL | 呼叫状态 |
| call_duration | INT | DEFAULT 0 | 通话时长(秒) |
| attempt_count | INT | NOT NULL | 当日第几次尝试 |
| call_id | VARCHAR(64) | NULL | 第三方呼叫ID |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |

**Call Status Enum**:
- `success` - 接通
- `no_answer` - 未接听
- `busy` - 占线
- `failed` - 呼叫失败
- `cancelled` - 已取消（用户已打卡）

**Indexes**:
- `idx_reminder_user_date` ON (user_id, reminder_date)
- `idx_reminder_plan_date` ON (plan_id, reminder_date)

---

## Database DDL

```sql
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
```

---

## State Transitions

### TrackingPlan Status

```
                    ┌──────────────────────┐
                    │       active         │
                    │    (进行中)           │
                    └──────────┬───────────┘
                               │
                    月度结束前3天触发
                               │
                               ▼
                    ┌──────────────────────┐
                    │   pending_verify     │
                    │  (待验证最终体重)      │
                    └──────────┬───────────┘
                               │
              ┌────────────────┴────────────────┐
              │                                 │
      实际减重>=目标80%                   实际减重<目标80%
              │                                 │
              ▼                                 ▼
┌──────────────────────┐          ┌──────────────────────┐
│  completed_success   │          │   completed_failed   │
│    (已完成-达标)       │          │   (已完成-未达标)      │
└──────────────────────┘          └──────────────────────┘
```

### Deposit Status

```
┌──────────┐    支付成功    ┌──────────┐
│ (创建)    │─────────────▶│  frozen  │
└──────────┘               └────┬─────┘
                                │
                  ┌─────────────┴─────────────┐
                  │                           │
               达标结算                     未达标结算
                  │                           │
                  ▼                           ▼
           ┌──────────┐               ┌───────────┐
           │refunding │               │ forfeited │
           │ (退款中)  │               │  (已没收)  │
           └────┬─────┘               └───────────┘
                │
            退款成功
                │
                ▼
           ┌──────────┐
           │ refunded │
           │ (已退还)  │
           └──────────┘
```
