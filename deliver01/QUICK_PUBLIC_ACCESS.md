# 快速开始 - 公网访问

## 🚀 5分钟快速测试（使用 ngrok）

### 第一步：下载 ngrok

1. 访问：https://ngrok.com/download
2. 下载 Windows 版本（amd64）
3. 解压到任意目录

### 第二步：启动项目

在 IDEA 中：
1. 找到 `src/main/java/com/deliver/resumedelivery/ResumeDeliveryApplication.java`
2. 右键点击，选择 **"Run 'ResumeDeliveryApplication.main()'"**
3. 等待项目启动成功

### 第三步：启动内网穿透

**方式一：使用启动脚本（推荐）**

1. 将下载的 `ngrok.exe` 放到项目根目录（`d:\ProgramData\IdeaProjects\deliver01\`）
2. 双击运行 `start-ngrok.bat`
3. 等待 3-5 秒

**方式二：手动启动**

在 PowerShell 中运行：

```powershell
cd ngrok所在目录
.\ngrok.exe http 8082
```

### 第四步：获取公网地址

ngrok 启动后，会显示类似以下信息：

```
Forwarding  https://abc123-def4-5678-90ab.ngrok-free.app -> http://localhost:8082
```

复制 `https://abc123-def4-5678-90ab.ngrok-free.app` 这个地址。

### 第五步：生成二维码

在浏览器中访问：

```
https://abc123-def4-5678-90ab.ngrok-free.app/qrcode/generate
```

保存或打印这个二维码。

### 第六步：微信扫码测试

1. 打开微信
2. 点击右上角 "+" → "扫一扫"
3. 扫描二维码
4. 填写简历并提交
5. 检查邮箱是否收到邮件

---

## 📱 测试检查清单

### 基础功能
- [ ] 项目成功启动（看到 "Started ResumeDeliveryApplication" 日志）
- [ ] ngrok 成功启动（看到 "Forwarding" 信息）
- [ ] 能访问公网地址（浏览器打开正常）
- [ ] 二维码能正常生成
- [ ] 微信能扫码打开页面
- [ ] 页面显示正常（无错位、无样式问题）
- [ ] 能选择公司
- [ ] 能填写表单
- [ ] 能上传文件
- [ ] 提交后显示成功页面
- [ ] 邮箱收到邮件
- [ ] 邮件附件正常

### 移动端体验
- [ ] 微信中页面全屏显示
- [ ] 输入框字体大小合适（16px）
- [ ] 下拉框可以正常选择
- [ ] 文件上传区域可以点击
- [ ] 提交按钮可以正常点击
- [ ] 加载动画正常显示
- [ ] 成功页面正常显示

---

## 🌐 生产环境部署（云服务器）

### 推荐配置

- **服务器**：1核2G内存起
- **带宽**：2Mbps起
- **域名**：购买独立域名（可选）
- **SSL**：使用 Let's Encrypt 免费证书

### 部署步骤

详细部署步骤请查看：[DEPLOYMENT.md](file:///d:/ProgramData/IdeaProjects/deliver01/DEPLOYMENT.md)

---

## 🔧 常见问题

### 1. ngrok 启动失败

**问题**：`ngrok.exe` 不是内部或外部命令

**解决**：
- 确保下载的是 Windows 版本
- 确保文件名是 `ngrok.exe`
- 使用管理员权限运行

### 2. 公网地址无法访问

**问题**：浏览器显示 "无法访问此网站"

**解决**：
- 检查 ngrok 是否正在运行
- 检查项目是否启动（端口 8082）
- 检查防火墙是否阻止连接
- 尝试刷新 ngrok 获取新地址

### 3. 微信扫码后页面异常

**问题**：页面显示错位、样式混乱

**解决**：
- 确保项目已启动
- 清除微信缓存
- 尝试使用其他浏览器扫码（如支付宝、浏览器）

### 4. 邮件未收到

**问题**：提交成功但邮箱未收到邮件

**解决**：
- 检查垃圾邮件文件夹
- 检查邮箱配置是否正确
- 查看控制台日志是否有错误
- 确认公司邮箱地址正确

### 5. 文件上传失败

**问题**：上传文件时提示错误

**解决**：
- 检查文件大小（不超过 10MB）
- 检查文件格式（PDF、Word）
- 检查上传目录是否存在
- 检查目录权限

---

## 📞 技术支持

如遇到问题，请检查：

1. **项目日志**：IDEA 控制台输出
2. **ngrok 日志**：ngrok 窗口显示的信息
3. **部署文档**：[DEPLOYMENT.md](file:///d:/ProgramData/IdeaProjects/deliver01/DEPLOYMENT.md)
4. **项目文档**：[README.md](file:///d:/ProgramData/IdeaProjects/deliver01/README.md)

---

## 🎉 开始使用

现在您已经准备好了：

1. ✅ 项目代码已完成
2. ✅ 数据库已配置
3. ✅ 邮件服务已配置
4. ✅ 内网穿透工具已准备

**立即开始测试吧！**

---

## 📝 文件说明

- `start-ngrok.bat` - ngrok 启动脚本
- `DEPLOYMENT.md` - 完整部署文档
- `README.md` - 项目说明文档
- `QUICKSTART.md` - 快速开始指南
- `PROJECT_STRUCTURE.md` - 项目结构说明
