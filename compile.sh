#!/bin/bash

# Compile DartsMaster project
echo "Compiling DartsMaster..."

# Create output directory
mkdir -p out

# Compile all Kotlin files
kotlinc -include-runtime -d out/DartsMaster.jar \
  src/nl/dartsmasters/domain/*.kt \
  src/nl/dartsmasters/rules/*.kt \
  src/nl/dartsmasters/scheduling/*.kt \
  src/nl/dartsmasters/tournament/*.kt \
  src/nl/dartsmasters/stats/*.kt \
  src/nl/dartsmasters/validation/*.kt \
  src/nl/dartsmasters/repository/*.kt \
  src/Main.kt

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
    echo "Run with: java -jar out/DartsMaster.jar"
else
    echo "❌ Compilation failed"
    exit 1
fi
