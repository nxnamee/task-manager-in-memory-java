# Менеджер задач на Spring Boot и PostgreSQL

Java-приложение для создания и управления задачами через браузер. Spring Boot обслуживает веб-интерфейс, а PostgreSQL хранит задачи между перезапусками.

## Структура проекта

- `domain` — модель задачи и интерфейс хранилища;
- `core` — логика управления задачами;
- `postgres` — PostgreSQL-репозиторий, работающий через JDBC;
- `config` — настройки подключения к базе данных;
- `cli` — консольный интерфейс из предыдущих аттестаций;
- `web` — Spring MVC-контроллеры и точка входа веб-приложения;
- `src/main/resources/templates` — HTML-шаблоны Thymeleaf;
- `src/main/resources/static` — CSS веб-интерфейса.

## Требования

- JDK 17 или новее;
- Maven 3.8 или новее;
- PostgreSQL 14 или новее.

## Настройка PostgreSQL

Создайте базу данных `task_manager`. При старте приложение автоматически создаст в ней таблицу `tasks`, если её ещё нет.

Для локальной установки PostgreSQL базу можно создать командой:

```bash
createdb task_manager
```

Если база уже создана, повторно выполнять эту команду не нужно.

Приложение читает следующие переменные окружения:

- `TASK_MANAGER_DB_URL` — JDBC URL; по умолчанию `jdbc:postgresql://localhost:5432/task_manager`;
- `TASK_MANAGER_DB_USERNAME` — имя пользователя PostgreSQL;
- `TASK_MANAGER_DB_PASSWORD` — пароль пользователя PostgreSQL, если он требуется настройками сервера.

## Запуск в VS Code на macOS

Откройте терминал VS Code (**Terminal → New Terminal**) в корне проекта. Проверьте, что PostgreSQL запущен:

```bash
pg_isready
```

Задайте параметры подключения в этом же терминале. Следующая команда автоматически возьмёт имя текущего PostgreSQL-пользователя:

```bash
export TASK_MANAGER_DB_URL="jdbc:postgresql://localhost:5432/task_manager"
export TASK_MANAGER_DB_USERNAME="$(psql -d postgres -Atqc 'SELECT current_user')"
```

Если PostgreSQL требует пароль, задайте его отдельно:

```bash
export TASK_MANAGER_DB_PASSWORD="ваш-пароль"
```

Затем соберите и запустите веб-приложение:

```bash
mvn clean package
mvn spring-boot:run
```

Откройте <http://localhost:8080> в браузере. Для запуска прежней консольной версии используйте `mvn exec:java`.

Переменные `export` действуют только в текущем терминале. Если открыть новый терминал, задайте их снова. Не добавляйте пароль в Git.

Пользователю БД нужны права на создание таблиц и изменение данных. После первого запуска таблицу можно проверить так:

```bash
psql -d task_manager -c '\dt'
psql -d task_manager -c 'SELECT id, title, description, completed FROM tasks ORDER BY id;'
```

## Возможности

- добавление задачи с названием и описанием;
- просмотр списка и подробностей задачи;
- изменение задачи;
- отметка о выполнении;
- удаление задачи;
- сохранение данных в PostgreSQL между запусками;
- графическое управление задачами в браузере.

Для остановки веб-приложения нажмите `Ctrl+C` в терминале.
