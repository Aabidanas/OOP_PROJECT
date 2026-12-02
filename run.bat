@echo off
setlocal
pushd "%~dp0" || exit /b 1
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
call build.bat
if errorlevel 1 (
    pause
    popd
    exit /b 1
)
java -jar "dist\MatchBack.jar"
if errorlevel 1 (
    pause
    popd
    exit /b 1
)
popd
exit /b 0
