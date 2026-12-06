@echo off
rem Same as check_baseline.sh, for Windows
if exist target\check-classes rmdir /s /q target\check-classes
mkdir target\check-classes
dir /s /b src\main\java\*.java > target\sources.txt
javac -d target\check-classes @target\sources.txt || exit /b 1
java scripts\CharacterizationTest.java check target\check-classes com.redbus.app.RedBusApp
