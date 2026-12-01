# System Architecture (`campus-sport`)

```mermaid
flowchart LR
    subgraph Client["前端 SPA (Vue 3 + Vite + Pinia + Element Plus + ECharts)"]
        WEB["学生/教工预约端 · 管理员运维看板"]
    end

    subgraph API["后端服务 (Spring Boot 2.7 · :9090)"]
        AUTH["Sa-Token JWT 鉴权 + 4 角色 RBAC 权限拦截"]
        CTRL["26 REST Controllers (场地/时段/预约/器材借还/活动报名/统计看板)"]
        SVC["MyBatis-Plus Service & 23 XML Mappers (0 处 ${} 拼接)"]
    end

    subgraph Storage["数据与文件层"]
        DB["MySQL 8.0 (sport-manage)"]
        FS["本地上传与静态资源存储"]
    end

    WEB <-->|Axios Bearer JWT| AUTH
    AUTH --> CTRL --> SVC --> DB
    CTRL --> FS
```

## 工程化特性

- **容器化全栈编排**：`docker-compose.yml` + `Dockerfile.backend` + `Dockerfile.frontend`（Nginx SPA）支持一条 `make docker-up` 拉起完整 MySQL + Spring Boot + Vue 3 服务栈，敏感密钥全部经环境变量注入。
- **静态契约与安全校验**：`make verify` 自动校验 23 个 MyBatis XML 解析合法性、Mapper 接口绑定完整性与零 `${}` SQL 注入拼接，并自动生成全量 REST 接口清单 [API_ENDPOINTS.md](API_ENDPOINTS.md)。
