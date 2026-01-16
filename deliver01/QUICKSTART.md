# 快速开始指南

## 第一步：配置数据库

1. 确保已安装 MySQL 8.0+
2. 创建数据库并执行初始化脚本：

```bash
mysql -u root -p
```

在MySQL命令行中执行：

```sql
source d:/ProgramData/IdeaProjects/deliver01/src/main/resources/schema.sql
```

或者直接执行：

```bash
mysql -u root -p < d:/ProgramData/IdeaProjects/deliver01/src/main/resources/schema.sql
```

## 第二步：配置邮件服务

### 使用QQ邮箱（推荐）

1. 登录QQ邮箱网页版
2. 点击"设置" → "账户"
3. 找到"POP3/IMAP/SMTP/Exchange/CardDAV/CalDAV服务"
4. 开启"POP3/SMTP服务"或"IMAP/SMTP服务"
5. 按提示发送短信验证
6. 复制生成的"授权码"

### 修改配置文件

编辑 `src/main/resources/application.properties`：

```properties
# 数据库配置（修改为你的MySQL密码）
spring.datasource.password=your_mysql_password

# 邮件配置（修改为你的QQ邮箱和授权码）
spring.mail.username=your_qq_email@qq.com
spring.mail.password=your_qq_authorization_code

# 文件上传路径（确保目录存在且有写入权限）
file.upload.path=D:/resume-uploads/
```

创建上传目录：

```bash
mkdir D:\resume-uploads
```

## 第三步：启动项目

### 方式一：使用Maven命令

```bash
cd d:\ProgramData\IdeaProjects\deliver01
mvn clean install
mvn spring-boot:run
```

### 方式二：使用IDE

1. 在IDE中打开项目
2. 找到 `ResumeDeliveryApplication.java`
3. 右键点击，选择"Run"或"Debug"

## 第四步：访问应用

启动成功后，访问以下地址：

- **简历投递页面**：http://localhost:8080/
- **管理后台**：http://localhost:8080/admin.html
- **生成二维码**：http://localhost:8080/qrcode/generate

## 第五步：生成二维码

### 生成通用二维码

访问：http://localhost:8080/qrcode/generate

这个二维码指向通用简历投递页面，用户扫码后需要手动选择公司。

### 生成公司专属二维码

1. 访问管理后台：http://localhost:8080/admin.html
2. 在公司列表中找到目标公司
3. 点击"生成二维码"按钮
4. 保存二维码图片

这个二维码直接指向该公司的投递页面，用户扫码后无需选择公司。

## 第六步：测试投递

1. 使用手机扫描生成的二维码
2. 填写简历信息
3. 上传简历文件（PDF或Word格式）
4. 点击"提交简历"
5. 检查公司邮箱是否收到邮件

## 常见问题

### 1. 启动失败：数据库连接错误

**问题**：`Communications link failure`

**解决**：
- 检查MySQL是否启动
- 确认数据库名称、用户名、密码是否正确
- 检查MySQL端口（默认3306）是否开放

### 2. 邮件发送失败

**问题**：`AuthenticationFailedException`

**解决**：
- 确认QQ邮箱已开启SMTP服务
- 检查授权码是否正确（不是QQ密码）
- 确认SMTP服务器地址和端口配置正确

### 3. 文件上传失败

**问题**：`FileNotFoundException`

**解决**：
- 确认上传目录已创建
- 检查目录是否有写入权限
- 确认配置文件中的路径格式正确

### 4. 二维码无法访问

**问题**：二维码扫描后无法打开页面

**解决**：
- 确认应用已启动
- 检查服务器端口配置
- 如果在局域网内使用，确保手机和电脑在同一网络
- 如果需要外网访问，需要配置端口转发或使用内网穿透工具

## 生产环境部署

### 1. 修改配置

```properties
# 修改为生产数据库
spring.datasource.url=jdbc:mysql://your-production-host:3306/resume_delivery
spring.datasource.username=production_user
spring.datasource.password=production_password

# 修改为生产邮件配置
spring.mail.username=production-email@example.com
spring.mail.password=production-password

# 修改文件上传路径
file.upload.path=/var/www/resume-uploads/

# 修改服务器端口（可选）
server.port=80
```

### 2. 打包项目

```bash
mvn clean package
```

生成的jar文件位于：`target/resume-delivery-1.0.0.jar`

### 3. 运行jar文件

```bash
java -jar target/resume-delivery-1.0.0.jar
```

### 4. 配置Nginx反向代理（可选）

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    location /resume-uploads/ {
        alias /var/www/resume-uploads/;
    }
}
```

## 技术支持

如遇到问题，请检查：
1. 日志输出：`logs/spring.log`
2. 数据库连接状态
3. 邮件服务配置
4. 文件系统权限

## 下一步优化建议

1. 添加用户认证和权限管理
2. 实现简历模板功能
3. 添加数据统计和报表
4. 支持批量导入公司信息
5. 添加邮件发送队列和重试机制
6. 实现简历文件云存储（OSS/S3）
7. 添加短信通知功能
8. 实现简历自动筛选和分类
