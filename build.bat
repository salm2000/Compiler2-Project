@echo off
echo Building Compiler Project...
echo.

REM Set ANTLR jar path
set ANTLR_JAR=C:\antlr\lib\antlr-4.13.2-complete.jar

REM Check if ANTLR jar exists
if not exist "%ANTLR_JAR%" (
    echo ERROR: ANTLR jar not found at %ANTLR_JAR%
    echo Please update the path in build.bat
    pause
    exit /b 1
)

REM Create out directory if it doesn't exist
if not exist "out" mkdir out

REM Compile all Java files
echo Compiling Java files...
echo [1/4] Compiling AST files...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src" -d out src\ast\*.java src\symbol\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Build failed at AST compilation!
    pause
    exit /b 1
)

echo [2/4] Compiling Visitor files...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\visitor\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Build failed at Visitor compilation!
    pause
    exit /b 1
)

echo [3/4] Compiling generated ANTLR files...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out gen\antlr\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Build failed at ANTLR files compilation!
    pause
    exit /b 1
)

echo [4/5] Compiling Semantic analyzer...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\semantic\*.java src\ast\python\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Build failed at Semantic compilation!
    pause
    exit /b 1
)

echo [5/5] Compiling Main...
javac -encoding UTF-8 -cp "%ANTLR_JAR%;gen;src;out" -d out src\Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Build successful!
    echo.
    echo To run the program:
    echo   java -cp "%ANTLR_JAR%;out;gen;src" Main python
    echo   java -cp "%ANTLR_JAR%;out;gen;src" Main jinja2
    echo   java -cp "%ANTLR_JAR%;out;gen;src" Main html
    echo   java -cp "%ANTLR_JAR%;out;gen;src" Main css
    echo   java -cp "%ANTLR_JAR%;out;gen;src" Main product
) else (
    echo.
    echo Build failed! Check errors above.
)

pause

