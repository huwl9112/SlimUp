# Tasks: 瘦了么减重追踪App

**Input**: Design documents from `/specs/001-slimup-app/`  
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/api-v1.yaml ✅

**Tests**: 本任务清单包含测试任务，采用TDD方式开发。

**Organization**: 任务按用户故事组织，支持独立实现和测试。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行执行（不同文件，无依赖）
- **[Story]**: 所属用户故事（US1, US2...）
- 包含精确文件路径

---

## Phase 1: Setup (项目初始化)

**Purpose**: 项目结构创建和基础配置

- [ ] T001 创建后端项目结构 slimup-server/ (Spring Boot)
- [ ] T002 创建移动端项目结构 slimup-mobile/ (Flutter)
- [ ] T003 [P] 初始化后端 pom.xml 添加 Spring Boot 2.7.18 及相关依赖
- [ ] T004 [P] 初始化移动端 pubspec.yaml 添加 Flutter 依赖
- [ ] T005 [P] 创建数据库迁移目录 database/migrations/
- [ ] T006 [P] 创建部署配置目录 deploy/ 及 docker-compose.yml

---

## Phase 2: Foundational (基础设施)

**Purpose**: 核心基础设施，必须在所有用户故事开始前完成

**⚠️ CRITICAL**: 此阶段完成前，任何用户故事不可开始

### 后端基础设施

- [ ] T007 执行数据库迁移脚本 V1__init_schema.sql 创建所有表结构
- [ ] T008 [P] 配置 Spring Security 和 JWT 认证框架 slimup-server/src/main/java/com/slimup/config/SecurityConfig.java
- [ ] T009 [P] 配置 Redis 连接和缓存管理 slimup-server/src/main/java/com/slimup/config/RedisConfig.java
- [ ] T010 [P] 配置阿里云 OSS 客户端 slimup-server/src/main/java/com/slimup/config/OssConfig.java
- [ ] T011 [P] 创建统一响应格式 ApiResponse 和 ErrorResponse slimup-server/src/main/java/com/slimup/common/response/
- [ ] T012 [P] 创建全局异常处理器 slimup-server/src/main/java/com/slimup/common/exception/GlobalExceptionHandler.java
- [ ] T013 创建 JPA 基础实体类 BaseEntity slimup-server/src/main/java/com/slimup/entity/BaseEntity.java

### 移动端基础设施

- [ ] T014 [P] 配置 API 客户端和拦截器 slimup-mobile/lib/services/api_client.dart
- [ ] T015 [P] 配置路由管理 slimup-mobile/lib/app/routes.dart
- [ ] T016 [P] 配置主题和样式 slimup-mobile/lib/app/theme.dart
- [ ] T017 [P] 创建本地存储工具类 slimup-mobile/lib/utils/storage.dart
- [ ] T018 [P] 创建通用 Widget 组件（Loading、Toast等）slimup-mobile/lib/widgets/

**Checkpoint**: 基础设施就绪，用户故事实现可以开始

---

## Phase 3: User Story 1+2 - 登录注册+个人资料 (Priority: P1) 🎯 MVP

**Goal**: 用户能够通过手机号登录并完善个人资料

**Independent Test**: 输入手机号 → 获取验证码 → 登录 → 填写资料 → 保存成功

### 后端 - 认证服务

- [ ] T019 [P] [US1] 创建 User 实体类 slimup-server/src/main/java/com/slimup/entity/User.java
- [ ] T020 [P] [US1] 创建 UserRepository 接口 slimup-server/src/main/java/com/slimup/repository/UserRepository.java
- [ ] T021 [US1] 创建 SMS 集成服务 slimup-server/src/main/java/com/slimup/integration/sms/AliyunSmsService.java
- [ ] T022 [US1] 实现 AuthService 认证服务 slimup-server/src/main/java/com/slimup/service/AuthService.java
- [ ] T023 [US1] 实现 AuthController 接口 /auth/sms/send, /auth/login, /auth/logout slimup-server/src/main/java/com/slimup/controller/AuthController.java

### 后端 - 用户服务

- [ ] T024 [US2] 创建 OSS 上传服务 slimup-server/src/main/java/com/slimup/integration/oss/OssUploadService.java
- [ ] T025 [US2] 创建人脸识别集成服务 slimup-server/src/main/java/com/slimup/integration/face/FaceRecognitionService.java
- [ ] T026 [US2] 实现 UserService 用户服务 slimup-server/src/main/java/com/slimup/service/UserService.java
- [ ] T027 [US2] 实现 UserController 接口 /user/profile, /user/face/register, /user/avatar/upload slimup-server/src/main/java/com/slimup/controller/UserController.java

### 移动端 - 登录模块

