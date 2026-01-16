# 项目结构说明

```
deliver01/
├── src/
│   ├── main/
│   │   ├── java/com/deliver/resumedelivery/
│   │   │   ├── entity/                    # 实体类（数据库表映射）
│   │   │   │   ├── Company.java           # 公司实体
│   │   │   │   └── Resume.java            # 简历实体
│   │   │   ├── repository/                # 数据访问层（JPA）
│   │   │   │   ├── CompanyRepository.java # 公司数据访问接口
│   │   │   │   └── ResumeRepository.java  # 简历数据访问接口
│   │   │   ├── service/                   # 业务逻辑层
│   │   │   │   ├── CompanyService.java    # 公司业务逻辑
│   │   │   │   ├── ResumeService.java     # 简历业务逻辑
│   │   │   │   └── EmailService.java      # 邮件发送服务
│   │   │   ├── controller/                # 控制器层（REST API）
│   │   │   │   ├── CompanyController.java # 公司管理API
│   │   │   │   ├── ResumeController.java  # 简历管理API
│   │   │   │   └── QRCodeController.java  # 二维码生成API
│   │   │   └── ResumeDeliveryApplication.java # 主启动类
│   │   └── resources/
│   │       ├── static/                    # 静态资源（可直接访问）
│   │       │   ├── index.html            # 简历投递页面（H5）
│   │       │   └── admin.html            # 管理后台页面
│   │       ├── application.properties    # 应用配置文件
│   │       └── schema.sql                 # 数据库初始化脚本
│   └── test/                              # 测试代码（暂未实现）
├── target/                                # 编译输出目录（自动生成）
├── pom.xml                                # Maven项目配置文件
├── README.md                              # 项目说明文档
├── QUICKSTART.md                          # 快速开始指南
└── .gitignore                             # Git忽略文件配置
```

## 核心模块说明

### 1. Entity（实体层）

**Company.java**
- 对应数据库 `company` 表
- 包含公司基本信息：名称、邮箱、描述等
- 使用JPA注解进行ORM映射

**Resume.java**
- 对应数据库 `resume` 表
- 包含简历信息：求职者信息、文件路径等
- 与Company表通过外键关联

### 2. Repository（数据访问层）

**CompanyRepository**
- 继承 `JpaRepository<Company, Long>`
- 提供公司数据的CRUD操作
- 自定义查询方法：`findByEmail()`

**ResumeRepository**
- 继承 `JpaRepository<Resume, Long>`
- 提供简历数据的CRUD操作
- 自定义查询方法：`findByCompanyIdOrderByCreatedAtDesc()`

### 3. Service（业务逻辑层）

**CompanyService**
- 公司管理业务逻辑
- 提供增删改查功能
- 处理公司相关业务规则

**ResumeService**
- 简历提交业务逻辑
- 文件上传处理
- 调用邮件服务发送简历
- 简历查询功能

**EmailService**
- 邮件发送核心服务
- 使用JavaMail发送HTML格式邮件
- 支持附件上传
- 生成精美的邮件模板

### 4. Controller（控制器层）

**CompanyController**
- RESTful API：`/api/companies`
- 支持GET、POST、PUT、DELETE操作
- 返回JSON格式数据

**ResumeController**
- RESTful API：`/api/resumes`
- 简历提交接口：`POST /api/resumes/submit`
- 支持文件上传（MultipartFile）
- 简历查询接口

**QRCodeController**
- 二维码生成接口：`/qrcode/generate`
- 使用ZXing库生成二维码
- 支持自定义尺寸
- 可生成通用或专属二维码

### 5. 前端页面

**index.html**
- 移动端H5简历投递页面
- 响应式设计，适配各种屏幕
- 支持文件拖拽上传
- 实时表单验证
- 美观的UI设计

**admin.html**
- 简历管理后台
- 统计数据展示
- 简历列表查看
- 公司管理
- 二维码生成入口

### 6. 配置文件

**application.properties**
- 数据库连接配置
- 邮件服务配置
- 文件上传配置
- 服务器端口配置
- JPA/Hibernate配置

**schema.sql**
- 数据库初始化脚本
- 创建数据库和表结构
- 插入示例公司数据

## 数据流程

### 简历提交流程

```
用户扫码 → 打开H5页面 → 填写表单 → 上传简历文件
    ↓
提交到后端API (POST /api/resumes/submit)
    ↓
ResumeService处理：
  1. 验证公司是否存在
  2. 保存文件到服务器
  3. 保存简历信息到数据库
  4. 调用EmailService发送邮件
    ↓
EmailService发送邮件：
  1. 查询公司邮箱信息
  2. 生成HTML邮件内容
  3. 添加简历附件
  4. 发送邮件
    ↓
返回成功响应 → 显示提交成功页面
```

### 二维码生成流程

```
访问 /qrcode/generate
    ↓
QRCodeController处理：
  1. 获取参数（companyId、width、height）
  2. 生成目标URL（带或不带companyId）
  3. 使用ZXing生成二维码图片
  4. 返回PNG格式图片
    ↓
用户保存或打印二维码
```

## 技术栈详解

### 后端技术

- **Spring Boot 3.2.0**：快速开发框架
- **Spring Data JPA**：ORM框架，简化数据库操作
- **Spring Web**：提供RESTful API支持
- **Spring Mail**：邮件发送功能
- **MySQL Connector**：MySQL数据库驱动
- **Lombok**：简化Java代码
- **ZXing**：二维码生成库

### 前端技术

- **HTML5**：页面结构
- **CSS3**：样式设计（渐变、动画、响应式）
- **JavaScript (ES6+)**：交互逻辑
- **Fetch API**：HTTP请求
- **原生DOM操作**：无需额外框架

### 数据库

- **MySQL 8.0+**：关系型数据库
- **InnoDB引擎**：支持事务和外键
- **UTF-8编码**：支持中文

## 扩展点

### 1. 添加新的简历字段

在 `Resume.java` 中添加字段：
```java
@Column(length = 100)
private String newField;
```

在前端 `index.html` 中添加表单控件。

### 2. 自定义邮件模板

修改 `EmailService.java` 中的 `buildEmailContent()` 方法。

### 3. 添加文件类型限制

在 `ResumeService.java` 的 `submitResume()` 方法中添加验证逻辑。

### 4. 添加用户认证

集成Spring Security，添加登录功能。

### 5. 添加数据统计

在 `admin.html` 中添加图表展示（使用ECharts等）。

### 6. 云存储集成

替换本地文件存储为阿里云OSS或AWS S3。

## 性能优化建议

1. **数据库优化**
   - 为常用查询字段添加索引
   - 使用连接池（HikariCP）
   - 考虑读写分离

2. **缓存优化**
   - 使用Redis缓存公司列表
   - 缓存热点数据

3. **文件存储优化**
   - 使用CDN加速文件访问
   - 实现文件压缩

4. **邮件发送优化**
   - 使用消息队列异步发送
   - 添加发送失败重试机制

5. **前端优化**
   - 图片懒加载
   - 代码压缩
   - 使用CDN

## 安全建议

1. **输入验证**
   - 严格验证用户输入
   - 防止SQL注入、XSS攻击

2. **文件上传安全**
   - 限制文件类型和大小
   - 扫描病毒
   - 隔离存储

3. **API安全**
   - 添加认证和授权
   - 使用HTTPS
   - 限流防刷

4. **数据安全**
   - 敏感信息加密
   - 定期备份
   - 访问日志记录
