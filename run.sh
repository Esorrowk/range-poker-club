#!/usr/bin/env bash
# Запуск RANGE poker club на встроенном Tomcat: http://localhost:8080
# Нужны JDK 17+ и Maven 3.8+.
set -e
cd "$(dirname "$0")"

MVN=$(command -v mvn || true)
[ -z "$MVN" ] && [ -x "$HOME/.m2/tools/apache-maven-3.9.9/bin/mvn" ] && MVN="$HOME/.m2/tools/apache-maven-3.9.9/bin/mvn"
[ -z "$MVN" ] && { echo "Maven не найден. Установите: brew install maven"; exit 1; }

echo "▶ Сборка проекта..."
"$MVN" -q -DskipTests package

echo "▶ Запуск сервера..."
exec java -cp "target/classes:target/lib/*" club.range.Launcher
