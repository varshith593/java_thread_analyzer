#!/bin/bash
echo "Cleaning environment..."
rm -rf bin jvm-analyzer.jar
mkdir bin

echo "Compiling systems classes..."
 javac --add-modules jdk.attach -d bin src/main/java/com/jvm_thread_analyzer/example/*.java

echo "Main-Class: com.jvm_thread_analyzer.example.Main" > manifest.txt

echo "Packaging system JAR binary..."
jar cvfm jvm-analyzer.jar manifest.txt -C bin .

rm manifest.txt
echo "Build Successful!"