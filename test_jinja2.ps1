# ============================================
# Script to test Jinja2 files in PowerShell
# ============================================

$ANTLR_JAR = "C:\antlr\lib\antlr-4.13.2-complete.jar"

if ($args.Count -eq 0) {
    Write-Host "Usage: .\test_jinja2.ps1 [jinja2_file]"
    Write-Host ""
    Write-Host "Example: .\test_jinja2.ps1 test_jinja2.j2"
    Write-Host "Example: .\test_jinja2.ps1 my_file.j2"
    exit 1
}

$filePath = $args[0]

Write-Host "========================================"
Write-Host "  Testing Jinja2 file: $filePath"
Write-Host "========================================"
Write-Host ""

java -cp "$ANTLR_JAR;out;gen;src" Main jinja2 $filePath

Write-Host ""
Write-Host "Done!"
Write-Host ""

