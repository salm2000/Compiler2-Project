# ============================================
# Script لاختبار سريع لجميع الملفات
# ============================================

Write-Host "========================================"
Write-Host "  اختبار شامل - جميع اللغات"
Write-Host "========================================"
Write-Host ""

Write-Host "[1/6] اختبار Python - test_python.py"
.\test_python.ps1 test_python.py
Write-Host ""

Write-Host "[2/6] اختبار Jinja2 - test_jinja2.j2"
.\test_jinja2.ps1 test_jinja2.j2
Write-Host ""

Write-Host "[3/6] اختبار HTML - test_simple.html"
.\test_html.ps1 test_simple.html
Write-Host ""

Write-Host "[4/6] اختبار HTML - test.html"
.\test_html.ps1 test.html
Write-Host ""

Write-Host "[5/6] اختبار CSS - test.css"
.\test_css.ps1 test.css
Write-Host ""

Write-Host "[6/6] اختبار CSS - example_test.css"
.\test_css.ps1 example_test.css
Write-Host ""

Write-Host "========================================"
Write-Host "  انتهى الاختبار الشامل"
Write-Host "========================================"