- [ ] T028 [P] [US1] 创建 User 数据模型 slimup-mobile/lib/models/user.dart
- [ ] T029 [US1] 实现 AuthService API 调用 slimup-mobile/lib/services/auth_service.dart
- [ ] T030 [US1] 实现 AuthProvider 状态管理 slimup-mobile/lib/providers/auth_provider.dart
- [ ] T031 [US1] 实现登录页面 slimup-mobile/lib/pages/auth/login_page.dart
- [ ] T032 [US1] 实现验证码输入页面 slimup-mobile/lib/pages/auth/verify_code_page.dart

### 移动端 - 资料模块

- [ ] T033 [US2] 实现 UserService API 调用 slimup-mobile/lib/services/user_service.dart
- [ ] T034 [US2] 实现 UserProvider 状态管理 slimup-mobile/lib/providers/user_provider.dart
- [ ] T035 [US2] 实现资料填写页面 slimup-mobile/lib/pages/profile/profile_setup_page.dart
- [ ] T036 [P] [US2] 创建照片选择组件 slimup-mobile/lib/widgets/photo_picker.dart
- [ ] T037 [P] [US2] 创建体重输入组件 slimup-mobile/lib/widgets/weight_input.dart

**Checkpoint**: 登录和资料填写功能可独立测试

---

## Phase 4: User Story 3+4 - 免费追踪模式 (Priority: P2)

**Goal**: 用户能够选择免费模式并完成每日打卡

**Independent Test**: 选择免费模式 → 创建计划 → 每日打卡上传照片 → 查看打卡日历

### 后端 - 追踪计划

- [ ] T038 [P] [US3] 创建 TrackingPlan 实体类 slimup-server/src/main/java/com/slimup/entity/TrackingPlan.java
- [ ] T039 [P] [US3] 创建 TrackingPlanRepository 接口 slimup-server/src/main/java/com/slimup/repository/TrackingPlanRepository.java
- [ ] T040 [US3] 实现 PlanService 计划服务 slimup-server/src/main/java/com/slimup/service/PlanService.java
- [ ] T041 [US3] 实现 PlanController 接口 /plan/current, /plan/create slimup-server/src/main/java/com/slimup/controller/PlanController.java

### 后端 - 打卡功能

- [ ] T042 [P] [US4] 创建 CheckIn 实体类 slimup-server/src/main/java/com/slimup/entity/CheckIn.java
- [ ] T043 [P] [US4] 创建 CheckInRepository 接口 slimup-server/src/main/java/com/slimup/repository/CheckInRepository.java
- [ ] T044 [US4] 实现 CheckInService 打卡服务 slimup-server/src/main/java/com/slimup/service/CheckInService.java
- [ ] T045 [US4] 实现 CheckInController 接口 /checkin/upload, /checkin/today, /checkin/list, /checkin/calendar slimup-server/src/main/java/com/slimup/controller/CheckInController.java

### 移动端 - 模式选择和打卡

- [ ] T046 [P] [US3] 创建 TrackingPlan 数据模型 slimup-mobile/lib/models/tracking_plan.dart
- [ ] T047 [US3] 实现 PlanService API 调用 slimup-mobile/lib/services/plan_service.dart
- [ ] T048 [US3] 实现 PlanProvider 状态管理 slimup-mobile/lib/providers/plan_provider.dart
- [ ] T049 [US3] 实现模式选择页面 slimup-mobile/lib/pages/mode/mode_select_page.dart
- [ ] T050 [P] [US4] 创建 CheckIn 数据模型 slimup-mobile/lib/models/check_in.dart
- [ ] T051 [US4] 实现 CheckInService API 调用 slimup-mobile/lib/services/checkin_service.dart
- [ ] T052 [US4] 实现 CheckInProvider 状态管理 slimup-mobile/lib/providers/checkin_provider.dart
- [ ] T053 [US4] 实现首页 slimup-mobile/lib/pages/home/home_page.dart
- [ ] T054 [US4] 实现打卡页面 slimup-mobile/lib/pages/checkin/checkin_page.dart
- [ ] T055 [US4] 实现打卡历史页面 slimup-mobile/lib/pages/checkin/checkin_history_page.dart
- [ ] T056 [P] [US4] 创建打卡日历组件 slimup-mobile/lib/widgets/calendar_widget.dart

**Checkpoint**: 免费模式完整流程可独立测试

---

## Phase 5: User Story 5+6 - 付费追踪模式 (Priority: P2)

**Goal**: 用户能够支付保证金开通付费模式，并通过人脸验证完成打卡

**Independent Test**: 支付100元 → 开通付费模式 → 上传带人脸照片 → 验证通过 → 打卡成功

