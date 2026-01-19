# Technical Research: 瘦了么减重追踪App

**Branch**: `001-slimup-app` | **Date**: 2026-01-14

## 1. 短信验证码服务

### Decision: 阿里云SMS

**Rationale**:
- 国内覆盖率高，到达率稳定
- 签名和模板审核流程规范
- 有成熟Java SDK (aliyun-java-sdk-core)
- 支持发送记录查询和统计

**Alternatives Considered**:
| 方案 | 优点 | 缺点 | 拒绝原因 |
|------|------|------|----------|
| 腾讯云SMS | 价格略低 | SDK体验一般 | 综合体验不如阿里云 |
| 网易云信 | 功能丰富 | 价格较高 | 初期无需复杂功能 |

**Integration Notes**:
```java
// 依赖
<dependency>
    <groupId>com.aliyun</groupId>
    <artifactId>aliyun-java-sdk-core</artifactId>
    <version>4.6.3</version>
</dependency>
<dependency>
    <groupId>com.aliyun</groupId>
    <artifactId>aliyun-java-sdk-dysmsapi</artifactId>
    <version>2.2.1</version>
</dependency>
```

---

## 2. 对象存储服务

### Decision: 阿里云OSS

**Rationale**:
- 与阿里云其他服务统一管理
- 支持图片处理（缩略图、水印）
- CDN加速
- STS临时授权上传

**Configuration**:
- Bucket: `slimup-images`
- 目录结构:
  - `avatars/` - 用户头像
  - `checkins/{user_id}/{date}/` - 打卡照片
  - `weights/` - 体重验证照片

**Upload Strategy**:
- 移动端使用STS Token直传OSS
- 后端生成临时凭证，有效期15分钟
- 上传后回调通知后端

---

## 3. 人脸识别服务

### Decision: 阿里云视觉智能开放平台

**Rationale**:
- 人脸检测+人脸比对API
- 识别准确率高（>99%）
- 支持活体检测（防照片攻击）
- 按调用量计费，初期成本可控

**API Usage**:
1. **人脸注册** - `CompareFace`: 首次上传照片时提取特征
2. **人脸比对** - `CompareFace`: 打卡时比对相似度
3. **阈值设置**: 相似度 > 80% 视为通过

**Alternatives Considered**:
| 方案 | 优点 | 缺点 | 拒绝原因 |
|------|------|------|----------|
| 百度AI | 文档详细 | 接口略复杂 | 保持阿里云统一性 |
| 腾讯云AI | 准确率高 | 价格略高 | 成本考虑 |
| 本地模型(ML Kit) | 无网络延迟 | 准确率较低 | 无法满足>95%准确率要求 |

**Flutter端预处理**:
- 使用 `camera` 插件拍照
- 使用 `google_ml_kit` 做本地人脸检测（确保有人脸）
- 仅当检测到人脸后才上传服务端验证

---

## 4. 支付服务

### Decision: 支付宝开放平台

**Rationale**:
- 国内主流支付方式
- App支付+退款API完善
- 资金账户管理透明

**Integration Flow**:
```
1. 用户发起支付 → 后端创建订单 → 返回支付参数
2. App调用支付宝SDK → 用户完成支付
3. 支付宝异步通知 → 后端验签 → 更新订单状态
4. 退款时 → 后端调用退款API → 原路退回
```

**Key APIs**:
- `alipay.trade.app.pay` - App支付
- `alipay.trade.refund` - 退款
- `alipay.trade.query` - 订单查询

**Security**:
- RSA2签名验证
- 异步通知验签
- 订单幂等性（防重复支付）

---

## 5. 语音呼叫服务

### Decision: 阿里云语音服务

**Rationale**:
- 支持语音通知（TTS合成）
- 支持呼叫状态回调
- 可查询通话记录

**Call Flow**:
```
1. 定时任务检测未打卡用户
2. 生成呼叫任务 → 调用SingleCallByTts
3. 播放语音："您好，您今天还未打卡，请尽快完成减重打卡"
4. 回调接收呼叫结果 → 记录到ReminderLog
5. 若未接通/挂断 → 30分钟后重试（最多3次）
```

**Time Restriction**:
- 仅在8:00-22:00发起呼叫
- 22:00后触发的提醒推迟到次日8:00

**Configuration**:
- 外显号码：申请400号码或固话
- TTS模板：预先审核通过

---

## 6. 推送通知服务

### Decision: 个推

**Rationale**:
- 国内推送到达率高
- 支持iOS/Android双端
- 有Flutter SDK

**Push Scenarios**:
| 场景 | 触发条件 | 消息内容 |
|------|----------|----------|
| 打卡提醒 | 每日定时（用户设置时间前1小时） | "别忘了今天的打卡哦～" |
| 结算通知 | 月度周期结束 | "您的追踪周期已结束，点击查看结算详情" |
| 奖励通知 | 获得奖励 | "恭喜您获得XX元奖励！" |
| 即将到期 | 周期结束前3天 | "您的追踪还有3天结束，请及时验证体重" |

---

## 7. 数据库设计考量

### PostgreSQL 选型理由

**Rationale**:
- JSONB支持（存储人脸特征等非结构化数据）
- 强事务支持（资金操作）
- 性能优秀，生态成熟

### Redis 使用场景

| 场景 | Key Pattern | TTL |
|------|-------------|-----|
| 验证码 | `sms:code:{phone}` | 5分钟 |
| 登录锁定 | `sms:lock:{phone}` | 10分钟 |
| 用户会话 | `session:{token}` | 30天 |
| 今日打卡标记 | `checkin:{user_id}:{date}` | 24小时 |
| 呼叫次数 | `reminder:count:{user_id}:{date}` | 24小时 |

---

## 8. 安全考虑

### 数据加密
- 人脸特征向量：AES-256加密存储
- 手机号：显示时脱敏（138****8000）
- 传输：全链路HTTPS

### 防刷策略
- 短信：同一手机号60秒间隔，每日上限10条
- 登录：错误3次锁定10分钟
- 支付：同一订单30分钟内有效

### 资金安全
- 保证金变更需双重确认
- 所有资金操作记录审计日志
- 退款需人工审核（超过阈值）

---

## 9. 未解决问题

| 问题 | 优先级 | 待定方案 |
|------|--------|----------|
| 体重照片作弊检测 | P2 | 初期人工审核，后期考虑AI识别体重秤数字 |
| 多设备登录策略 | P3 | 初期允许多端登录，共享会话 |
| 奖励池分配算法 | P3 | 初期简单平均，后期考虑加权（打卡完整度、超额比例） |
