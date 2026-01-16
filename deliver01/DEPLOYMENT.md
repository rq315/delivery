# 公网访问配置指南

## 方案一：使用内网穿透工具（快速测试）

### 1. 使用 ngrok（推荐）

ngrok 是一个快速的内网穿透工具，适合快速测试。

#### 安装 ngrok

1. 访问 https://ngrok.com/download
2. 下载适合您系统的版本（Windows/Mac/Linux）
3. 解压到任意目录

#### 使用 ngrok

在 PowerShell 中运行：

```powershell
cd ngrok所在目录
.\ngrok.exe http 8084
```

#### 获取公网地址

运行后会显示：

```
Forwarding  https://xxxx-xx-xx-xx-xx.ngrok-free.app -> http://localhost:8084
```

复制 `https://xxxx-xx-xx-xx-xx.ngrok-free.app` 这个地址。

#### 生成二维码

访问：`https://xxxx-xx-xx-xx-xx.ngrok-free.app/qrcode/generate`

保存或打印这个二维码。

### 2. 使用花生壳（国内推荐）

花生壳是国内知名的内网穿透工具。

#### 注册和下载

1. 访问 https://hsk.oray.com
2. 注册账号
3. 下载花生壳客户端

#### 配置隧道

1. 登录花生壳客户端
2. 创建隧道
3. 配置：
   - 隧道类型：HTTP
   - 本地端口：8084
   - 域名：选择免费域名或使用自己的域名

#### 获取公网地址

配置成功后，会获得类似：`https://yourname.hsk.oray.net` 的地址。

---

## 方案二：使用云服务器（生产环境推荐）

### 1. 购买云服务器

推荐云服务商：
- 阿里云：https://www.aliyun.com
- 腾讯云：https://cloud.tencent.com
- 华为云：https://www.huaweicloud.com
- 百度云：https://cloud.baidu.com

### 2. 配置服务器

#### 安装 Java 环境

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# CentOS/RHEL
sudo yum install java-17-openjdk
```

#### 安装 MySQL

```bash
# Ubuntu/Debian
sudo apt install mysql-server

# CentOS/RHEL
sudo yum install mysql-server
```

#### 创建数据库

```bash
mysql -u root -p
```

执行 `src/main/resources/schema.sql` 中的SQL语句。

### 3. 部署应用

#### 打包项目

在本地 IDEA 中：

1. 右键点击 `pom.xml`
2. 选择 **"Maven" → "Lifecycle" → "package"**
3. 等待打包完成
4. 在 `target` 目录下找到 `resume-delivery-1.0.0.jar`

#### 上传到服务器

使用 SCP 或 SFTP 工具上传：

```bash
scp target/resume-delivery-1.0.0.jar user@your-server:/opt/
```

#### 运行应用

```bash
# 后台运行
nohup java -jar /opt/resume-delivery-1.0.0.jar > app.log 2>&1 &

# 查看日志
tail -f app.log
```

### 4. 配置防火墙

```bash
# Ubuntu/Debian
sudo ufw allow 8082/tcp

# CentOS/RHEL
sudo firewall-cmd --permanent --add-port=8082/tcp
sudo firewall-cmd --reload
```

### 5. 配置域名（可选）

#### 购买域名

在阿里云、腾讯云等平台购买域名。

#### 配置 DNS 解析

在域名管理后台添加 A 记录：

```
主机记录：@
记录类型：A
记录值：服务器IP地址
TTL：600
```

#### 访问应用

使用域名访问：`https://yourdomain.com:8084`

---

## 方案三：使用 Nginx 反向代理（推荐）

### 1. 安装 Nginx

```bash
# Ubuntu/Debian
sudo apt install nginx

# CentOS/RHEL
sudo yum install nginx
```

### 2. 配置 Nginx

编辑配置文件：

```bash
sudo nano /etc/nginx/sites-available/resume-delivery
```

添加以下内容：

```nginx
server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;

    location / {
        proxy_pass http://localhost:8082;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /resume-uploads/ {
        alias /opt/resume-uploads/;
        expires 30d;
    }
}
```

