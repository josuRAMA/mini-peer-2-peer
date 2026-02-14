#!/bin/bash
set -e

echo "🧹 Nettoyage..."
rm -rf out
mkdir -p out

echo "🔧 Compilation..."
javac -d out $(find src/main/java -name "*.java")

echo "🚀 Exécution..."
# Le "$@" signifie : "prends tout ce que je tape après ./run.sh et donne-le à Java"
java -cp out p2p.main.Main "$@"