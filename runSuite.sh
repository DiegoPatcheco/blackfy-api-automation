#!/usr/bin/env bash

set -euo pipefail

./mvnw --batch-mode --no-transfer-progress clean verify \
  -Dcucumber.filter.tags="@regression"
