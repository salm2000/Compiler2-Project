@echo off
REM ============================================
REM Script شامل لاختبار الملفات
REM ============================================

set ANTLR_JAR=C:\antlr\lib\antlr-4.13.2-complete.jar

REM التحقق من وجود مكتبة ANTLR
if not exist "%ANTLR_JAR%" (
    echo [خطأ] المكتبة غير موجودة في: %ANTLR_JAR%
    pause
    exit /b 1
)

if "%1"=="" (
    echo استخدام: test_file.bat [نوع_الملف] [اسم_الملف]
    echo.
    echo أنواع الملفات المدعومة:
    echo   html  - ملفات HTML
    echo   css   - ملفات CSS
    echo.
    echo أمثلة:
    echo   test_file.bat html test.html
    echo   test_file.bat css test.css
    pause
    exit /b 1
)

if "%2"=="" (
    echo خطأ: يجب تحديد اسم الملف
    echo.
    echo استخدام: test_file.bat [نوع_الملف] [اسم_الملف]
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
echo   فحص ملف %1: %2
echo ========================================
echo.

java -cp "%ANTLR_JAR%;out;gen;src" Main %1 %2

echo.
pause

