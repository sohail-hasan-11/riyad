#!/bin/bash
cd /home/abdullah/Desktop/java_praject/hall_management

echo "Compiling Hall Management source files..."
javac -d bin -cp "lib/*" src/com/hall/*/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful! Starting Hall Management System..."
    java -cp "bin:lib/*" com.hall.view.MainFrame
else
    echo "ERROR: Compilation failed."
    exit 1
fi
