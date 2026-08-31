@echo off
REM ============================================
REM Script لتوليد ملفات ANTLR من Grammar Files
REM ============================================

echo ========================================
echo   توليد ملفات ANTLR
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

REM إنشاء مجلد gen/antlr إذا لم يكن موجوداً
if not exist "gen\antlr" mkdir gen\antlr

echo [1/5] جاري توليد ملفات Python...
cd src\antlr
java -jar %ANTLR_JAR% -visitor Python.g4 -o ..\..\gen\antlr
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل توليد ملفات Python
    cd ..\..
    pause
    exit /b 1
)
cd ..\..

echo [2/5] جاري توليد ملفات Jinja2Lexer...
cd src\antlr
java -jar %ANTLR_JAR% Jinja2Lexer.g4 -o ..\..\gen\antlr
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل توليد ملفات Jinja2Lexer
    cd ..\..
    pause
    exit /b 1
)
cd ..\..

echo [3/5] جاري توليد ملفات Jinja2Parser...
cd src\antlr
java -jar %ANTLR_JAR% -visitor Jinja2Parser.g4 -o ..\..\gen\antlr
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل توليد ملفات Jinja2Parser
    cd ..\..
    pause
    exit /b 1
)
cd ..\..

echo [4/5] جاري توليد ملفات HTML...
cd src\antlr
java -jar %ANTLR_JAR% -visitor HTML.g4 -o ..\..\gen\antlr
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل توليد ملفات HTML
    cd ..\..
    pause
    exit /b 1
)
cd ..\..

echo [5/5] جاري توليد ملفات CSS...
cd src\antlr
java -jar %ANTLR_JAR% -visitor CSS.g4 -o ..\..\gen\antlr
if %ERRORLEVEL% NEQ 0 (
    echo [خطأ] فشل توليد ملفات CSS
    cd ..\..
    pause
    exit /b 1
)
cd ..\..

echo.
echo ========================================
echo   تم توليد جميع ملفات ANTLR بنجاح!
echo ========================================
echo.
echo يمكنك الآن تجميع المشروع باستخدام:
echo   .\compile_and_run.bat
echo.

pause

