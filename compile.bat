@echo off
echo ================================================
echo    Compiling Traffic Simulation Project
echo ================================================

REM Create bin directory if not exists
if not exist bin mkdir bin

echo.
echo [1/2] Compiling model classes...
javac -d bin src/core/model/TrafficLightPhase.java
javac -d bin src/core/model/TrafficLight.java
javac -d bin src/core/model/Vehicle.java
javac -d bin src/core/model/Road.java
javac -d bin src/core/model/Junction.java

echo [2/2] Compiling demo class...
javac -d bin -cp bin src/demo/SimulationDemo.java

if %errorlevel% equ 0 (
    echo.
    echo ================================================
    echo    Compilation Successful!
    echo ================================================
    echo.
    echo To run the demo:
    echo    java -cp bin demo.SimulationDemo
    echo.
) else (
    echo.
    echo ================================================
    echo    Compilation Failed!
    echo ================================================
)

pause