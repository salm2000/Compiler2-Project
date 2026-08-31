# ============================================
# General script to test files in PowerShell
# ============================================

$ANTLR_JAR = "C:\antlr\lib\antlr-4.13.2-complete.jar"

if ($args.Count -eq 0) {
    Write-Host "Usage: .\test_file.ps1 [file_type] [file_name]"
    Write-Host ""
    Write-Host "Supported file types:"
    Write-Host "  html  - HTML files"
    Write-Host "  css   - CSS files"
    Write-Host ""
    Write-Host "Examples:"
    Write-Host "  .\test_file.ps1 html test.html"
    Write-Host "  .\test_file.ps1 css test.css"
    exit 1
}

if ($args.Count -lt 2) {
    Write-Host "Error: File name is required"
    Write-Host ""
    Write-Host "Usage: .\test_file.ps1 [file_type] [file_name]"
    exit 1
}

$fileType = $args[0]
$filePath = $args[1]

Write-Host "========================================"
Write-Host "  Testing $fileType file: $filePath"
Write-Host "========================================"
Write-Host ""

java -cp "$ANTLR_JAR;out;gen;src" Main $fileType $filePath

Write-Host ""
Write-Host "Done!"
Write-Host ""
