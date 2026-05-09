#!/bin/bash
# ============================================
# ДЕМОНСТРАЦИЯ РАБОТЫ ТАКСИ-ПЛАТФОРМЫ
# Запускай ПОСЛЕ start.sh (подожди 15 сек)
# ============================================

BASE_USER="http://localhost:8081"
BASE_TRIP="http://localhost:8082"
BASE_NOTIFY="http://localhost:8083"

# Уникальный суффикс чтобы можно было запускать повторно
SUFFIX=$(date +%H%M%S)

step() {
    echo ""
    echo "--- [$1] $2 ---"
}

# Проверка
echo "========================================"
echo "  ДЕМОНСТРАЦИЯ МИКРОСЕРВИСА ТАКСИ"
echo "========================================"
echo ""
echo "Проверяю доступность сервисов..."
if ! curl -s "$BASE_USER/passengers/999" > /dev/null 2>&1; then
    echo "ОШИБКА: Сервисы недоступны! Запусти start.sh и подожди 15 сек."
    exit 1
fi
echo "Сервисы доступны!"

# ============================================
step "1" "РЕГИСТРАЦИЯ ПАССАЖИРА"
# ============================================
PASSENGER=$(curl -s -X POST "$BASE_USER/passengers" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Ivan Petrov\",\"email\":\"ivan${SUFFIX}@mail.ru\",\"phone\":\"+79001234567\"}")
echo "  Ответ: $PASSENGER"
PASSENGER_ID=$(echo "$PASSENGER" | grep -o '"id":[0-9]*' | head -1 | grep -o '[0-9]*')
echo "  Пассажир создан, ID: $PASSENGER_ID"

# ============================================
step "2" "РЕГИСТРАЦИЯ ВОДИТЕЛЯ"
# ============================================
DRIVER=$(curl -s -X POST "$BASE_USER/drivers" \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Petr Sidorov\",\"email\":\"petr${SUFFIX}@mail.ru\",\"phone\":\"+79009876543\",\"licenseNumber\":\"LIC${SUFFIX}\"}")
echo "  Ответ: $DRIVER"
DRIVER_ID=$(echo "$DRIVER" | grep -o '"id":[0-9]*' | head -1 | grep -o '[0-9]*')
echo "  Водитель создан, ID: $DRIVER_ID"

# ============================================
step "3" "ДЕЛАЕМ ВОДИТЕЛЯ ДОСТУПНЫМ (AVAILABLE)"
# ============================================
RESULT=$(curl -s -X PATCH "$BASE_USER/drivers/$DRIVER_ID/status" \
  -H "Content-Type: application/json" \
  -d '{"status":"AVAILABLE"}')
echo "  Ответ: $RESULT"

# ============================================
step "4" "ПОЛУЧЕНИЕ JWT-ТОКЕНА"
# ============================================
AUTH=$(curl -s -X POST "$BASE_USER/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"ivan${SUFFIX}@mail.ru\",\"role\":\"PASSENGER\"}")
TOKEN=$(echo "$AUTH" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "  Токен получен: ${TOKEN:0:50}..."

# ============================================
step "5" "СОЗДАНИЕ ПОЕЗДКИ (автоназначение водителя)"
# ============================================
TRIP=$(curl -s -X POST "$BASE_TRIP/trips" \
  -H "Content-Type: application/json" \
  -d "{\"passengerId\":$PASSENGER_ID,\"origin\":\"ul. Lenina 1\",\"destination\":\"ul. Pushkina 10\"}")
echo "  Ответ: $TRIP"
TRIP_ID=$(echo "$TRIP" | grep -o '"id":[0-9]*' | head -1 | grep -o '[0-9]*')
echo "  Поездка #$TRIP_ID создана!"

sleep 2

# ============================================
step "6" "ВОДИТЕЛЬ ПРИНЯЛ (ACCEPTED)"
# ============================================
RESULT=$(curl -s -X PATCH "$BASE_TRIP/trips/$TRIP_ID/status" \
  -H "Content-Type: application/json" \
  -d '{"status":"ACCEPTED"}')
echo "  Ответ: $RESULT"

sleep 1

# ============================================
step "7" "ПОЕЗДКА НАЧАЛАСЬ (IN_PROGRESS)"
# ============================================
RESULT=$(curl -s -X PATCH "$BASE_TRIP/trips/$TRIP_ID/status" \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}')
echo "  Ответ: $RESULT"

sleep 1

# ============================================
step "8" "ПОЕЗДКА ЗАВЕРШЕНА (COMPLETED)"
# ============================================
RESULT=$(curl -s -X PATCH "$BASE_TRIP/trips/$TRIP_ID/status" \
  -H "Content-Type: application/json" \
  -d '{"status":"COMPLETED"}')
echo "  Ответ: $RESULT"

sleep 1

# ============================================
step "9" "ОЦЕНКА ПОЕЗДКИ (5 звёзд)"
# ============================================
RESULT=$(curl -s -X POST "$BASE_TRIP/trips/$TRIP_ID/rating" \
  -H "Content-Type: application/json" \
  -d '{"rating":5}')
echo "  Ответ: $RESULT"

# ============================================
step "10" "ИСТОРИЯ ПОЕЗДОК ПАССАЖИРА"
# ============================================
HISTORY=$(curl -s "$BASE_TRIP/trips?passenger_id=$PASSENGER_ID")
echo "  $HISTORY"

# ============================================
step "11" "УВЕДОМЛЕНИЯ ПО ПОЕЗДКЕ (Notification Service)"
# ============================================
sleep 3
NOTIFS=$(curl -s "$BASE_NOTIFY/notifications?trip_id=$TRIP_ID")
echo "  $NOTIFS"

# ============================================
step "12" "СТАТИСТИКА ЗА СЕГОДНЯ"
# ============================================
STATS=$(curl -s "$BASE_TRIP/trips/stats")
echo "  $STATS"

# ============================================
step "13" "ПРОФИЛЬ ВОДИТЕЛЯ (рейтинг обновлён)"
# ============================================
DRIVER_INFO=$(curl -s "$BASE_USER/drivers/$DRIVER_ID")
echo "  $DRIVER_INFO"

echo ""
echo "========================================"
echo "  ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА!"
echo "========================================"
echo ""
echo "  Что показано:"
echo "  [+] User Service       — регистрация, статусы"
echo "  [+] Trip Service       — поездка, назначение, цена, оценка, статистика"
echo "  [+] Notification Svc   — асинхронные уведомления (пул воркеров)"
echo "  [+] Межсервисное       — Trip -> User, Trip -> Notification (REST)"
echo "  [+] JWT                — генерация токена"
echo "  [+] Redis              — кэш доступных водителей"
echo "  [+] Docker Compose     — всё запущено в контейнерах"
echo ""
echo "  Логи воркеров: docker compose logs notification-service"
echo ""
