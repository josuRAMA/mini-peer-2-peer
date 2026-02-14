#!/bin/bash
set -e

# Mini-Xender Swing GUI Launcher
# Usage: ./run-swing.sh [deviceName] [storageDir] [tcpPort] [udpPort]

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEVICE_NAME="${1:-$(hostname)}"
STORAGE_DIR="${2:-storage}"
TCP_PORT="${3:-9000}"
UDP_PORT="${4:-8888}"

echo "🚀 Starting Mini-Xender Swing GUI..."
echo "   Device: $DEVICE_NAME"
echo "   Storage: $STORAGE_DIR"
echo "   TCP Port: $TCP_PORT"
echo "   UDP Port: $UDP_PORT"

cd "$SCRIPT_DIR"

# Compile the project
echo "🔧 Compiling project..."
rm -rf out
mkdir -p out
javac -d out $(find src/main/java -name "*.java")

# Run Swing UI
echo "⏳ Starting application..."
java -cp out p2p.main.SwingUI "$DEVICE_NAME" "$STORAGE_DIR" "$TCP_PORT" "$UDP_PORT"
