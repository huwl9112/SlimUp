# Implementation Plan: 瘦了么减重追踪App

**Branch**: `001-slimup-app` | **Date**: 2026-01-14 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `/specs/001-slimup-app/spec.md`

## Summary

构建一款跨平台减重追踪App，支持iOS和Android。用户通过手机号登录后填写个人资料，可选择免费追踪（每日自由打卡）或付费追踪（100元保证金+人脸验证+呼叫提醒）模式。付费模式在月度结束时根据达标情况退还保证金或将其转入奖励池，表现优秀的用户可获得额外奖励。

## Technical Context

**Language/Version**: 
- 后端：Java 17 + Spring Boot 2.7.18
- 移动端：Dart 3.x + Flutter 3.x
- Web管理端（可选）：Vue 2.x

**Primary Dependencies**: 
- 后端：Spring Boot, Spring Security, Spring Data JPA, MyBatis-Plus
- 移动端：Flutter, Dio, Provider/Riverpod, Camera
- Web端：Vue 2, Element UI, Axios

**Storage**: 
- 主数据库：PostgreSQL 15
- 缓存：Redis 7
- 对象存储：阿里云OSS

**Testing**: 
- 后端：JUnit 5, Mockito, Testcontainers
- 移动端：Flutter Test, Integration Test

**Target Platform**: 
- 移动端：iOS 12+, Android 6.0+ (API 23+)
- 后端：Linux Server (Docker/K8s)

**Project Type**: Mobile + API (跨平台移动应用 + 后端服务)

**Performance Goals**: 
- API响应时间 < 200ms (P95)
- 打卡+人脸验证 < 3秒
- 支持10,000并发用户

**Constraints**: 
- 内存占用 < 150MB (移动端)
- 支持离线打卡（网络恢复后同步）
- 语音呼叫仅在8:00-22:00

**Scale/Scope**: 
- 初期目标：10万注册用户
- 日活：1万用户
- 核心页面：约15个

## Third-Party Services

| 服务 | 提供商 | 用途 |
|------|--------|------|
| 短信验证码 | 阿里云SMS | 登录验证 |
| 对象存储 | 阿里云OSS | 照片存储 |
| 人脸识别 | 阿里云视觉智能 / 百度AI | 打卡验证 |
| 支付 | 支付宝开放平台 | 保证金收取/退还 |
| 语音呼叫 | 阿里云语音服务 | 未打卡提醒 |
| 推送通知 | 个推 | App消息推送 |

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| 检查项 | 状态 | 说明 |
|--------|------|------|
| 架构简洁性 | ✅ PASS | 标准三层架构：Controller-Service-Repository |
| 技术选型合理性 | ✅ PASS | Spring Boot生态成熟，Flutter跨平台节省成本 |
| 外部依赖可控 | ✅ PASS | 主要依赖阿里云服务，有成熟SDK |
| 安全考虑 | ✅ PASS | 人脸特征加密存储，资金操作有审计日志 |
| 可测试性 | ✅ PASS | 分层设计，便于单元测试和集成测试 |

## Project Structure

### Documentation (this feature)

```text
specs/001-slimup-app/
├── spec.md              # 功能规格
├── plan.md              # 本文件 - 实施计划
├── research.md          # Phase 0 - 技术研究
├── data-model.md        # Phase 1 - 数据模型
├── quickstart.md        # Phase 1 - 快速启动指南
├── contracts/           # Phase 1 - API契约
│   └── api-v1.yaml      # OpenAPI 3.0 规范
├── checklists/          # 检查清单
│   └── requirements.md  # 需求检查清单
└── tasks.md             # Phase 2 - 任务清单
```

### Source Code (repository root)

