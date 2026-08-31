# ============================================
# Script to test all languages
# ============================================

Write-Host "========================================"
Write-Host "  Testing All Languages - Python, Jinja2, HTML, CSS"
Write-Host "========================================"
Write-Host ""

Write-Host "[1/4] Testing Python"
.\test_python.ps1 test_python.py
Write-Host ""

Write-Host "[2/4] Testing Jinja2"
.\test_jinja2.ps1 test_jinja2.j2
Write-Host ""

Write-Host "[3/4] Testing HTML"
.\test_html.ps1 test.html
Write-Host ""

Write-Host "[4/4] Testing CSS"
.\test_css.ps1 test.css
Write-Host ""

Write-Host "========================================"
Write-Host "  All tests completed!"
Write-Host "========================================"

