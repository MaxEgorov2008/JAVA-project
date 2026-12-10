# Сервис мониторинга доступности микросервисов (Health Check Monitor)

REST API сервис на базе **Java 17+ / Spring Boot** для периодического опроса состояния микросервисов, логирования результатов в **PostgreSQL** и расчета метрик доступности (SLA/Uptime).

## Стек технологий
* Java 17+ / Spring Boot 3+
* Spring Web, Spring Data JPA, Spring Security, Spring Boot Actuator
* PostgreSQL
* Maven, Lombok

## Быстрый запуск
1. Создайте базу данных `monitoring_db` в PostgreSQL и выполните скрипт из файла `schema.sql`.
2. Укажите логин и пароль от БД в `src/main/resources/application.properties`.
3. Запустите приложение командой:
   ```bash
   ./mvnw spring-boot:run
   ```

## Учетные записи (Basic Auth)
* **Администратор:** `admin` / `admin` (доступ ко всем эндпоинтам)
* **Пользователь API:** `user` / `user` (доступ только к просмотру статистики)

## Примеры запросов (API)

### 1. Добавление сервиса для мониторинга (только ADMIN)
```bash
curl -u admin:admin -X POST http://localhost:8080/api/admin/apps \
  -H "Content-Type: application/json" \
  -d '{"name": "Local Monitoring Service", "url": "http://localhost:8080/actuator/health"}'
```

### 2. Получение процента доступности (Uptime)
```bash
curl -u user:user "http://localhost:8080/api/stats/uptime?appId=1&from=2026-12-09T00:00:00&to=2026-12-10T00:00:00"
```

### 3. Получение периодов недоступности (Downtimes)
```bash
curl -u user:user "http://localhost:8080/api/stats/downtimes?appId=2&from=2026-12-09T00:00:00&to=2026-12-10T00:00:00"
```