UserRestrictions Service
Описание
UserRestrictions Service — микросервис для хранения и управления блокировками зарегистрированных пользователей.
Микросервис отвечает за:

создание блокировки пользователя;
просмотр всех активных блокировок;
изменение типа существующей блокировки;
soft-удаление блокировки;
проверку блокировки по id пользователя через REST API.


Модель данных
В сервисе используется одна сущность — UserRestriction.
Поля сущности:

UUID id
UUID userId
BlockType blockType
boolean isActive

Поддерживаемые типы блокировок:

PARTICULAR — частичная блокировка, запрещает только выпуск новых карт
TOTAL — полная блокировка любых действий пользователя


REST API
Проверка блокировки по id пользователя
GET /api/v1/restrictions/{id}
Пример:
GET /api/v1/restrictions/11111111-1111-1111-1111-111111111111
Ответ 200 OK:
json{
"userId": "11111111-1111-1111-1111-111111111111",
"blockType": "PARTICULAR",
"blocked": true
}
Ответ 404 Not Found — если активной блокировки нет.

MVC страницы
После запуска доступны следующие страницы:

GET / — редирект на страницу входа
GET /auth — страница входа
GET /restrictions — просмотр всех активных блокировок, создание, изменение, удаление
GET /restrictions/check?userId={uuid} — проверка блокировки пользователя

Примеры:

http://localhost:8080/
http://localhost:8080/restrictions


Авторизация

Телефон: +79991234567
Пароль: admin123


Настройки подключения к БД
Подключение задаётся через env-переменные:
DB_URL=jdbc:postgresql://host.docker.internal:5432/user_restrictions_db
DB_USER=chatting
DB_PASSWORD=qwerty007

Имя базы данных
user_restrictions_db

Структура таблицы
sqlCREATE TABLE IF NOT EXISTS user_restrictions (
id         UUID        PRIMARY KEY,
user_id    UUID        NOT NULL,
block_type VARCHAR(20) NOT NULL CHECK (block_type IN ('PARTICULAR', 'TOTAL')),
is_active  BOOLEAN     NOT NULL DEFAULT true
);

Имя Docker образа
user-restrictions:1.0

Запуск
1. Создать базу данных в PostgreSQL
   sqlCREATE DATABASE user_restrictions_db;
   CREATE USER chatting WITH PASSWORD 'qwerty007';
   GRANT ALL PRIVILEGES ON DATABASE user_restrictions_db TO chatting;
   Подключиться к user_restrictions_db и создать таблицу:
   sqlCREATE TABLE IF NOT EXISTS user_restrictions (
   id         UUID        PRIMARY KEY,
   user_id    UUID        NOT NULL,
   block_type VARCHAR(20) NOT NULL CHECK (block_type IN ('PARTICULAR', 'TOTAL')),
   is_active  BOOLEAN     NOT NULL DEFAULT true
   );
2. Загрузить образ
   bashdocker load -i user-restrictions.tar
3. Запустить контейнер
   bashdocker run -d \
   --name user-restrictions \
   --env-file .env \
   -p 8080:8080 \
   user-restrictions:1.0
   Содержимое файла .env (приложен рядом с архивом):
   DB_URL=jdbc:postgresql://host.docker.internal:5432/user_restrictions_db
   DB_USER=chatting
   DB_PASSWORD=qwerty007

4. Открыть в браузере
   http://localhost:8080

Порт
Сервис работает на порту 8080.