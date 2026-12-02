$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force out | Out-Null

$sources = @(Get-ChildItem src -Recurse -Filter *.java |
    ForEach-Object FullName)

javac -encoding UTF-8 -cp "lib/*" -d out $sources

if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

Copy-Item assets -Destination out -Recurse -Force

java -cp "out;lib/*" payroll.management.system.LoginPage