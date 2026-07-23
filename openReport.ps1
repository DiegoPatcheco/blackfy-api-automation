$ErrorActionPreference = "Stop"

$reportPath = Join-Path $PSScriptRoot "target\cucumber-html-reports\overview-features.html"

if (-not (Test-Path -LiteralPath $reportPath)) {
    throw "Cucumber report not found at $reportPath. Run the suite first."
}

Start-Process -FilePath $reportPath
