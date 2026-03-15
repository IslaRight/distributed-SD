# 商品库存与秒杀系统

基于 Spring Boot + MyBatis + MySQL 的商品库存与秒杀系统，当前实现用户服务（注册、登录）。

## 文档

- [系统设计文档](docs/系统设计文档.md)：系统架构、服务拆分、RESTful API、数据库 ER 图、技术栈选型

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.x

## 快速开始

### 1. 创建数据库与表

```bash
mysql -u root -p < sql/schema.sql
```

或在 MySQL 客户端中执行 `sql/schema.sql` 中的语句。

### 2. 修改数据库连接

编辑 `src/main/resources/application.yml`，按需修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/inventory_seckill?...
    username: root
    password: 你的密码
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

应用默认端口：`8080`。

### 4. 接口示例

**用户注册**

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"zhangsan\",\"password\":\"123456\",\"phone\":\"13800138000\",\"email\":\"zhangsan@example.com\"}"
```

**用户登录**

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"zhangsan\",\"password\":\"123456\"}"
```

**获取用户信息**

```bash
curl http://localhost:8080/api/users/1
```

## 项目结构

```
src/main/java/com/example/inventory/
├── InventorySeckillApplication.java   # 启动类
├── common/Result.java                 # 统一响应
├── controller/UserController.java     # 用户 API
├── dto/user/                          # 用户相关 DTO
├── entity/User.java                   # 用户实体
├── exception/GlobalExceptionHandler.java
├── mapper/UserMapper.java
├── service/UserService.java
├── service/impl/UserServiceImpl.java
└── util/PasswordUtil.java
```

## 技术栈

- Java 17
- Spring Boot 3.2
- MyBatis 3.0
- MySQL 8
- Lombok、Jakarta Validation
