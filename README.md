# 图书馆座位管理系统

基于 Java 17、Maven、Spring Boot、Spring Data JPA、MySQL、Thymeleaf 的 Web 端图书馆座位管理系统。
#已将版本修改为Java 26,Thymeleaf改为Vue.js和Element UI
## 功能

- 登录/退出
- 管理员与学生角色区分
- 用户管理：管理员新增管理员或学生账号
- 座位总览与状态统计
- 按楼层、区域、状态筛选座位
- 学生预约座位，系统自动绑定当前登录学生
- 预约签到
- 取消预约
- 使用结束退座
- 后台座位新增与状态维护

## 运行准备

1. 创建 MySQL 数据库：

```sql
CREATE DATABASE library_seat_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改 `src/main/resources/application.properties` 中的数据库账号密码。

3. 启动项目：

```bash
mvn spring-boot:run
```

4. 浏览器访问：

```text
http://localhost:8080
```

首次启动会自动初始化一批座位数据和两个默认账号。

## 默认账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | admin123 |
| 学生 | student | 123456 |

## 环境变量建议

```text
JAVA_HOME=D:\JDK
MAVEN_HOME=D:\Maven
Path=%JAVA_HOME%\bin;%MAVEN_HOME%\bin
```

如果刚配置完环境变量，已经打开的终端或 Codex 会话可能读不到最新 PATH，重新打开终端即可。
