#!/bin/bash

echo "Building SubutAntiCheat..."
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null
then
    echo "Maven is not installed. Please install Maven to build this plugin."
    echo "Visit: https://maven.apache.org/install.html"
    exit 1
fi

# Build the plugin
mvn clean package

# Check if build was successful
if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "Build successful!"
    echo "Plugin JAR location: target/SubutAntiCheat-1.0.0.jar"
    echo "========================================"
else
    echo ""
    echo "Build failed! Check the errors above."
    exit 1
fi
