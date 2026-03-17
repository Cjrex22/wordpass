#!/bin/bash
# Password Shield Launcher
# Run this script from the WORDPASS folder to build and launch the app.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "🔐 Password Shield — Building..."
mvn -q package -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Build successful. Launching..."
    mvn -q javafx:run
else
    echo "❌ Build failed. Check output above."
    exit 1
fi
