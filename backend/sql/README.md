# Only-Report 数据库初始化

## 方式一：命令行执行

```bash
cd /Users/huangyiwei/Java/only-report/backend

# 如果已安装 MySQL 客户端
mysql -u root -proot < sql/init.sql

# 或者使用 Docker
docker run --rm -i mysql:8 mysql -u root -proot < sql/init.sql
```

## 方式二：图形化工具

1. 打开 MySQL 客户端（如 DBeaver、Navicat）
2.：`only_report`
3. 导入 创建数据库 `sql/init.sql` 文件

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| test | test123 | 普通用户 |

## 数据库配置

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/only_report
    username: root
    password: root
```
