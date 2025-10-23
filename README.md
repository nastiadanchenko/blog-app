# Blog Backend

Проект — REST API бэкенд для управления блогом: создание, редактирование, удаление постов и комментариев, лайки, загрузка изображений.

### Технологии
* Java 21
* Spring Boot 3.5.6 (Spring Web MVC, Spring Data JDBC)
* PostgreSQL
* Lombok
* MapStruct
* JUnit 5, Mockito
* Maven

### Структура проекта
    src/
    ├── main/
    │   ├── java/yandex/workshop/blog
    │   │   ├── controller/             # Контроллеры Spring MVC (REST API endpoints)
    │   │   ├── dto/                    # Data Transfer Objects (DTO) — объекты для передачи данных между слоями
    │   │   ├── entity/                 # Spring Data JDBC сущности (Entity-классы)
    │   │   ├── repo/                   # Репозитории (CrudRepository, Query)
    │   │   └── service/                # Сервисы бизнес-логики
    │   └── resources/
    │       ├── application.yml         # Конфигурация Spring Framwork
    │       ├── schema.sql              # SQL схема для Postgres 
    │       └── data.sql                # Начальные данные для Postgres
    │
    └── test/                      
        ├── java/yandex/workshop/blog/  # Тесты для контроллеров, сервисов и репозиториев
        └── resources/
            └── test-schema.sql         # SQL схема для тестирования в H2 

### Сборка

Для сборки и упаковки используется Spring Boot Maven Plugin.

Соберите проект:

    mvn clean spring-boot:repackage


Это создаст .jar файл в директории:

    target/blog-app-0.0.1-SNAPSHOT.jar

### Запуск приложения

Запустите приложение командой:

    java -jar target/blog-app-0.0.1-SNAPSHOT.jar

или

    mvn spring-boot:run

### Запуск тестов

В проекте используются JUnit 5 и Mockito.

Запуск всех тестов:

    mvn test


Результаты тестов будут доступны в:

    target/surefire-reports/

## API

Пример контроллера: 
        
    /api/posts

### Примеры запросов

* Получить список постов 

`GET /api/posts?search={query}&pageNumber={page}&pageSize={size}`

* Получить пост по ID

`GET /api/posts/{id}`

* Создать пост


    POST /api/posts
    Content-Type: application/json
    {
    "title": "Новый пост",
    "text": "Текст поста",
    "tags": ["java", "spring"]
    }

* Редактировать пост


    PUT /api/posts/{id}
    Content-Type: application/json
    {
    "title": "Обновлённый пост",
    "text": "Новый текст",
    "tags": ["java", "spring"]
    }

* Удалить пост

`DELETE /api/posts/{id}`

* Лайкнуть пост

`POST /api/posts/{id}/likes`

* Получить комментарии поста

`GET /api/posts/{id}/comments`

* Добавить комментарий


    POST /api/posts/{id}/comments
    Content-Type: application/json
    
    {
    "postId": 1,
    "text": "Новый комментарий"
    }

* Загрузить изображение


    PUT /api/posts/{id}/image
    Content-Type: multipart/form-data

* Получить изображение поста

`GET /api/posts/{id}/image`


