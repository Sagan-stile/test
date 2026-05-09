# Taxi Platform — Микросервисное приложение

## Архитектура

| Сервис | Порт | Описание |
|---|---|---|
| **User Service** | 8081 | Управление пассажирами и водителями |
| **Trip Service** | 8082 | Управление поездками |
| **Notification Service** | 8083 | Асинхронная обработка уведомлений |

## Технологии

- Java 17, Spring Boot 3.2.5, Maven
- PostgreSQL 16 (отдельная БД для каждого сервиса)
- Redis (кэширование списка доступных водителей)
- JWT-аутентификация
- Docker Compose

---

## ПОШАГОВАЯ УСТАНОВКА С НУЛЯ

### Шаг 1. Установить Docker Desktop

1. Перейди на https://www.docker.com/products/docker-desktop/
2. Скачай **Docker Desktop for Windows**
3. Запусти установщик, следуй инструкциям (все настройки по умолчанию)
4. После установки **перезагрузи компьютер**
5. Запусти Docker Desktop (он появится в трее)
6. Дождись пока в трее иконка Docker станет зелёной (это значит Docker готов)

> **Важно:** Если Windows попросит включить WSL2 — согласись и перезагрузи.

### Шаг 2. Проверить что Docker работает

Открой **Git Bash** и выполни:
```bash
docker --version
docker compose version
```
Должны появиться версии без ошибок.

### Шаг 3. Запуск проекта

Открой **Git Bash** и выполни:
```bash
cd /c/Users/Daniil/CascadeProjects/taxi-service
bash start.sh
```

Первый запуск займёт **5-10 минут** (скачиваются Docker-образы и Maven-зависимости).
Последующие запуски — 20-30 секунд.

### Шаг 4. Демонстрация

Подожди **15-20 секунд** после start.sh, затем:
```bash
bash demo.sh
```
Скрипт пройдёт полный сценарий: регистрация → поездка → уведомления → статистика.
Можно запускать **многократно** — каждый раз создаются новые данные.

### Шаг 5. Остановка

```bash
bash stop.sh
```

---

## ЧТО НУЖНО СКАЧАТЬ (итого)

| # | Что | Зачем | Ссылка |
|---|---|---|---|
| 1 | Docker Desktop | Запуск всех сервисов, БД, Redis | https://docker.com/products/docker-desktop |

**Всё! Больше ничего не нужно.** Maven, Java, PostgreSQL, Redis — всё работает внутри Docker.

---

## API Примеры

### Регистрация пассажира
```bash
curl -X POST http://localhost:8081/passengers \
  -H "Content-Type: application/json" \
  -d '{"name": "Иван", "email": "ivan@mail.ru", "phone": "+79001234567"}'
```

### Регистрация водителя
```bash
curl -X POST http://localhost:8081/drivers \
  -H "Content-Type: application/json" \
  -d '{"name": "Пётр", "email": "petr@mail.ru", "phone": "+79009876543", "licenseNumber": "AB123456"}'
```

### Сделать водителя доступным
```bash
curl -X PATCH http://localhost:8081/drivers/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "AVAILABLE"}'
```

### Создать поездку
```bash
curl -X POST http://localhost:8082/trips \
  -H "Content-Type: application/json" \
  -d '{"passengerId": 1, "origin": "ул. Ленина 1", "destination": "ул. Пушкина 10"}'
```

### Обновить статус поездки
```bash
curl -X PATCH http://localhost:8082/trips/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "COMPLETED"}'
```

### Оценить поездку
```bash
curl -X POST http://localhost:8082/trips/1/rating \
  -H "Content-Type: application/json" \
  -d '{"rating": 5}'
```

### Статистика
```bash
curl http://localhost:8082/trips/stats
```

### Уведомления по поездке
```bash
curl http://localhost:8083/notifications?trip_id=1
```

### Получить JWT-токен
```bash
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "ivan@mail.ru", "role": "PASSENGER"}'
```

## Межсервисное взаимодействие

```
Trip Service  -->  User Service            (REST: проверка пассажира, назначение водителя)
Trip Service  -->  Notification Service    (REST: создание задачи уведомления)
```

## Многопоточность (Notification Service)

- При старте создаётся пул из 4 воркер-потоков
- Каждый поток конкурентно берёт задачи из БД (`SELECT FOR UPDATE SKIP LOCKED`)
- Исключена двойная обработка одной задачи
- Реализован graceful shutdown при остановке сервиса
- Максимум 3 попытки при неудаче
