# Builds a portable Windows app folder with bundled JRE (jpackage app-image).
# Output: dist/Student Deadline Manager/Student Deadline Manager.exe
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

function Resolve-Mvn {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { return "mvn" }
    $candidates = @(
        "$env:MAVEN_HOME\bin\mvn.cmd",
        "$env:USERPROFILE\tools\apache-maven-3.9.9\bin\mvn.cmd",
        "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9-bin\33b4b2b4\apache-maven-3.9.9\bin\mvn.cmd"
    )
    foreach ($path in $candidates) {
        if ($path -and (Test-Path $path)) { return $path }
    }
    throw "Maven not found. Install Maven 3.8+ or set MAVEN_HOME."
}

if (-not (Test-Path "src\main\resources\icon\app-icon.ico")) {
    Write-Host "Generating app-icon.ico from PNG..."
    python "$ProjectRoot\scripts\png-to-ico.py"
}

$Mvn = Resolve-Mvn
Write-Host "Using Maven: $Mvn"
Write-Host "Running tests and packaging..."
& $Mvn clean test package -Pwindows-package @args

$exe = Join-Path $ProjectRoot "dist\Student Deadline Manager\Student Deadline Manager.exe"
if (Test-Path $exe) {
    Write-Host ""
    Write-Host "Build succeeded."
    Write-Host "Executable: $exe"
} else {
    Write-Error "Expected executable not found at: $exe"
}
