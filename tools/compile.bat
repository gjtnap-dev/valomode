@echo off
setlocal enabledelayedexpansion
set JAVAC=D:\mc\java\java21\bin\javac.exe
set OUT=D:\mc\mods\valorant\valomode\build_javac
set MC=D:\mc\.minecraft\1.20.1 + fabric
set CP="%MC%\versions\1.20.1\1.20.1.jar"
set CP=!CP!;"%MC%\libraries\net\minecraftforge\forge\1.20.1-47.4.16\forge-1.20.1-47.4.16-universal.jar"
set CP=!CP!;"%MC%\libraries\net\minecraftforge\forge\1.20.1-47.4.16\forge-1.20.1-47.4.16-client.jar"
set CP=!CP!;"D:\mc\mods\valorant\valomode\libs\fpsmatch.jar"
for /r "%MC%\libraries" %%F in (*.jar) do (
  echo %%F | findstr /i /c:"-natives-" >nul || set CP=!CP!;"%%F"
)
set CP=!CP!;"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\mods\[永恒枪械工坊：零] tacz-1.20.1-1.1.8-hotfix.jar"

if exist "%OUT%\classes" rmdir /s /q "%OUT%\classes"
mkdir "%OUT%\classes"

rem 逐个文件编译，显式给出输出目录，避免 argfile 被忽略导致静默空编译
for /f "usebackq delims=" %%S in ("%OUT%\srcs.txt") do (
  echo compiling %%S
  "%JAVAC%" -encoding UTF-8 -nowarn -proc:none -classpath !CP! -d "%OUT%\classes" "%%S"
  if errorlevel 1 (
    echo FAILED %%S
    exit /b 1
  )
)
for /r "%OUT%\classes" %%C in (*.class) do echo built %%C
endlocal
