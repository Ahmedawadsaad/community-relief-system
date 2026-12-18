#!/bin/bash
cd "$(dirname "$0")" || exit 1

if ! javac -version > /dev/null 2>&1; then
    echo "No JDK found. Install JDK 11 or newer."
    exit 1
fi

rm -rf out
mkdir out

echo "Compiling..."
if ! javac -encoding UTF-8 --release 11 -cp "lib/*" -d out $(find src -name "*.java"); then
    echo "Compilation failed!"
    exit 1
fi

echo "Starting the application..."
java -cp "out:lib/*" relief.App
