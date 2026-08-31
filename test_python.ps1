# ============================================
# Script to test Python files in PowerShell
# ============================================

$ANTLR_JAR = "C:\antlr\lib\antlr-4.13.2-complete.jar"

if ($args.Count -eq 0) {
    Write-Host "Usage: .\test_python.ps1 [python_file]"
    Write-Host ""
    Write-Host "Example: .\test_python.ps1 test_python.py"
    Write-Host "Example: .\test_python.ps1 my_file.py"
    exit 1
}

$filePath = $args[0]

Write-Host "========================================"
Write-Host "  Testing Python file: $filePath"
Write-Host "========================================"
Write-Host ""

java -cp "$ANTLR_JAR;out;gen;src" Main python $filePath

Write-Host ""
Write-Host "Done!"
Write-Host ""

