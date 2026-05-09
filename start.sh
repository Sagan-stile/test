#!/bin/bash
echo "========================================"
echo "  ЗАПУСК TAXI PLATFORM (Docker Compose)"
echo "========================================"
echo ""

# Проверка Docker
echo "[1/2] Проверяю Docker..."
if ! docker --version &> /dev/null; then
    echo "ОШИБКА: Docker не установлен или не запущен!"
    echo "Скачай Docker Desktop: https://www.docker.com/products/docker-desktop/"
    exit 1
fi
echo "  OK: $(docker --version)"

# Запуск
echo "[2/2] Собираю и запускаю сервисы..."
echo "  (первый раз может занять 5-10 минут)"
echo ""

docker compose up --build -d

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "  ВСЕ СЕРВИСЫ ЗАПУЩЕНЫ!"
    echo "========================================"
    echo ""
    echo "  User Service:         http://localhost:8081"
    echo "  Trip Service:         http://localhost:8082"
    echo "  Notification Service: http://localhost:8083"
    echo ""
    echo "  Подожди 15-20 секунд, потом запусти: bash demo.sh"
    echo ""
    echo "  Остановка:  bash stop.sh"
    echo "  Логи:       docker compose logs -f"
else
    echo "ОШИБКА при запуске! Смотри логи: docker compose logs"
fi
