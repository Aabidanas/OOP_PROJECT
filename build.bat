@echo off
setlocal
pushd "%~dp0" || exit /b 1
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where javac >nul 2>nul
if errorlevel 1 (
    echo Install a JDK version 11 or newer and add its bin folder to PATH.
    echo See README.md for setup instructions.
    popd
    exit /b 1
)
if not exist "build\classes" mkdir "build\classes"
if not exist "dist" mkdir "dist"
> "build\sources.txt" (
    for /r "src" %%f in (*.java) do call :writeSource "%%f"
)
javac -encoding UTF-8 --release 11 -d "build\classes" @build\sources.txt
if errorlevel 1 (
    popd
    exit /b 1
)
jar --create --file "dist\MatchBack.jar" --main-class matchback.ui.MatchBackApp -C "build\classes" .
if errorlevel 1 (
    popd
    exit /b 1
)
echo Built dist\MatchBack.jar
popd
exit /b 0

:writeSource
set "source=%~1"
echo "%source:\=/%"
exit /b 0
