# ============================================
# Script to test CSS files in PowerShell
# ============================================

$ANTLR_JAR = "C:\antlr\lib\antlr-4.13.2-complete.jar"

if ($args.Count -eq 0) {
    Write-Host "Usage: .\test_css.ps1 [css_file]"
    Write-Host ""
    Write-Host "Example: .\test_css.ps1 test.css"
    Write-Host "Example: .\test_css.ps1 my_file.css"
    exit 1
}

$filePath = $args[0]

Write-Host "========================================"
Write-Host "  Testing CSS file: $filePath"
Write-Host "========================================"
Write-Host ""

java -cp "$ANTLR_JAR;out;gen;src" Main css $filePath

Write-Host ""
Write-Host "Done!"
Write-Host ""
