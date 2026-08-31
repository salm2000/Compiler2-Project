@echo off
REM ============================================
REM Script لتجميع وتشغيل المشروع يدوياً
REM ============================================

echo ========================================
echo   تجميع وتشغيل مشروع Compiler
echo ========================================
echo.

REM تحديد مسار مكتبة ANTLR
set ANTLR_JAR=C:\antlr\lib\antlr-4.13.2-complete.jar

REM التحقق من وجود المكتبة
if not exist "%ANTLR_JAR%" (
    echo [خطأ] المكتبة غير موجودة في: %ANTLR_JAR%
    echo يرجى تحديث المسار في الملف
    pause
    exit /b 1
)

REM إنشاء مجلد out إذا لم يكن موجوداً
if not exist "out" mkdir out

echo [1/4] جاري تجميع ملفات AST و Symbol...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src" -d out src\ast\*.java src\symbol\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع ملفات AST و Symbol
    pause
    exit /b 1
)

echo [2/4] جاري تجميع ملفات Visitor...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\visitor\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع ملفات Visitor
    pause
    exit /b 1
)

echo [3/4] جاري تجميع الملفات المولدة من ANTLR...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out gen\antlr\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل تجميع الملفات المولدة
    pause
    exit /b 1
)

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
echo يمكنك الآن تشغيل البرنامج باستخدام:
echo.
echo   java -cp "%ANTLR_JAR%;out;gen;src" Main python
echo   java -cp "%ANTLR_JAR%;out;gen;src" Main jinja2
echo   java -cp "%ANTLR_JAR%;out;gen;src" Main html
echo   java -cp "%ANTLR_JAR%;out;gen;src" Main css
echo   java -cp "%ANTLR_JAR%;out;gen;src" Main product
echo.
echo أو استخدم run.bat لتشغيل مباشر
echo.

pause

