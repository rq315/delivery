# 简历自动分发系统

基于Spring Boot的H5简历投递系统，支持扫码填写简历并自动发送至企业邮箱。

## 功能特性

- 📱 H5移动端适配，任何扫码工具均可使用
- 📄 支持PDF、Word格式简历上传
- 📧 自动发送精美HTML邮件至企业邮箱
- 🏢 支持多公司管理
- 🔗 二维码生成，可针对特定公司生成专属二维码
- 📊 简历管理后台，查看所有投递记录

## 技术栈

- 后端：Spring Boot 3.2.0 + JPA + MySQL
- 前端：原生HTML + JavaScript + CSS
- 邮件：JavaMail
- 二维码：ZXing
- 文件上传：Spring Multipart

## 项目结构

```
deliver01/
├── src/main/java/com/deliver/resumedelivery/
│   ├── entity/              # 实体类
│   │   ├── Company.java
│   │   └── Resume.java
│   ├── repository/          # 数据访问层
│   │   ├── CompanyRepository.java
│   │   └── ResumeRepository.java
│   ├── service/             # 业务逻辑层
│   │   ├── CompanyService.java
│   │   ├── ResumeService.java
│   │   └── EmailService.java
│   ├── controller/          # 控制器层
│   │   ├── CompanyController.java
│   │   ├── ResumeController.java
│   │   └── QRCodeController.java
│   └── ResumeDeliveryApplication.java
├── src/main/resources/
│   ├── static/              # 静态资源
│   │   ├── index.html       # 简历投递页面
│   │   └── admin.html       # 管理后台
│   ├── application.properties
│   └── schema.sql           # 数据库初始化脚本
└── pom.xml
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 2. 数据库配置

创建MySQL数据库并执行初始化脚本：

```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 3. 修改配置文件

编辑 `src/main/resources/application.properties`：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/resume_delivery?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_password

# 邮件配置（以QQ邮箱为例）
spring.mail.host=smtp.qq.com
spring.mail.port=587
spring.mail.username=your-email@qq.com
spring.mail.password=your-authorization-code

# 文件上传路径
file.upload.path=D:/resume-uploads/
```

**获取QQ邮箱授权码：**
1. 登录QQ邮箱
2. 设置 -> 账户 -> POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV服务
3. 开启"POP3/SMTP服务"
4. 生成授权码

### 4. 启动项目

```bash
mvn spring-boot:run
```

或使用IDE运行 `ResumeDeliveryApplication.java`

### 5. 访问应用

- 简历投递页面：http://localhost:8080/
- 管理后台：http://localhost:8080/admin.html
- API文档：http://localhost:8080/api/

## API接口

### 公司管理

- `GET /api/companies` - 获取所有公司
- `GET /api/companies/{id}` - 获取指定公司
- `POST /api/companies` - 创建公司
- `PUT /api/companies/{id}` - 更新公司
- `DELETE /api/companies/{id}` - 删除公司

### 简历管理

- `POST /api/resumes/submit` - 提交简历
- `GET /api/resumes` - 获取所有简历
- `GET /api/resumes/{id}` - 获取指定简历
- `GET /api/resumes/company/{companyId}` - 获取指定公司的简历

### 二维码生成

- `GET /qrcode/generate` - 生成二维码
  - 参数：`companyId`（可选，指定公司ID）
  - 参数：`width`（可选，默认300）
  - 参数：`height`（可选，默认300）

## 使用流程

### 方式一：通用二维码

1. 访问管理后台 http://localhost:8080/admin.html
2. 点击"生成二维码"获取通用二维码
3. 打印或分享二维码
4. 用户扫码后选择公司并填写简历
5. 提交后自动发送至对应公司邮箱

### 方式二：专属二维码

1. 访问管理后台 http://localhost:8080/admin.html
2. 在公司列表中点击"生成二维码"
3. 获取该公司的专属二维码
4. 用户扫码后直接投递至该公司
5. 提交后自动发送至该公司邮箱

## 数据库表结构

### company（公司表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 公司名称 |
| email | VARCHAR(100) | 公司邮箱 |
| description | VARCHAR(500) | 公司描述 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### resume（简历表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| company_id | BIGINT | 公司ID |
| name | VARCHAR(50) | 求职者姓名 |
| phone | VARCHAR(20) | 联系电话 |
| email | VARCHAR(100) | 求职者邮箱 |
| position | VARCHAR(100) | 应聘职位 |
| education | VARCHAR(50) | 学历 |
| experience | VARCHAR(500) | 工作经历 |
| skills | VARCHAR(500) | 技能特长 |
| file_path | VARCHAR(255) | 简历文件路径 |
| file_name | VARCHAR(255) | 简历文件名 |
| file_size | BIGINT | 文件大小 |
| created_at | DATETIME | 创建时间 |

## 邮件模板

系统自动发送的HTML邮件包含以下内容：

- 求职者基本信息（姓名、电话、邮箱）
- 应聘职位和学历
- 工作经历和技能特长
- 简历附件
- 投递时间

## 部署说明

### 生产环境配置

1. 修改 `application.properties` 中的数据库和邮件配置
2. 修改 `file.upload.path` 为生产环境路径
3. 配置反向代理（Nginx）和HTTPS
4. 设置防火墙规则，开放必要端口

### Docker部署

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/resume-delivery-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 注意事项

1. 确保文件上传目录有写入权限
2. 邮箱需要开启SMTP服务并获取授权码
3. 建议使用HTTPS保护数据传输
4. 定期备份简历文件和数据库
5. 文件大小限制默认为10MB，可在配置文件中修改

## 许可证

MIT License
