# Quick Start Guide: 瘦了么减重追踪App

**Branch**: `001-slimup-app` | **Date**: 2026-01-14

## 1. 环境要求

### 后端开发环境

| 组件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | 推荐 Amazon Corretto 或 Eclipse Temurin |
| Maven | 3.8+ | 依赖管理 |
| PostgreSQL | 15+ | 主数据库 |
| Redis | 7+ | 缓存 |
| Docker | 20+ | 容器化部署（可选） |

### 移动端开发环境

| 组件 | 版本要求 | 说明 |
|------|----------|------|
| Flutter SDK | 3.16+ | 跨平台框架 |
| Dart | 3.2+ | 编程语言 |
| Android Studio | 2023.1+ | Android开发 |
| Xcode | 15+ | iOS开发（仅Mac） |

---

## 2. 项目初始化

### 2.1 克隆仓库

```bash
git clone <repository-url>
cd SlimUp
git checkout 001-slimup-app
```

### 2.2 后端初始化

```bash
# 进入后端目录
cd slimup-server

# 复制配置文件
cp src/main/resources/application-dev.yml.example src/main/resources/application-dev.yml

# 编辑配置文件，填入实际值
vim src/main/resources/application-dev.yml
```

**配置文件模板** (`application-dev.yml`):

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/slimup
    username: slimup
    password: <your-password>
  redis:
    host: localhost
    port: 6379

# 阿里云配置
aliyun:
  access-key-id: <your-access-key>
  access-key-secret: <your-secret>
  sms:
    sign-name: 瘦了么
    template-code: SMS_XXXXXX
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    bucket: slimup-images
  face:
    region: cn-shanghai
  voice:
    called-show-number: <your-number>

# 支付宝配置
alipay:
  app-id: <your-app-id>
  private-key: <your-private-key>
  alipay-public-key: <alipay-public-key>
  notify-url: https://api.slimup.com/v1/plan/payment/callback

# 个推配置
getui:
  app-id: <your-app-id>
  app-key: <your-app-key>
  master-secret: <your-master-secret>
```

### 2.3 数据库初始化

```bash
# 创建数据库
createdb slimup

# 执行迁移脚本
psql -d slimup -f database/migrations/V1__init_schema.sql
psql -d slimup -f database/migrations/V2__add_indexes.sql
```

### 2.4 启动后端服务

```bash
# 开发模式启动
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 或使用 Docker
docker-compose up -d
```

### 2.5 移动端初始化

```bash
# 进入移动端目录
cd slimup-mobile

# 安装依赖
flutter pub get

# 复制环境配置
cp lib/config/env.example.dart lib/config/env.dart

# 编辑环境配置
vim lib/config/env.dart
```

**环境配置模板** (`env.dart`):

```dart
class Env {
  static const String apiBaseUrl = 'https://api-dev.slimup.com/v1';
  static const String ossEndpoint = 'oss-cn-hangzhou.aliyuncs.com';
  static const String ossBucket = 'slimup-images';
}
```

### 2.6 运行移动端

```bash
# 检查设备
flutter devices

# 运行 (Android)
flutter run -d android

# 运行 (iOS)
flutter run -d ios

# 运行 (Web - 调试用)
flutter run -d chrome
```

---

## 3. 开发验证测试

### 3.1 后端健康检查

```bash
# 检查服务状态
curl http://localhost:8080/actuator/health

# 期望响应
{"status":"UP"}
```

### 3.2 API测试 (使用 curl)

```bash
# 1. 发送验证码
curl -X POST http://localhost:8080/v1/auth/sms/send \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000"}'

# 2. 登录
curl -X POST http://localhost:8080/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'

# 3. 获取用户资料 (替换 <token>)
curl http://localhost:8080/v1/user/profile \
  -H "Authorization: Bearer <token>"
```

### 3.3 移动端调试

```bash
# 查看日志
flutter logs

# 运行测试
flutter test

# 热重载
# 运行中按 r 键
```

---

## 4. 核心测试场景

### 场景1: 新用户注册完整流程

```
1. 打开App → 显示登录页
2. 输入手机号 → 点击获取验证码 → 收到短信
3. 输入验证码 → 登录成功 → 跳转到资料填写页
4. 填写昵称、体重、上传照片、设置目标
5. 提交 → 跳转到模式选择页
6. 选择免费模式 → 进入首页
```

### 场景2: 免费模式打卡

```
1. 首页点击"打卡"按钮
2. 拍照或选择相册照片
3. 可选填写备注
4. 提交 → 显示"打卡成功"
5. 日历显示今日已打卡
```

### 场景3: 付费模式开通

```
1. 首页或设置页点击"升级付费模式"
2. 阅读规则说明 → 点击"支付100元保证金"
3. 跳转支付宝 → 完成支付 → 返回App
4. 显示"付费追踪已开通"
5. 查看保证金状态为"已冻结"
```

### 场景4: 付费模式打卡（人脸验证）

```
1. 首页点击"打卡"按钮
2. 相机预览 → 检测到人脸 → 提示对准框内
3. 拍照 → 上传 → 后台人脸比对
4. 验证通过 → 显示"打卡成功 ✓已验证"
5. 或验证失败 → 提示"请确保是本人正脸照片"
```

---

## 5. 目录结构说明

```
SlimUp/
├── specs/                          # 规格文档
│   └── 001-slimup-app/
│       ├── spec.md                 # 功能规格
│       ├── plan.md                 # 实施计划
│       ├── research.md             # 技术研究
│       ├── data-model.md           # 数据模型
│       ├── quickstart.md           # 本文件
│       ├── contracts/
│       │   └── api-v1.yaml         # API契约
│       └── checklists/
│           └── requirements.md     # 需求检查清单
│
├── slimup-server/                  # 后端代码 (待创建)
│   ├── pom.xml
│   └── src/
│
├── slimup-mobile/                  # 移动端代码 (待创建)
│   ├── pubspec.yaml
│   └── lib/
│
├── database/                       # 数据库脚本 (待创建)
│   └── migrations/
│
├── deploy/                         # 部署配置 (待创建)
│   ├── docker-compose.yml
│   └── Dockerfile.server
│
└── docs/                           # 其他文档
    └── sdd-slimup.md               # 原始SDD文档
```

---

## 6. 常见问题

### Q1: 数据库连接失败

```
确认 PostgreSQL 已启动：
  pg_isready -h localhost -p 5432

确认数据库已创建：
  psql -l | grep slimup
```

### Q2: Redis 连接失败

```
确认 Redis 已启动：
  redis-cli ping

期望响应: PONG
```

### Q3: Flutter 依赖安装失败

```
尝试清理缓存：
  flutter clean
  flutter pub cache repair
  flutter pub get
```

### Q4: iOS 模拟器运行失败

```
确认 Xcode 命令行工具：
  xcode-select --install

打开 iOS 模拟器：
  open -a Simulator
```

### Q5: Android 设备未识别

```
开启 USB 调试，确认连接：
  adb devices

如果显示 unauthorized，在手机上确认授权
```

---

## 7. 下一步

1. 执行 `speckit.tasks` 生成任务清单
2. 按优先级 P1 → P4 顺序实现用户故事
3. 每完成一个用户故事，运行对应测试场景验证
4. MVP 目标：完成 P1+P2 用户故事（登录、资料、两种模式打卡）