### 后端 - 支付服务

- [ ] T057 [P] [US5] 创建 Deposit 实体类 slimup-server/src/main/java/com/slimup/entity/Deposit.java
- [ ] T058 [P] [US5] 创建 DepositRepository 接口 slimup-server/src/main/java/com/slimup/repository/DepositRepository.java
- [ ] T059 [US5] 创建支付宝集成服务 slimup-server/src/main/java/com/slimup/integration/payment/AlipayService.java
- [ ] T060 [US5] 实现 PaymentService 支付服务 slimup-server/src/main/java/com/slimup/service/PaymentService.java
- [ ] T061 [US5] 扩展 PlanController 添加支付相关接口 /plan/payment/callback, /plan/{planId}/upgrade

### 后端 - 人脸验证打卡

- [ ] T062 [US6] 实现 FaceVerifyService 人脸验证服务 slimup-server/src/main/java/com/slimup/service/FaceVerifyService.java
- [ ] T063 [US6] 扩展 CheckInService 添加人脸验证逻辑（付费模式）

### 移动端 - 支付和人脸验证

- [ ] T064 [US5] 实现支付页面 slimup-mobile/lib/pages/mode/payment_page.dart
- [ ] T065 [US5] 集成支付宝 SDK slimup-mobile/pubspec.yaml 添加 tobias 依赖
- [ ] T066 [US6] 实现相机页面（人脸检测预览）slimup-mobile/lib/pages/checkin/camera_page.dart
- [ ] T067 [US6] 集成 google_ml_kit 本地人脸检测 slimup-mobile/pubspec.yaml

**Checkpoint**: 付费模式支付+人脸验证打卡完整流程可测试

---

## Phase 6: User Story 7 - 未打卡呼叫提醒 (Priority: P3)

**Goal**: 付费用户未打卡时收到语音呼叫提醒

**Independent Test**: 设定提醒时间 → 到时间未打卡 → 收到电话 → 打卡后停止呼叫

### 后端 - 提醒服务

- [ ] T068 [P] [US7] 创建 ReminderLog 实体类 slimup-server/src/main/java/com/slimup/entity/ReminderLog.java
- [ ] T069 [P] [US7] 创建 ReminderLogRepository 接口 slimup-server/src/main/java/com/slimup/repository/ReminderLogRepository.java
- [ ] T070 [US7] 创建阿里云语音呼叫集成服务 slimup-server/src/main/java/com/slimup/integration/voice/AliyunVoiceService.java
- [ ] T071 [US7] 实现 ReminderService 提醒服务 slimup-server/src/main/java/com/slimup/service/ReminderService.java
- [ ] T072 [US7] 实现提醒定时任务 slimup-server/src/main/java/com/slimup/scheduler/ReminderScheduler.java

### 移动端 - 设置页面

- [ ] T073 [US7] 实现设置页面 slimup-mobile/lib/pages/settings/settings_page.dart
- [ ] T074 [US7] 添加提醒时间设置 API 调用

**Checkpoint**: 呼叫提醒功能可独立测试（需后台定时任务运行）

---

## Phase 7: User Story 8+9 - 月度结算 (Priority: P3)

**Goal**: 月度结束时根据达标情况退还或没收保证金

**Independent Test**: 月度结束 → 上传最终体重 → 系统判定 → 保证金退还/没收

### 后端 - 结算服务

- [ ] T075 [US8] 实现 SettlementService 结算服务 slimup-server/src/main/java/com/slimup/service/SettlementService.java
- [ ] T076 [US8] 实现结算定时任务 slimup-server/src/main/java/com/slimup/scheduler/SettlementScheduler.java
- [ ] T077 [US8] 实现 SettlementController 接口 /settlement/detail, /settlement/verify-weight slimup-server/src/main/java/com/slimup/controller/SettlementController.java
- [ ] T078 [US9] 扩展 PaymentService 添加退款逻辑

### 移动端 - 结算页面

- [ ] T079 [US8] 实现结算详情页面 slimup-mobile/lib/pages/settlement/settlement_page.dart
- [ ] T080 [US9] 添加最终体重验证上传功能

**Checkpoint**: 月度结算流程完整可测试

---

## Phase 8: User Story 10 - 奖励池与优秀用户奖励 (Priority: P4)

**Goal**: 优秀用户从奖励池获得额外奖金

**Independent Test**: 查看奖励池余额 → 月初分配 → 优秀用户收到奖励

### 后端 - 奖励服务

