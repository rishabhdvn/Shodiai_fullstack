#!/bin/bash

# This script is used to run code submissions in a Docker container
# Parameters:
# $1 - Language
# $2 - Path to submission file
# $3 - Path to input file
# $4 - Path to output directory

set -e

LANGUAGE=$1
CODE_PATH=$2
INPUT_PATH=$3
OUTPUT_DIR=$4

# Create output directory if not exists
mkdir -p $OUTPUT_DIR

# Get filename and extension
FILENAME=$(basename -- "$CODE_PATH")
EXT="${FILENAME##*.}"

# Run the code based on language
case "$LANGUAGE" in
  java)
    # Compile and run Java code
    CONTAINER_ID=$(docker run -d --rm \
      --memory=256m --memory-swap=256m --cpus=0.5 --network none \
      -v "$CODE_PATH:/app/Solution.$EXT" \
      -v "$INPUT_PATH:/app/input.txt" \
      -v "$OUTPUT_DIR:/app/output" \
      openjdk:17-slim \
      /bin/bash -c "cd /app && \
                    javac Solution.$EXT && \
                    timeout 5s java -Xmx128m -Xss64m Solution < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt \
                    || echo 'Execution timed out or error occurred' > /app/output/stderr.txt")
    ;;
    
  python)
    # Run Python code
    CONTAINER_ID=$(docker run -d --rm \
      --memory=256m --memory-swap=256m --cpus=0.5 --network none \
      -v "$CODE_PATH:/app/solution.py" \
      -v "$INPUT_PATH:/app/input.txt" \
      -v "$OUTPUT_DIR:/app/output" \
      python:3.9-slim \
      /bin/bash -c "cd /app && \
                    timeout 5s python solution.py < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt \
                    || echo 'Execution timed out or error occurred' > /app/output/stderr.txt")
    ;;
    
  javascript)
    # Run JavaScript code
    CONTAINER_ID=$(docker run -d --rm \
      --memory=256m --memory-swap=256m --cpus=0.5 --network none \
      -v "$CODE_PATH:/app/solution.js" \
      -v "$INPUT_PATH:/app/input.txt" \
      -v "$OUTPUT_DIR:/app/output" \
      node:16-slim \
      /bin/bash -c "cd /app && \
                    timeout 5s node solution.js < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt \
                    || echo 'Execution timed out or error occurred' > /app/output/stderr.txt")
    ;;
    
  cpp)
    # Compile and run C++ code
    CONTAINER_ID=$(docker run -d --rm \
      --memory=256m --memory-swap=256m --cpus=0.5 --network none \
      -v "$CODE_PATH:/app/solution.cpp" \
      -v "$INPUT_PATH:/app/input.txt" \
      -v "$OUTPUT_DIR:/app/output" \
      gcc:latest \
      /bin/bash -c "cd /app && \
                    g++ -std=c++17 -o solution solution.cpp && \
                    timeout 5s ./solution < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt \
                    || echo 'Execution timed out or error occurred' > /app/output/stderr.txt")
    ;;
    
  *)
    echo "Unsupported language: $LANGUAGE"
    exit 1
    ;;
esac

# Wait for container to finish
docker wait $CONTAINER_ID

# Check if stdout.txt exists, create if it doesn't
if [ ! -f "$OUTPUT_DIR/stdout.txt" ]; then
    touch "$OUTPUT_DIR/stdout.txt"
fi

# Check if stderr.txt exists, create if it doesn't
if [ ! -f "$OUTPUT_DIR/stderr.txt" ]; then
    touch "$OUTPUT_DIR/stderr.txt"
fi

echo "Execution completed."
exit 0
