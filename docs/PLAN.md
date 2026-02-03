# only-report 开发计划

## 项目信息
- **项目名**：only-report
- **技术栈**：Java + Spring Boot 3.x + MySQL 8.0 + Vue 3 + Element Plus + ECharts
- **PROJECT_ROOT**：`/Users/huangyiwei/Java/only-report`

---

## Phase 1: 基础框架搭建

### 1.1 后端初始化
| 序号 | 任务 | 状态 | 备注 |
|------|------|------|------|
| 1.1.1 | 创建 Spring Boot 项目 | ✅ | |
| 1.1.2 | 配置 MySQL + MyBatis-Plus | ✅ | |
| 1.1.3 | 统一响应封装 Result<T> | ✅ | |
| 1.1.4 | 全局异常处理 GlobalExceptionHandler | ✅ | |
| 1.1.5 | 配置 JWT + Spring Security | ✅ | |

**后端依赖**：
```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- MyBatis-Plus -->
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>3.5.5</version>
    </dependency>

    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### 1.2 前端初始化
| 序号 | 任务 | 状态 | 备注 |
|------|------|------|------|
| 1.2.1 | 创建 Vue 3 项目 | ✅ | Vite + Vue3 + TypeScript |
| 1.2.2 | 集成 Element Plus | ✅ | |
| 1.2.3 | 集成 Pinia 状态管理 | ✅ | |
| 1.2.4 | 集成 Vue Router | ✅ | |
| 1.2.5 | 配置 Axios 请求封装 | ✅ | |

**前端依赖**：
```bash
npm create vite@latest frontend -- --template vue-ts
cd frontend
npm install element-plus @element-plus/icons-vue
npm install axios pinia vue-router
npm install echarts @types/echarts
```

---

## Phase 2: 用户认证模块

### 2.1 后端
| 序号 | 任务 | 状态 |
|------|------|------|
| 2.1.1 | 设计用户表 sys_user | ✅ |
| 2.1.2 | 实现 User 实体类和 Mapper | ✅ |
| 2.1.3 | 实现 UserService | ✅ |
| 2.1.4 | 实现 JWT 工具类 JwtUtil | ✅ |
| 2.1.5 | 实现登录接口 AuthController | ✅ |
| 2.1.6 | 实现 Security 配置 | ✅ |
| 2.1.7 | 实现 JWT 过滤器 JwtFilter | ✅ |

### 2.2 前端
| 序号 | 任务 | 状态 |
|------|------|------|
| 2.2.1 | 登录页面 login.vue | ✅ |
| 2.2.2 | 登录 API 调用封装 | ✅ |
| 2.2.3 | Token 存储和拦截器 | ✅ |
| 2.2.4 | 布局框架 layout.vue | ✅ |
| 2.2.5 | 仪表盘页面 dashboard.vue | ✅ |

---

## Phase 3: 数据源管理模块

### 3.1 后端
| 序号 | 任务 | 状态 |
|------|------|------|
| 3.1.1 | 设计数据源表 datasource | ✅ |
| 3.1.2 | 实现 Datasource 实体类 | ✅ |
| 3.1.3 | 实现连接池管理 ConnectionPool | ✅ |
| 3.1.4 | 实现 DatasourceController | ✅ |
| 3.1.5 | 实现连接测试功能 | ✅ |

### 3.2 前端
| 序号 | 任务 | 状态 |
|------|------|------|
| 3.2.1 | 数据源列表页面 | ⏳ |
| 3.2.2 | 数据源新增/编辑弹窗 | ⏳ |
| 3.2.3 | 测试连接功能 | ⏳ |

---

## Phase 4: 报表模板模块

### 4.1 后端
| 序号 | 任务 | 状态 |
|------|------|------|
| 4.1.1 | 设计报表表 report_template | ✅ |
| 4.1.2 | 设计图表表 report_chart | ✅ |
| 4.1.3 | 实现 ReportService | ✅ |
| 4.1.4 | 实现 ReportController | ✅ |
| 4.1.5 | 实现 ChartService | ✅ |

### 4.2 前端
| 序号 | 任务 | 状态 |
|------|------|------|
| 4.2.1 | 报表列表页面 | ⏳ |
| 4.2.2 | 报表新增/编辑页面 | ⏳ |

---

## Phase 5: 报表设计器（核心）

### 5.1 后端
| 序号 | 任务 | 状态 |
|------|------|------|
| 5.1.1 | 实现 SQL 解析器 | ✅ |
| 5.1.2 | 实现数据查询接口 | ✅ |
| 5.1.3 | 实现图表配置保存 | ✅ |

### 5.2 前端
| 序号 | 任务 | 状态 |
|------|------|------|
| 5.2.1 | 拖拽组件面板 | ✅ |
| 5.2.2 | ECharts 图表封装 | ✅ |
| 5.2.3 | 图表配置面板 | ✅ |
| 5.2.4 | SQL 编辑器 | ✅ |
| 5.2.5 | 实时预览功能 | ✅ |

---

## Phase 6: 导出功能

### 6.1 后端
| 序号 | 任务 | 状态 |
|------|------|------|
| 6.1.1 | Excel 导出（Apache POI） | ✅ |
| 6.1.2 | PDF 导出 | ✅ |
| 6.1.3 | 图片导出 | ✅ |

### 6.2 前端
| 序号 | 任务 | 状态 |
|------|------|------|
| 6.2.1 | 导出按钮和下拉菜单 | ✅ |
| 6.2.2 | 下载处理 | ✅ |

---

## 启动命令

```bash
# 后端
cd /Users/huangyiwei/Java/only-report/backend
./mvnw spring-boot:run

# 前端
cd /Users/huangyiwei/Java/only-report/frontend
npm run dev
```

---

## 访问地址

- **前端**：`http://localhost:5173`
- **后端API**：`http://localhost:8080/api`
