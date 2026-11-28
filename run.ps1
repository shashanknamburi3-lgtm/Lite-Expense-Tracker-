$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$version = '3.9.16'
$tools = Join-Path $root '.tools'
$maven = Join-Path $tools "apache-maven-$version\bin\mvn.cmd"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { Write-Error 'Install JDK 17 or newer, reopen PowerShell, and run again.'; exit 1 }
if (-not (Test-Path $maven)) {
    New-Item -ItemType Directory -Force -Path $tools | Out-Null
    $zip = Join-Path $tools "apache-maven-$version-bin.zip"
    Invoke-WebRequest "https://dlcdn.apache.org/maven/maven-3/$version/binaries/apache-maven-$version-bin.zip" -OutFile $zip
    Expand-Archive -LiteralPath $zip -DestinationPath $tools -Force
    Remove-Item -LiteralPath $zip -Force
}
$env:MAVEN_OPTS = (($env:MAVEN_OPTS + " -Dmaven.repo.local=$(Join-Path $tools 'm2\repository')").Trim())
Push-Location $root
try { & $maven spring-boot:run; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } }
finally { Pop-Location }
