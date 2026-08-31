# ============================================
# Script لاختبار جميع اللغات
# ============================================

Write-Host "========================================"
Write-Host "  اختبار جميع اللغات - Python, Jinja2, HTML, CSS"
Write-Host "========================================"
Write-Host ""

Write-Host "[1/4] اختبار Python"
.\test_python.ps1 test_python.py
Write-Host ""

Write-Host "[2/4] اختبار Jinja2"
.\test_jinja2.ps1 test_jinja2.j2
Write-Host ""

Write-Host "[3/4] اختبار HTML"
.\test_html.ps1 test.html
Write-Host ""

Write-Host "[4/4] اختبار CSS"
.\test_css.ps1 test.css
Write-Host ""

Write-Host "========================================"
Write-Host "  انتهى اختبار جميع اللغات"
Write-Host "========================================"

