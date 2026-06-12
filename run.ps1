param(
    [switch]$Console,
    [switch]$c
)

# Ensure output directory exists
if (!(Test-Path -Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

Write-Host "Compiling source files..." -ForegroundColor Cyan

# Gather all Java files
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

if (!$javaFiles -or $javaFiles.Count -eq 0) {
    Write-Error "No java source files found."
    exit 1
}

# Compile
javac -d bin $javaFiles

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation Successful!" -ForegroundColor Green
    if ($Console -or $c) {
        Write-Host "Starting application in Console Mode..." -ForegroundColor Yellow
        java -cp bin com.bank.Main --console
    } else {
        Write-Host "Starting application in Desktop GUI Mode..." -ForegroundColor Yellow
        java -cp bin com.bank.Main
    }
} else {
    Write-Host "Compilation Failed. Please check the compilation errors above." -ForegroundColor Red
}