- [ ] T081 [P] [US10] 创建 RewardPool 实体类 slimup-server/src/main/java/com/slimup/entity/RewardPool.java
- [ ] T082 [P] [US10] 创建 Reward 实体类 slimup-server/src/main/java/com/slimup/entity/Reward.java
- [ ] T083 [P] [US10] 创建 RewardRepository 接口 slimup-server/src/main/java/com/slimup/repository/RewardRepository.java
- [ ] T084 [US10] 实现 RewardService 奖励服务 slimup-server/src/main/java/com/slimup/service/RewardService.java
- [ ] T085 [US10] 实现 RewardController 接口 /reward/pool, /reward/my slimup-server/src/main/java/com/slimup/controller/RewardController.java
- [ ] T086 [US10] 扩展结算定时任务添加奖励分配逻辑

### 移动端 - 奖励页面

- [ ] T087 [P] [US10] 创建 Reward 数据模型 slimup-mobile/lib/models/reward.dart
- [ ] T088 [US10] 实现 RewardService API 调用 slimup-mobile/lib/services/reward_service.dart
- [ ] T089 [US10] 实现奖励池页面 slimup-mobile/lib/pages/reward/reward_pool_page.dart

**Checkpoint**: 奖励系统完整可测试

---

## Phase 9: Polish & 集成测试

**Purpose**: 跨用户故事的改进和优化

- [ ] T090 [P] 创建个推推送集成服务 slimup-server/src/main/java/com/slimup/integration/push/GetuiPushService.java
- [ ] T091 [P] 实现各场景推送通知（打卡提醒、结算通知、奖励通知）
- [ ] T092 [P] 完善后端 application.yml 配置模板
- [ ] T093 [P] 创建 Dockerfile.server 和 nginx.conf
- [ ] T094 [P] 编写后端单元测试 slimup-server/src/test/java/com/slimup/service/
- [ ] T095 [P] 编写移动端 Widget 测试 slimup-mobile/test/
- [ ] T096 完善 quickstart.md 验证所有启动步骤
- [ ] T097 代码审查和重构
- [ ] T098 性能优化（Redis缓存、SQL查询优化）

---

## Dependencies & Execution Order

### Phase Dependencies

```
Phase 1 (Setup)
    │
    ▼
Phase 2 (Foundational) ─── BLOCKS ALL USER STORIES
    │
    ├─────────────────────────────────────────────┐
    ▼                                             ▼
Phase 3 (US1+US2: 登录+资料) P1 MVP         Phase 4 (US3+US4: 免费模式) P2
    │                                             │
    └───────────────┬─────────────────────────────┘
                    ▼
            Phase 5 (US5+US6: 付费模式) P2
                    │
    ┌───────────────┴───────────────┐
    ▼                               ▼
Phase 6 (US7: 呼叫提醒) P3    Phase 7 (US8+US9: 结算) P3
    │                               │
    └───────────────┬───────────────┘
                    ▼
            Phase 8 (US10: 奖励) P4
                    │
                    ▼
            Phase 9 (Polish)
```

### User Story Dependencies

| 用户故事 | 依赖 | 可并行 |
|----------|------|--------|
| US1+US2 (登录+资料) | Phase 2 Foundational | 可独立开发 |
| US3+US4 (免费模式) | Phase 2 Foundational | 可独立开发 |
| US5+US6 (付费模式) | US3+US4 (需要计划和打卡基础) | - |
| US7 (呼叫提醒) | US5+US6 (需要付费模式) | 可与US8+US9并行 |
| US8+US9 (结算) | US5+US6 (需要保证金) | 可与US7并行 |
| US10 (奖励) | US8+US9 (需要结算流程) | - |

### Parallel Opportunities

**同时开发**:
- 后端和移动端可并行开发（API先行，Mock数据）
- US1+US2 和 US3+US4 可由不同开发者并行

---

## Summary

| 阶段 | 任务数 | 核心交付 |
|------|--------|----------|
| Phase 1 Setup | 6 | 项目结构 |
| Phase 2 Foundational | 12 | 基础设施 |
| Phase 3 US1+US2 (P1) | 19 | 登录注册+资料 (MVP) |
| Phase 4 US3+US4 (P2) | 19 | 免费模式打卡 |
| Phase 5 US5+US6 (P2) | 11 | 付费模式+人脸验证 |
| Phase 6 US7 (P3) | 7 | 呼叫提醒 |
| Phase 7 US8+US9 (P3) | 6 | 月度结算 |
| Phase 8 US10 (P4) | 9 | 奖励系统 |
| Phase 9 Polish | 9 | 集成优化 |
| **Total** | **98** | |

### MVP Scope (建议)

完成 Phase 1-4 即可达到 MVP：
- 用户登录注册 ✓
- 个人资料管理 ✓
- 免费/付费模式选择 ✓
- 每日打卡 ✓

后续迭代添加：呼叫提醒 → 结算系统 → 奖励池
