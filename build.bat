@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo Сборка Pink Selector для Minecraft 1.21.11 Fabric...
where gradle >nul 2>nul
if errorlevel 1 (
  echo ОШИБКА: Gradle не найден.
  echo Установи Gradle 8.14.3 или новее и добавь его в PATH.
  echo Затем запусти build.bat снова.
  pause
  exit /b 1
)
gradle build
if errorlevel 1 (
  echo Сборка завершилась с ошибкой. Проверь сообщения выше.
  pause
  exit /b 1
)
echo.
echo ГОТОВО! Файл мода находится в build\libs\pinkselector-1.0.0.jar
pause
