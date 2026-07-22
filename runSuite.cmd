@echo off
call mvnw.cmd --batch-mode --no-transfer-progress clean verify "-Dcucumber.filter.tags=@regression"
exit /b %errorlevel%
