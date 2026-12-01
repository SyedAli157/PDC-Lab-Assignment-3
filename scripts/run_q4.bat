@echo off
title Q4 - ScatterGather (MPJ Express multicore, 4 processes)
cd /d "%~dp0.."
set MPJ_HOME=E:\mpj-v0_44\mpj-v0_44
if exist "E:\oracleJdk-27\bin\javac.exe" set JAVA_HOME=E:\oracleJdk-27
if defined JAVA_HOME set PATH=%JAVA_HOME%\bin;%PATH%
set PATH=%MPJ_HOME%\bin;%PATH%
echo MPJ_HOME  = %MPJ_HOME%
echo JAVA_HOME = %JAVA_HOME%
echo.
echo ^> javac -cp .;%%MPJ_HOME%%\lib\mpj.jar -d bin src\ScatterGather.java
if not exist bin mkdir bin
javac -cp ".;%MPJ_HOME%\lib\mpj.jar" -d bin src\ScatterGather.java || (echo Compile failed & pause & exit /b)
cd bin
echo ^> mpjrun.bat -np 4 ScatterGather
echo.
call mpjrun.bat -np 4 ScatterGather
echo.
pause
