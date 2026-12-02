@echo off
setlocal
pushd "%~dp0" || exit /b 1
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
call build.bat
if errorlevel 1 (
    popd
    exit /b 1
)
java -Djava.awt.headless=true -ea -cp "build\classes" matchback.TestMatchBack
set "testResult=%ERRORLEVEL%"
popd
exit /b %testResult%
