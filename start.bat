@echo off

rem 设置Java路径（如果需要）
rem set JAVA_HOME=C:\Program Files\Java\jdk-17
rem set PATH=%JAVA_HOME%\bin;%PATH%

echo 正在启动Minecraft机器人...
echo 请确保已经在config.conf中配置了正确的服务器地址和端口
echo 按Ctrl+C停止机器人

java -jar target\xinbot-1.16.0-RELEASE.jar

pause