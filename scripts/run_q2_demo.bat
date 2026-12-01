@echo off
title Q2 - mpjrun options, JVM heap and application arguments
cd /d "%~dp0.."
set MPJ_HOME=E:\mpj-v0_44\mpj-v0_44
if exist "E:\oracleJdk-27\bin\javac.exe" set JAVA_HOME=E:\oracleJdk-27
if defined JAVA_HOME set PATH=%JAVA_HOME%\bin;%PATH%
set PATH=%MPJ_HOME%\bin;%PATH%
if not exist bin mkdir bin
javac -cp ".;%MPJ_HOME%\lib\mpj.jar" -d bin src\Q2Args.java || (echo Compile failed & pause & exit /b)
cd bin
echo ^> mpjrun.bat -h
call mpjrun.bat -h
echo.
echo ================================================================
echo ^> mpjrun.bat -np 2 Q2Args   (default JVM, no arguments)
call mpjrun.bat -np 2 Q2Args
echo.
echo ^> mpjrun.bat -np 2 -J "-Xms64m -Xmx512m" Q2Args input.txt 100
call mpjrun.bat -np 2 -J "-Xms64m -Xmx512m" Q2Args input.txt 100
echo.
pause
