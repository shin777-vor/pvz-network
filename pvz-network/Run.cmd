@echo off
setlocal
cd /d "%~dp0"
if not defined PVZ_DB_URL if not exist "db.properties" if exist "%LOCALAPPDATA%\PvzNetwork\start-db.ps1" (
    powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%LOCALAPPDATA%\PvzNetwork\start-db.ps1"
    if errorlevel 1 goto error
)
set "jar=target\pvz-network.jar"
if exist "%jar%" goto run
if exist "pvz-network.jar" (
    set "jar=pvz-network.jar"
    goto run
)
set "maven=mvn.cmd"
for /d %%D in ("%ProgramFiles%\JetBrains\IntelliJ IDEA *") do (
    for /d %%M in ("%%D\plugins\maven*") do if exist "%%M\lib\maven3\bin\mvn.cmd" set "maven=%%M\lib\maven3\bin\mvn.cmd"
)
call "%maven%" -B -ntp package
if errorlevel 1 goto error
:run
java -jar "%jar%"
if not errorlevel 1 exit /b 0
:error
echo See README.md for setup instructions.
pause
exit /b 1
