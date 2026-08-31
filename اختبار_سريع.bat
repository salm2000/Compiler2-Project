@echo off
REM ============================================
REM Script لاختبار سريع لجميع الملفات
REM ============================================

echo ========================================
echo   اختبار شامل - HTML و CSS
echo ========================================
echo.

echo [1/4] اختبار HTML - test_simple.html
call test_html.bat test_simple.html
echo.

echo [2/4] اختبار HTML - test.html
call test_html.bat test.html
echo.

echo [3/4] اختبار CSS - test.css
call test_css.bat test.css
echo.

echo [4/4] اختبار CSS - example_test.css
call test_css.bat example_test.css
echo.

echo ========================================
echo   انتهى الاختبار الشامل
echo ========================================
pause

