# 高校体育馆场地预约与器材管理系统

一个面向课程实践的前后端分离项目，覆盖场地预约、器材借用、活动报名和后台权限管理。仓库保留了 Vue 前端、Spring Boot 后端以及若干数据库增量脚本。

![登录页（本地前端实拍）](docs/screenshots/login.png)

> 截图来自仓库当前前端的本地开发服务器，未连接后端或真实用户数据。

[English](README_EN.md)

## 功能范围

- 用户端：注册登录、公告与教学内容、场地和时段查询、预约、活动报名、器材借还
- 管理端：用户、角色、权限、场地、时段、维护计划、活动、器材与借用记录
- 鉴权：BCrypt 密码校验、Sa-Token JWT、按角色下发菜单与按钮权限
- 展示：统计卡片、状态分布、场地热度和最近订单

## 技术结构

```text
Vue 3 / Vite / Pinia / Element Plus
                │ HTTP + Bearer Token
Spring Boot 2.7 / Sa-Token / MyBatis-Plus
                │
          MySQL 或 MariaDB
```

前端位于 `front/`，后端位于 `admin/`。上传文件默认落在本机 `files/`，运行配置由未跟踪的 `application.yml` 提供。

## 当前可验证状态

在 2026-09-01 对固定仓库快照执行：

```powershell
cd front
npm ci
npm run build
```

前端生产构建成功。后端源码和增量 SQL 已检查，但仓库**没有完整的基础建库/建表 SQL**；`scripts/install-*.sql` 只能为已有兼容数据库增加模块。因此，当前仓库不能仅凭公开文件在空数据库上复现完整业务流程。

## 本地运行

仅预览前端界面：

```powershell
cd front
npm ci
npm run dev
```

完整运行还需要 JDK 8、Maven、MySQL/MariaDB，以及与实体和 Mapper 匹配的基础数据库：

1. 准备兼容的 `sport-manage` 基础库；需要活动、器材或四角色权限时，再执行 `scripts/` 下对应增量脚本。
2. 将 `admin/src/main/resources/application.yml.example` 复制为 `application.yml`，填写本地数据库连接和新的 JWT 密钥。
3. 在 `admin/` 执行 `mvn -DskipTests package`，再运行 `java -jar target/boot.jar`。
4. 在 `front/` 执行 `npm run dev`。

默认端口为前端 `7000`、后端 `9090`。演示流程见 [演示手册](演示手册.md)。

## 使用边界

这是课程项目，不应直接作为生产系统部署。仓库中的演示账号、默认口令和代码内的本地数据库默认值仅用于历史演示；公开部署前必须更换，并补齐数据库迁移、自动化后端测试、权限审计和文件上传限制。

## License

[MIT](LICENSE)
