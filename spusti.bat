@echo off
rem ==========================================================
rem  Sirenie poziaru v lese - spustenie bez BlueJ (Windows)
rem  Staci dvojklik na tento subor.
rem ==========================================================
setlocal
cd /d "%~dp0"

rem 1) Prenosna verzia: vlastna Java v priecinku "java" a SireniePoziaru.jar
if exist "java\bin\javaw.exe" if exist "SireniePoziaru.jar" (
    start "" "java\bin\javaw.exe" -jar "SireniePoziaru.jar"
    exit /b 0
)

rem 2) Hotovy SireniePoziaru.jar a Java na PATH
if exist "SireniePoziaru.jar" (
    where javaw >nul 2>nul && (
        start "" javaw -jar "SireniePoziaru.jar"
        exit /b 0
    )
)

rem 3) Zdrojove subory: najdi JDK - PATH, BlueJ FRI Edition, BlueJ
set "JAVAC="
set "JAVAW="
where javac >nul 2>nul && (
    set "JAVAC=javac"
    set "JAVAW=javaw"
)
for %%D in ("%ProgramFiles%\BlueJ FRI Edition\jdk" "%ProgramFiles%\BlueJ\jdk" "%ProgramFiles(x86)%\BlueJ\jdk") do (
    if not defined JAVAC if exist "%%~D\bin\javac.exe" (
        set "JAVAC=%%~D\bin\javac.exe"
        set "JAVAW=%%~D\bin\javaw.exe"
    )
)
if not defined JAVAC goto :bezJavy

if not exist "build" mkdir "build"
"%JAVAC%" -encoding UTF-8 -d "build" *.java
if errorlevel 1 goto :chybaKompilacie
start "" "%JAVAW%" -cp "build" Main
exit /b 0

:bezJavy
echo Nenasla sa Java.
echo Nainstaluj BlueJ alebo JDK 11 a novsie, alebo pouzi prenosnu verziu aplikacie.
pause
exit /b 1

:chybaKompilacie
echo Kompilacia zlyhala - pozri chyby vyssie.
pause
exit /b 1
