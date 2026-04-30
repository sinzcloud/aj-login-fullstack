# AJ Login Fullstack Latest

这是一个围绕 AJ-Captcha 1.4.0 搭建的前后端联调示例项目，重点演示滑块拼图 `blockPuzzle` 和文字点选 `clickWord` 两种验证码模式的切换接入方式，以及 `aesStatus: true` 下前端坐标加密、后端最终校验的完整链路。项目使用本地 `Verify.vue` 组件对接 `/captcha/get`、`/captcha/check` 和登录校验流程，适合作为 AJ-Captcha 双模式接入、AES 配置联调和登录验证码方案落地的参考模板。

Spring Boot 3 + Vue 3 + Element Plus + AJ-Captcha 1.4.0 + MySQL + Redis + JWT + Docker Compose。

## 默认账号

```txt
admin / 123456
```

Docker Compose 默认会在后端启动时同步管理员账号：

```txt
APP_ADMIN_USERNAME=admin
APP_ADMIN_PASSWORD=123456
APP_ADMIN_FORCE_RESET_PASSWORD=true
```

如果数据库里已经有旧的 `admin` 密码，后端启动后也会按上面的环境变量重置；如果你不希望每次启动都覆盖管理员密码，可以把 `APP_ADMIN_FORCE_RESET_PASSWORD` 改成 `false`。

## 功能说明

- 用户名密码登录
- JWT 认证
- AJ-Captcha 双模式验证码
- MySQL 初始化脚本
- Redis 验证码缓存
- 前端本地 `Verify.vue` 验证码组件
- Docker Compose 一键启动

## 验证码模式

支持两种 AJ-Captcha 类型：

```txt
blockPuzzle  滑块拼图
clickWord    文字点选
```

相关文件：

```txt
frontend/src/views/Login.vue
frontend/src/components/verifition/Verify.vue
backend/src/main/java/com/example/ajlogin/controller/CaptchaController.java
backend/src/main/java/com/example/ajlogin/controller/AuthController.java
backend/src/main/java/com/example/ajlogin/config/AjCaptchaConfig.java
```

## 当前验证码流程

本项目当前采用的业务流程是：

```txt
/captcha/get
-> /captcha/check
-> /api/auth/login
```

说明：

- 前端先调用 `/captcha/get` 获取验证码图片、`token`、`secretKey`
- 前端使用 `secretKey` 对坐标 `pointJson` 做 AES 加密后提交到 `/captcha/check`
- `/captcha/check` 成功后，前端不再调用单独的 `/captcha/verify`
- 前端直接把 `token`、原始明文 `pointJson`、`secretKey` 提交给 `/api/auth/login`
- 后端登录接口内部按 AJ-Captcha 规则生成 `captchaVerification`，再调用 `verification(...)` 完成最终校验

这意味着：

- `/captcha/verify` 不是主流程必需接口
- 登录接口是最终验证码校验入口

## AES 配置

当前后端默认开启 AES：

```yaml
aj:
  captcha:
    aesStatus: true
```

开启后有两个要点：

- `/captcha/check` 必须提交加密后的 `pointJson`
- `/api/auth/login` 需要拿到原始明文 `pointJson` 和 `secretKey`，由后端内部生成最终校验参数

前端实现位置：

```txt
frontend/src/components/verifition/Verify.vue
```

## 一键启动

```bash
docker compose up -d --build
```

访问：

```txt
http://localhost
```

## 重新初始化数据库

如果之前已经启动过，需要删除 MySQL volume 才会重新执行 `mysql/init/01-init.sql`：

```bash
docker compose down -v
docker compose up -d --build
```

说明：

- 现在默认管理员密码会在后端启动时同步，不再必须依赖删库才能恢复 `admin / 123456`
- 删除 volume 仍然适用于你想彻底清空 MySQL 历史数据的场景

## 前端本地运行

```bash
cd frontend
pnpm install
pnpm dev
```

## 后端本地运行

```bash
cd backend
mvn spring-boot:run
```

## 验证码接口

后端已提供以下接口：

```txt
POST /captcha/get
POST /captcha/check
POST /captcha/verify
```

说明：

- `/captcha/get` 和 `/captcha/check` 是主流程接口
- `/captcha/verify` 目前仍保留在后端，但不再作为前端登录主流程的一部分

接口文件：

```txt
backend/src/main/java/com/example/ajlogin/controller/CaptchaController.java
```

如果浏览器请求 `/captcha/get` 返回 404，请重新构建服务：

```bash
docker compose down
docker compose up -d --build
```

## 登录接口

登录接口：

```txt
POST /api/auth/login
```

当前主流程下，前端提交的核心字段为：

```json
{
  "username": "admin",
  "password": "123456",
  "captchaType": "blockPuzzle",
  "token": "captcha-token",
  "rawPointJson": "{\"x\":142,\"y\":5}",
  "secretKey": "captcha-secret-key"
}
```

后端兼容字段定义见：

```txt
backend/src/main/java/com/example/ajlogin/dto/LoginRequest.java
```

## 本地组件说明

前端已移除 `aj-captcha` npm 组件，改为本地组件：

```txt
frontend/src/components/verifition/Verify.vue
```

登录页引用方式：

```js
import Verify from '@/components/verifition/Verify.vue'
```

组件暴露方法：

```js
verifyRef.value.show()
```

`Verify.vue` 当前职责：

- 调用 `/captcha/get` 拉取验证码
- 使用 `crypto-js` 加密坐标
- 调用 `/captcha/check` 完成第一次校验
- 将 `token`、原始 `pointJson`、`secretKey` 回传给登录页

## AJ-Captcha 配置说明

本项目通过 `AjCaptchaConfig` 手动装配 AJ-Captcha，并从 `application.yml` 读取配置。

常用配置位于：

```txt
backend/src/main/resources/application.yml
backend/src/main/java/com/example/ajlogin/config/AjCaptchaConfig.java
```

当前示例配置重点：

```yaml
aj:
  captcha:
    type: blockPuzzle
    cacheType: redis
    waterMark: Sinz
    slipOffset: 20
    aesStatus: true
```

## 字体说明

Windows 本地默认字体：

```txt
msyh.ttc
```

Docker Linux 字体通过环境变量覆盖，通常使用：

```txt
/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc
```

如果验证码图片生成异常，优先检查字体文件配置和容器内字体是否存在。

## 关键修复点

- 显式提供 `/captcha/get`、`/captcha/check` 接口
- 使用 `CaptchaRouter` 按 `captchaType` 路由到不同验证码服务
- Redis 缓存通过 SPI 注册
- 前端不再依赖第三方 `aj-captcha` 组件
- 登录流程已改为由 `/api/auth/login` 内部完成最终 `verification(...)`
- AES 模式下，`/check` 与登录阶段分别使用加密坐标和明文坐标

## 常见问题

### `/captcha/get` 返回 404

重新构建并启动：

```bash
docker compose down
docker compose up -d --build
```

### 登录时报“验证码校验失败”

重点检查：

- 前端传给 `/captcha/check` 的是否是加密后的 `pointJson`
- 前端传给 `/api/auth/login` 的是否是原始明文 `rawPointJson`
- 登录请求里是否带了 `/captcha/get` 返回的 `secretKey`
- 前后端是否都已重启到最新代码

### 验证码图片生成失败

重点检查：

- 字体配置是否正确
- Redis 是否正常
- Docker 环境内字体文件是否存在
