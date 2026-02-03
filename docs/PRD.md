# only-report 报表系统 - PRD

## 1. 项目概述

### 1.1 产品定位
企业级可视化报表系统，支持拖拽式图表设计，多格式导出（PDF/Excel/图片）。

### 1.2 技术栈
- **后端**：Java 17 + Spring Boot 3.x + MyBatis-Plus + MySQL 8.0
- **前端**：Vue 3 + Element Plus + ECharts
- **部署**：Docker

---

## 2. 核心功能

### 2.1 用户认证与授权
- [ ] 用户注册/登录（JWT认证）
- [ ] 角色权限管理（管理员/普通用户）
- [ ] 菜单权限控制

### 2.2 数据源管理
- [ ] 数据源配置（MySQL、PostgreSQL、API）
- [ ] 数据源测试连接
- [ ] 数据源启停管理

### 2.3 报表设计器（核心）
- [ ] 拖拽式组件面板
- [ ] 图表类型：折线图、柱状图、饼图、雷达图、散点图
- [ ] 数据绑定（SQL配置/API映射）
- [ ] 样式自定义（颜色、字体、标题）
- [ ] 实时预览
- [ ] 报表模板保存/加载

### 2.4 报表展示
- [ ] 报表列表管理
- [ ] 报表详情页展示
- [ ] 交互式图表（缩放、筛选）

### 2.5 报表导出
- [ ] 导出 PDF
- [ ] 导出 Excel
- [ ] 导出 PNG/JPG 图片
- [ ] 批量导出

### 2.6 定时任务（可选V2）
- [ ] 定时生成报表
- [ ] 邮件推送报表

---

## 3. 数据库设计

### 3.1 核心表结构
- `sys_user` - 用户表
- `sys_role` - 角色表
- `sys_permission` - 权限表
- `report_datasource` - 数据源配置
- `report_template` - 报表模板
- `report_chart` - 图表配置
- `report_export_log` - 导出日志

---

## 4. API 接口设计

### 4.1 认证模块
- `POST /api/auth/login` - 登录
- `POST /api/auth/logout` - 登出
- `GET /api/auth/profile` - 用户信息

### 4.2 数据源模块
- `POST /api/datasource` - 新增数据源
- `GET /api/datasource` - 数据源列表
- `GET /api/datasource/{id}` - 数据源详情
- `PUT /api/datasource/{id}` - 更新数据源
- `DELETE /api/datasource/{id}` - 删除数据源
- `POST /api/datasource/{id}/test` - 测试连接

### 4.3 报表模板模块
- `POST /api/report` - 创建报表
- `GET /api/report` - 报表列表
- `GET /api/report/{id}` - 报表详情
- `PUT /api/report/{id}` - 更新报表
- `DELETE /api/report/{id}` - 删除报表

### 4.4 图表模块
- `POST /api/report/{id}/chart` - 新增图表
- `PUT /api/report/{id}/chart/{chartId}` - 更新图表
- `DELETE /api/report/{id}/chart/{chartId}` - 删除图表

### 4.5 导出模块
- `POST /api/report/{id}/export/pdf` - 导出PDF
- `POST /api/report/{id}/export/excel` - 导出Excel
- `POST /api/report/{id}/export/image` - 导出图片

---

## 5. 前端页面规划

```
src/views/
├── login/                    # 登录页
├── layout/                   # 布局组件
│   └── index.vue
├── dashboard/                # 首页仪表盘
├── report/                   # 报表管理
│   ├── list.vue              # 报表列表
│   ├── designer.vue          # 报表设计器（核心）
│   └── preview.vue           # 报表预览
├── datasource/               # 数据源管理
│   └── index.vue
└── system/                   # 系统管理
    ├── user.vue
    └── role.vue
```

---

## 6. 开发计划

### Phase 1: 基础框架
- [ ] Spring Boot 项目初始化
- [ ] 数据库配置 & MyBatis-Plus 集成
- [ ] 统一响应封装 & 全局异常处理
- [ ] JWT 认证 + Spring Security
- [ ] Vue3 + Element Plus 脚手架

### Phase 2: 后端核心
- [ ] 用户认证模块
- [ ] 数据源管理模块
- [ ] 报表模板 CRUD

### Phase 3: 前端核心
- [ ] 登录页 + 用户模块
- [ ] 数据源管理页面
- [ ] 报表列表页面

### Phase 4: 报表设计器（核心）
- [ ] 拖拽组件面板
- [ ] ECharts 图表封装
- [ ] 图表配置面板
- [ ] 数据绑定 SQL 编辑器

### Phase 5: 导出功能
- [ ] Excel 导出
- [ ] PDF 导出
- [ ] 图片导出

### Phase 6: 测试 & 优化
- [ ] 接口测试
- [ ] 性能优化
- [ ] 文档完善

---

## 7. 项目路径

```
PROJECT_ROOT: /Users/huangyiwei/Java/only-report
├── backend/                  # Spring Boot 后端
├── frontend/                 # Vue 前端
└── docs/                     # 文档目录
```
