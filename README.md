# 禧联云 · 婚礼企划与资源协同云平台

Java EE 课程大作业：一个面向新人、婚礼策划师、商家和管理员的婚礼资源协同平台。

## 技术栈

- 后端：Spring + SpringMVC + MyBatis（SSM），Maven 管理依赖
- 数据库：MySQL 8
- 前端：原生 HTML / CSS / JavaScript
- 部署：Tomcat

## 目录结构

```
backend/    后端工程（pom.xml + src/main/java + src/main/resources）
database/   db_setup.sql，建库建表 + 演示数据（可重复执行）
frontend/   前端页面，入口 login.html
```

## 本地运行

1. 安装 MySQL 8，执行 `database/db_setup.sql`（会重建 `hq` 库）。
2. 打开 `backend/src/main/resources/spring.xml`，把 `YOUR_MYSQL_PASSWORD` 改成你自己的 MySQL 密码。
3. 用 IDEA 打开 `backend/`，Maven 打包后部署到 Tomcat。
4. 浏览器打开 `frontend/login.html`，确保 `js/config.js` 里的接口地址指向你的 Tomcat（默认 `http://localhost:8080/HQ`）。
5. 演示账号：`admin / 123456`（管理员）、`planner / 123456`（策划师）、`xiaomei / 123456`（新人）、`meilian / 123456`（商家）。

## 功能

三类角色权限、入驻申请审核、商家档期冲突检测、预算与支出管理、预约与日程、评价与公告、操作日志。

## 公开仓库说明

为保护隐私，上传时已剔除：带姓名学号的课程报告（.doc/.docx）、答辩材料、微信图片、以及打包 zip。数据库脚本中的手机号均为演示用假号。
