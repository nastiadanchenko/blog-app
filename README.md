# Blog Backend

Проект — REST API бэкенд для управления блогом: создание, редактирование, удаление постов и комментариев, лайки, загрузка изображений.

### Технологии
* Java 21
* Spring Framework 6.2.11 (Spring Web MVC, Spring Data JDBC)
* Jakarta Servlet API
* PostgreSQL
* Lombok
* MapStruct
* JUnit 5, Mockito
* Gradle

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
    │       └── webapp/
    │           └── WEB-INF/
    │               ├── spring/
    │               │   └── applicationContext.xml     # Конфигурация Spring контекста
    │               └── web.xml                        # Конфигурация web приложения (DispatcherServlet и др.)
    │
    └── test/                      
        ├── java/yandex/workshop/blog/
        └── resources/
            ├── test-application.yml    # Конфигурация для тесттов
            └── test-schema.sql         # SQL схема для тестирования в H2 

### Сборка

Для сборки используется Gradle.

Соберите проект:

    ./gradlew clean build


Это создаст .war файл в директории:

    build/libs/yandex-workshop-0.0.1-SNAPSHOT.war

### Запуск тестов

В проекте используются JUnit 5 и Mockito.

Запуск всех тестов:

    ./gradlew test


Результаты тестов будут доступны в:

    build/reports/tests/test/index.html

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


