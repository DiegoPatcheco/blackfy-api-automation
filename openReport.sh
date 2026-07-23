#!/usr/bin/env bash

set -euo pipefail

REPORT_PATH="target/cucumber-html-reports/overview-features.html"

if [[ ! -f "$REPORT_PATH" ]]; then
  echo "Cucumber report not found at $REPORT_PATH. Run the suite first." >&2
  exit 1
fi

case "$(uname -s)" in
  Darwin)
    open "$REPORT_PATH"
    ;;
  Linux)
    xdg-open "$REPORT_PATH"
    ;;
  MINGW*|MSYS*|CYGWIN*)
    cmd.exe /c start "" "$(cygpath -w "$REPORT_PATH")"
    ;;
  *)
    echo "Unsupported platform. Open $REPORT_PATH manually." >&2
    exit 1
    ;;
esac
