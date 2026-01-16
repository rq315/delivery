@echo off
chcp 65001 > nul
echo ========================================
echo   简历投递系统 - 公网访问启动
echo ========================================
echo.
echo 正在启动 ngrok 内网穿透...
echo.

REM 检查 ngrok 是否存在
if not exist "ngrok.exe" (
    echo [错误] 未找到 ngrok.exe
    echo.
    echo 请按以下步骤操作：
    echo 1. 访问 https://ngrok.com/download
    echo 2. 下载适合 Windows 的版本
    echo 3. 解压到当前目录
    echo 4. 将 ngrok.exe 放到本脚本同一目录
    echo.
    pause
    exit /b 1
)

echo [信息] 找到 ngrok.exe
echo [信息] 正在启动内网穿透，端口 8082...
echo.

REM 启动 ngrok
start /B ngrok.exe http 8082

echo.
echo ========================================
echo   ngrok 已启动
echo ========================================
echo.
echo 请等待 3-5 秒，ngrok 正在建立隧道...
timeout /t 5 > nul

echo.
echo [重要] 请查看 ngrok 窗口，找到公网地址
echo.
echo 公网地址格式类似：
echo   https://xxxx-xx-xx-xx-xx.ngrok-free.app
echo.
echo 复制上面的公网地址，然后访问：
echo   https://xxxx-xx-xx-xx-xx.ngrok-free.app/qrcode/generate
echo.
echo ========================================
echo   使用说明
echo ========================================
echo.
echo 1. 使用微信扫描生成的二维码
echo 2. 填写简历并提交
echo 3. 简历将自动发送到所选公司邮箱
echo.
echo 注意事项：
echo - ngrok 窗口不要关闭
echo - 每次重启后公网地址会变化
echo - 免费版 ngrok 地址每小时会变化
echo.
echo ========================================
echo.
pause
