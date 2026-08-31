@echo off
REM ============================================
REM Script لتجميع وتشغيل البرنامج
REM ============================================

set ANTLR_JAR=C:\antlr\lib\antlr-4.13.2-complete.jar

REM التحقق من وجود مكتبة ANTLR
if not exist "%ANTLR_JAR%" (
    echo [خطأ] المكتبة غير موجودة في: %ANTLR_JAR%
    echo يرجى تحديث المسار في الملف
    pause
    exit /b 1
)

REM إنشاء مجلد out إذا لم يكن موجوداً
if not exist "out" mkdir out

echo ========================================
echo   جاري تجميع المشروع...
echo ========================================
echo.

REM تجميع ملفات AST و Symbol
echo [1/4] جاري تجميع ملفات AST و Symbol...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src" -d out src\ast\*.java src\symbol\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع ملفات AST و Symbol
    pause
    exit /b 1
)

REM تجميع ملفات Visitor
echo [2/4] جاري تجميع ملفات Visitor...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\visitor\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع ملفات Visitor
    pause
    exit /b 1
)

REM تجميع الملفات المولدة من ANTLR
echo [3/4] جاري تجميع الملفات المولدة من ANTLR...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out gen\antlr\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع الملفات المولدة
    pause
    exit /b 1
)

REM تجميع Main
echo [4/4] جاري تجميع Main...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\Main.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع الملفات
    pause
    exit /b 1
)

echo.
echo ========================================
echo   التجميع نجح بنجاح!
echo ========================================
echo.

REM التحقق من وجود معامل اللغة
if "%1"=="" (
    echo استخدام: run.bat [language]
    echo.
    echo اللغات المتاحة:
    echo   python  - اختبار Python parser
    echo   jinja2  - اختبار Jinja2 parser
    echo   html    - اختبار HTML parser
    echo   css     - اختبار CSS parser
    echo   product - اختبار Product parser
    echo.
    echo مثال: run.bat python
    pause
    exit /b 1
)

echo ========================================
echo   تشغيل البرنامج - اللغة: %1
echo ========================================
echo.

java -cp "%ANTLR_JAR%;out;gen;src" Main %1

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [خطأ] فشل تشغيل البرنامج
    pause
    exit /b 1
)

echo.
pause

