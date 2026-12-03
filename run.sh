#!/usr/bin/env bash
# Requer JDK 17+. Compila, roda os testes e a demonstração.
set -e
rm -rf out && mkdir out
javac -d out $(find src -name "*.java")
echo "=== TESTES ===";  java -cp out br.doceria.TesteDoceria
echo; echo "=== DEMO ===";  java -cp out br.doceria.Main
