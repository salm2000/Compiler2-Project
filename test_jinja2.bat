@echo off
REM ============================================
REM Script لاختبار ملفات Jinja2
REM ============================================

set ANTLR_JAR=C:\antlr\lib\antlr-4.13.2-complete.jar

REM التحقق من وجود مكتبة ANTLR
if not exist "%ANTLR_JAR%" (
    echo [خطأ] المكتبة غير موجودة في: %ANTLR_JAR%
    pause
    exit /b 1
)

if "%1"=="" (
    echo استخدام: test_jinja2.bat [ملف_jinja2]
    echo   أو في PowerShell: .\test_jinja2.ps1 [ملف_jinja2]
    echo.
    echo مثال: test_jinja2.bat test_jinja2.j2
    echo مثال: .\test_jinja2.ps1 test_jinja2.j2
    pause
    exit /b 1
)

REM إنشاء مجلد out إذا لم يكن موجوداً
if not exist "out" mkdir out

REM تجميع المشروع قبل التشغيل
echo ========================================
echo   جاري تجميع المشروع...
echo ========================================
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src" -d out src\ast\*.java src\symbol\*.java
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\visitor\*.java
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out gen\antlr\*.java src\Main.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل التجميع
    pause
    exit /b 1
)

echo.
echo ========================================
echo   فحص ملف Jinja2: %1
echo ========================================
echo.

java -cp "%ANTLR_JAR%;out;gen;src" Main jinja2 %1

echo.
pause

