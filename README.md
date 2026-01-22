# 智慧医疗预约管理系统（前后端不分离微服务）

## 项目介绍
本项目基于 SpringBoot + SpringCloud 构建后端微服务，前端采用 UniApp（Vue）页面结构，提供登录、挂号、缴费、处方、报告等核心功能。网关统一入口，同时提供静态资源托管能力。

## 目录结构
- common-api：统一响应模型与错误码
- gateway-service：网关与静态资源入口
- auth-service：登录/注册/忘记密码、就诊人管理
- doctor-service：科室/医生/排班
- appointment-service：预约挂号/缴费
- emr-service：电子处方/检查检验
- consultation-service：医院信息与系统配置
- frontend：前端页面源码（UniApp 目录结构）
- medical.sql：数据库脚本

## 环境要求
- JDK 17
- Maven 3.8+
- MySQL 8.0+
- Node.js（如需编译前端）

## 数据库初始化
1. 创建数据库并导入脚本：`medical.sql`
2. 修改各服务的 `application.yml` 数据库连接

## 启动方式
按服务分别启动（建议先启动网关）：
- gateway-service：8080
- auth-service：8081
- doctor-service：8082
- appointment-service：8083
- emr-service：8084
- consultation-service：8085

示例：
- 在项目根目录执行 `mvn -pl gateway-service -am spring-boot:run`
- 按需启动其他服务

常用启动命令（Windows PowerShell）：
- 仅启动网关：`mvn -pl gateway-service -am spring-boot:run`
- 启动账号服务：`mvn -pl auth-service -am spring-boot:run`
- 启动医生服务：`mvn -pl doctor-service -am spring-boot:run`
- 启动预约服务：`mvn -pl appointment-service -am spring-boot:run`
- 启动处方/报告服务：`mvn -pl emr-service -am spring-boot:run`
- 启动医院配置服务：`mvn -pl consultation-service -am spring-boot:run`

## 测试地址
通过网关统一访问（默认）：
- 网关健康检查：`http://localhost:8080/actuator/health`
- 登录：`POST http://localhost:8080/api/auth/login`
- 注册：`POST http://localhost:8080/api/auth/register`
- 忘记密码：`POST http://localhost:8080/api/auth/forgot-password`
- 就诊人列表：`GET http://localhost:8080/api/patients?userId=1`
- 科室列表：`GET http://localhost:8080/api/departments`
- 医生列表：`GET http://localhost:8080/api/doctors?departmentId=1`
- 预约列表：`GET http://localhost:8080/api/appointments?patientId=1`
- 缴费列表：`GET http://localhost:8080/api/payments?appointmentId=1`
- 处方列表：`GET http://localhost:8080/api/prescriptions?patientId=1`
- 报告列表：`GET http://localhost:8080/api/reports?patientId=1`
- 医院信息：`GET http://localhost:8080/api/hospital`

## 核心接口说明（示例）
- 账号：`/api/auth/login`、`/api/auth/register`、`/api/auth/forgot-password`
- 就诊人：`/api/patients`
- 科室/医生：`/api/departments`、`/api/doctors`
- 预约/缴费：`/api/appointments`、`/api/payments`
- 处方/报告：`/api/prescriptions`、`/api/reports`
- 医院信息/系统配置：`/api/hospital`、`/api/configs`

## 前端页面说明
- 登录/注册/忘记密码：`frontend/pages/login/Login.uvue`
- 首页：`frontend/pages/tabbar/HomePage.uvue`
- 医院介绍：`frontend/pages/tabbar/HospitalInfor.uvue`
- 个人中心：`frontend/pages/tabbar/Me.uvue`
- 就诊人管理：`frontend/pages/patient/PatientList.uvue`、`frontend/pages/patient/PatientEdit.uvue`
- 科室选择：`frontend/pages/his/Departments.uvue`
- 医生列表：`frontend/pages/his/DoctorList.uvue`
- 预约挂号：`frontend/pages/his/Schedule.uvue`
- 门诊缴费：`frontend/pages/outpatient/OutpatientPayment.uvue`
- 预约记录：`frontend/pages/record/RecordList.uvue`
- 电子处方：`frontend/pages/pre/PrescriptionList.uvue`
- 检查检验：`frontend/pages/report/InspectionList.uvue`

## 前端样式规范
- 主色：#E6F4FF
- 辅色：#F0F9FF
- 警示色：#FFF1F0
- 卡片化布局：圆角 8px + 轻阴影
- 文字规范：标题 18-20px，正文 14px，辅助 12px
- 交互：加载骨架屏、按钮禁用态、错误提示红色文字

## 说明
前端源码位于 `frontend/`，编译后可将产物复制到 `gateway-service/src/main/resources/static/` 作为静态资源部署。当前后端通过网关统一入口访问。
