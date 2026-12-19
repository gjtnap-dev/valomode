@echo off
setlocal
set JAVAC=D:\mc\java\java21\bin\javac.exe
set OUT=D:\mc\mods\valorant\valomode\build_javac
set CPJ=%OUT%\cpjars
if exist "%OUT%\classes" rmdir /s /q "%OUT%\classes"
mkdir "%OUT%\classes"
"%JAVAC%" -encoding UTF-8 -nowarn -proc:none -classpath "%CPJ%\libraries\*;%CPJ%\1.20.1.jar;%CPJ%\fpsmatch.jar;%CPJ%\tacz.jar" -d "%OUT%\classes" @"%OUT%\srcs.txt"
echo EXITCODE=%ERRORLEVEL%
dir /b /s "%OUT%\classes\*.class"
endlocal