### 3. 启用配置

```bash
sudo ln -s /etc/nginx/sites-available/resume-delivery /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### 4. 配置 SSL（HTTPS）

#### 使用 Let's Encrypt 免费证书

```bash
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com
```

### 5. 访问应用

- HTTP：`http://yourdomain.com`
- HTTPS：`https://yourdomain.com`

---

## 修改配置文件

### 1. 修改 application.properties

```properties
# 服务器配置
server.port=8082
server.address=0.0.0.0

# 数据库配置（使用服务器IP）
spring.datasource.url=jdbc:mysql://localhost:3306/resume_delivery?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# 邮件配置
spring.mail.host=smtp.qq.com
spring.mail.port=587
spring.mail.username=your-email@qq.com
spring.mail.password=your_authorization_code

# 文件上传路径（使用绝对路径）
file.upload.path=/opt/resume-uploads/
```

### 2. 创建上传目录

```bash
mkdir -p /opt/resume-uploads
chmod 755 /opt/resume-uploads
```

---

## 安全配置

### 1. 限制访问

在 `application.properties` 中添加：

```properties
# 只允许特定IP访问（可选）
server.allowed-origins=https://yourdomain.com
```

### 2. 配置防火墙规则

```bash
# 只允许特定IP访问8082端口
sudo ufw allow from 1.2.3.4 to any port 8082
```

### 3. 使用 HTTPS

强烈建议在生产环境使用 HTTPS：
- 保护数据传输安全
- 提高用户信任度
- 避免微信等平台拦截

---

## 测试公网访问

### 1. 本地测试

使用内网穿透工具（如ngrok）：
1. 运行穿透工具
2. 获取公网地址
3. 在手机浏览器中访问
4. 测试提交简历功能

### 2. 服务器测试

部署到云服务器后：
1. 确保防火墙开放端口
2. 在手机浏览器中访问公网地址
3. 测试提交简历功能
4. 检查邮件是否正常发送

---

## 常见问题

### 1. 无法访问

**原因**：
- 防火墙未开放端口
- 服务器未启动
- 域名解析未生效

**解决**：
- 检查防火墙规则
- 检查应用是否运行
- 等待DNS解析生效（最多24小时）

### 2. 邮件发送失败

**原因**：
- 邮箱配置错误
- 网络限制
- 邮件服务器限制

**解决**：
- 检查邮箱配置
- 使用企业邮箱
- 检查服务器网络

### 3. 文件上传失败

**原因**：
- 上传目录权限不足
- 磁盘空间不足
- 文件大小超限

**解决**：
- 检查目录权限
- 清理磁盘空间
- 调整文件大小限制

---

## 推荐方案

### 测试阶段：ngrok
- 快速、免费、无需配置
- 适合快速验证功能

### 生产阶段：云服务器 + Nginx + HTTPS
- 稳定、安全、可控
- 适合正式上线

---

## 快速开始

### 使用 ngrok 快速测试（5分钟）

```powershell
# 1. 下载并运行 ngrok
.\ngrok.exe http 8082

# 2. 复制公网地址
# 例如：https://abc123.ngrok-free.app

# 3. 生成二维码
# 访问：https://abc123.ngrok-free.app/qrcode/generate

# 4. 微信扫码测试
```

### 部署到云服务器（1小时）

```bash
# 1. 购买服务器（约50-100元/月）

# 2. 配置环境（Java + MySQL）

# 3. 上传jar包

# 4. 运行应用

# 5. 配置域名（可选）
```

---

## 注意事项

1. **安全性**
   - 生产环境必须使用 HTTPS
   - 不要使用默认密码
   - 定期备份数据

2. **性能**
   - 使用云服务器时选择合适配置
   - 配置CDN加速静态资源
   - 使用缓存提高响应速度

3. **监控**
   - 监控服务器状态
   - 监控应用日志
   - 监控邮件发送成功率

4. **备份**
   - 定期备份数据库
   - 定期备份简历文件
   - 保留配置文件副本
