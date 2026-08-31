# ============================================
# Script to test HTML files in PowerShell
# ============================================

$ANTLR_JAR = "C:\antlr\lib\antlr-4.13.2-complete.jar"

if ($args.Count -eq 0) {
    Write-Host "Usage: .\test_html.ps1 [html_file]"
    Write-Host ""
    Write-Host "Example: .\test_html.ps1 test.html"
    Write-Host "Example: .\test_html.ps1 my_file.html"
    exit 1
}

$filePath = $args[0]

Write-Host "========================================"
Write-Host "  Testing HTML file: $filePath"
Write-Host "========================================"
Write-Host ""

java -cp "$ANTLR_JAR;out;gen;src" Main html $filePath

Write-Host ""
Write-Host "Done!"
Write-Host ""
