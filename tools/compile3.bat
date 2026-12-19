@echo off
setlocal
set JAVAC=D:\mc\java\java21\bin\javac.exe
set OUT=D:\mc\mods\valorant\valomode\build_javac
if exist "%OUT%\classes" rmdir /s /q "%OUT%\classes"
mkdir "%OUT%\classes"
"%JAVAC%" -encoding UTF-8 -nowarn -proc:none -classpath "%OUT%\cpjars\all\*" -d "%OUT%\classes" @"%OUT%\srcs.txt"
echo EXITCODE=%ERRORLEVEL%
endlocal
