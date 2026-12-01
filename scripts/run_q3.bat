@echo off
title Q3 - PingPong (MPJ Express multicore, 2 processes)
cd /d "%~dp0.."
set MPJ_HOME=E:\mpj-v0_44\mpj-v0_44
if exist "E:\oracleJdk-27\bin\javac.exe" set JAVA_HOME=E:\oracleJdk-27
if defined JAVA_HOME set PATH=%JAVA_HOME%\bin;%PATH%
set PATH=%MPJ_HOME%\bin;%PATH%
echo MPJ_HOME  = %MPJ_HOME%
echo JAVA_HOME = %JAVA_HOME%
echo.
echo ^> javac -cp .;%%MPJ_HOME%%\lib\mpj.jar -d bin src\PingPong.java
if not exist bin mkdir bin
javac -cp ".;%MPJ_HOME%\lib\mpj.jar" -d bin src\PingPong.java || (echo Compile failed & pause & exit /b)
cd bin
echo ^> mpjrun.bat -np 2 PingPong
echo.
call mpjrun.bat -np 2 PingPong
echo.
pause