```text
# 后端服务 (Spring Boot)
slimup-server/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/slimup/
│   │   │   ├── SlimUpApplication.java
│   │   │   ├── config/           # 配置类
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── RedisConfig.java
│   │   │   │   └── OssConfig.java
│   │   │   ├── controller/       # REST控制器
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── PlanController.java
│   │   │   │   ├── CheckInController.java
│   │   │   │   ├── SettlementController.java
│   │   │   │   └── RewardController.java
│   │   │   ├── service/          # 业务逻辑
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── PlanService.java
│   │   │   │   ├── CheckInService.java
│   │   │   │   ├── FaceVerifyService.java
│   │   │   │   ├── ReminderService.java
│   │   │   │   ├── SettlementService.java
│   │   │   │   ├── RewardService.java
│   │   │   │   └── PaymentService.java
│   │   │   ├── repository/       # 数据访问
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── TrackingPlanRepository.java
│   │   │   │   ├── CheckInRepository.java
│   │   │   │   ├── DepositRepository.java
│   │   │   │   └── RewardRepository.java
│   │   │   ├── entity/           # JPA实体
│   │   │   │   ├── User.java
│   │   │   │   ├── TrackingPlan.java
│   │   │   │   ├── CheckIn.java
│   │   │   │   ├── Deposit.java
│   │   │   │   ├── RewardPool.java
│   │   │   │   ├── Reward.java
│   │   │   │   └── ReminderLog.java
│   │   │   ├── dto/              # 数据传输对象
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   ├── integration/      # 第三方集成
│   │   │   │   ├── sms/          # 短信服务
│   │   │   │   ├── oss/          # 对象存储
│   │   │   │   ├── face/         # 人脸识别
│   │   │   │   ├── payment/      # 支付
│   │   │   │   ├── voice/        # 语音呼叫
│   │   │   │   └── push/         # 推送
│   │   │   ├── scheduler/        # 定时任务
│   │   │   │   ├── ReminderScheduler.java
│   │   │   │   └── SettlementScheduler.java
│   │   │   └── common/           # 公共模块
│   │   │       ├── exception/
│   │   │       ├── util/
│   │   │       └── constant/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/
│       └── java/com/slimup/
│           ├── controller/       # Controller测试
│           ├── service/          # Service测试
│           └── integration/      # 集成测试

# 移动端 (Flutter)
slimup-mobile/
├── pubspec.yaml
├── lib/
│   ├── main.dart
│   ├── app/
│   │   ├── routes.dart           # 路由配置
│   │   └── theme.dart            # 主题配置
│   ├── models/                   # 数据模型
│   │   ├── user.dart
│   │   ├── tracking_plan.dart
│   │   ├── check_in.dart
│   │   └── reward.dart
│   ├── services/                 # API服务
│   │   ├── api_client.dart
│   │   ├── auth_service.dart
│   │   ├── user_service.dart
│   │   ├── plan_service.dart
│   │   ├── checkin_service.dart
│   │   └── reward_service.dart
│   ├── providers/                # 状态管理
│   │   ├── auth_provider.dart
│   │   ├── user_provider.dart
│   │   ├── plan_provider.dart
│   │   └── checkin_provider.dart
│   ├── pages/                    # 页面
│   │   ├── splash/               # 启动页
│   │   ├── auth/                 # 登录
│   │   │   ├── login_page.dart
│   │   │   └── verify_code_page.dart
│   │   ├── profile/              # 个人资料
│   │   │   ├── profile_setup_page.dart
│   │   │   └── profile_edit_page.dart
│   │   ├── mode/                 # 模式选择
│   │   │   ├── mode_select_page.dart
│   │   │   └── payment_page.dart
│   │   ├── home/                 # 首页
│   │   │   └── home_page.dart
│   │   ├── checkin/              # 打卡
│   │   │   ├── checkin_page.dart
│   │   │   ├── camera_page.dart
│   │   │   └── checkin_history_page.dart
│   │   ├── settlement/           # 结算
│   │   │   └── settlement_page.dart
│   │   ├── reward/               # 奖励
│   │   │   └── reward_pool_page.dart
│   │   └── settings/             # 设置
│   │       └── settings_page.dart
│   ├── widgets/                  # 公共组件
│   │   ├── calendar_widget.dart
│   │   ├── weight_input.dart
│   │   ├── photo_picker.dart
│   │   └── loading_overlay.dart
│   └── utils/                    # 工具类
│       ├── storage.dart
│       ├── validators.dart
│       └── date_utils.dart
├── test/
│   ├── unit/
│   └── widget/
├── android/
└── ios/

# 数据库迁移
database/
├── migrations/
│   ├── V1__init_schema.sql
│   ├── V2__add_indexes.sql
│   └── V3__seed_data.sql
└── README.md

# 部署配置
deploy/
├── docker-compose.yml
├── Dockerfile.server
└── nginx.conf
```

**Structure Decision**: 采用 Mobile + API 架构，后端使用 Spring Boot 单体服务（初期），移动端使用 Flutter 实现跨平台。数据库使用 PostgreSQL，缓存使用 Redis。

## Complexity Tracking

> 无违规项，架构设计符合简洁性原则

| 违规项 | 为何必要 | 拒绝更简单方案的原因 |
|--------|----------|----------------------|
| 无 | - | - |

## Implementation Phases

### Phase 0: Research & Preparation
- 第三方服务接入调研（阿里云SMS、OSS、人脸识别、语音呼叫、支付宝）
- 技术选型验证（Flutter人脸识别本地预处理方案）
- 输出：research.md

### Phase 1: Design & Contracts
- 数据模型设计（data-model.md）
- API契约定义（contracts/api-v1.yaml）
- 快速启动指南（quickstart.md）

### Phase 2: Task Breakdown
- 按用户故事优先级拆解任务
- 输出：tasks.md
