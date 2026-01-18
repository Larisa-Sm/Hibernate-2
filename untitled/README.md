# Анализ проблем в структуре базы данных "movie"

База данных "movie" (основанная на стандартной Sakila) содержит несколько проблемных мест, которые могут повлиять на целостность данных, производительность и удобство разработки.

## 🚨 Обнаруженные проблемы

### 1. Отсутствие FOREIGN KEY в таблице film_text
**Проблема**: В таблице `film_text` поле `film_id` не имеет явного FOREIGN KEY на таблицу `film(film_id)`.
**Риск**: Нарушение ссылочной целостности - можно удалить фильм из таблицы `film`, но его описание останется в `film_text`.
**Решение**:
```sql
ALTER TABLE film_text 
ADD FOREIGN KEY (film_id) REFERENCES film(film_id) ON DELETE CASCADE;
2. Несоответствие типа данных YEAR в маппинге Hibernate
Проблема: Поле release_year в таблице film имеет тип YEAR, что вызывает ошибки при маппинге в Hibernate.
Риск: Ошибка Schema-validation: wrong column type encountered.
Решение: В Entity-классе Film.java использовать:

java
@Column(name = "release_year", columnDefinition = "YEAR")
private Year releaseYear;
3. Неоптимальный тип CHAR вместо VARCHAR
Проблема: В таблице language поле name имеет тип CHAR(20), хотя для строк переменной длины правильнее VARCHAR(20).
Риск: CHAR всегда занимает 20 байт (дополняется пробелами), что неэффективно для хранения.
Решение:

sql
ALTER TABLE language MODIFY name VARCHAR(20) NOT NULL;
4. Ограничение суммы платежа DECIMAL(5,2)
Проблема: Поле amount в таблице payment ограничено DECIMAL(5,2) (максимум 999.99).
Риск: Недостаточно для дорогих прокатов, акционных предложений или накопленных долгов.
Решение:

sql
ALTER TABLE payment MODIFY amount DECIMAL(10,2) NOT NULL;
5. Отсутствие индексов для часто используемых запросов
Проблема: Нет индексов для ускорения поиска по часто используемым полям.
Риск: Медленная работа при росте объема данных.
Решение:

sql
CREATE INDEX idx_rental_customer_date ON rental(customer_id, rental_date);
CREATE INDEX idx_payment_customer_date ON payment(customer_id, payment_date);
CREATE INDEX idx_film_title ON film(title);
6. Неоптимальные типы данных для ключей
Проблема: Использование SMALLINT UNSIGNED для первичных ключей (film_id, actor_id и др.).
Риск: Максимальное значение 65535 может быть недостаточно для большой базы.
Решение:

sql
ALTER TABLE film MODIFY film_id INT UNSIGNED AUTO_INCREMENT;
ALTER TABLE actor MODIFY actor_id INT UNSIGNED AUTO_INCREMENT;
7. Хранение изображений в BLOB
Проблема: В таблице staff поле picture имеет тип BLOB.
Риск: Замедление работы БД, увеличение размера, сложности с кэшированием.
Рекомендация: Хранить путь к файлу на диске, а не само изображение.

🔧 Рекомендации по приоритету исправления
Приоритет 1 (критично для целостности):
Добавить FOREIGN KEY для film_text.film_id

Исправить тип DECIMAL(5,2) на DECIMAL(10,2) в таблице payment

Приоритет 2 (для производительности):
Добавить индексы для часто используемых запросов

Изменить CHAR(20) на VARCHAR(20) в таблице language

Приоритет 3 (оптимизация):
Расширить типы ключей с SMALLINT на INT

Вынести изображения из БД в файловую систему

📊 SQL для проверки проблем
sql
-- Проверить отсутствующие FOREIGN KEY
SELECT TABLE_NAME, COLUMN_NAME, CONSTRAINT_NAME, REFERENCED_TABLE_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'movie' AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Проверить проблемные типы данных
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, COLUMN_TYPE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'movie' 
AND DATA_TYPE IN ('char', 'year', 'decimal', 'tinyint', 'smallint');
📌 Заключение
Предложенные изменения не нарушат существующую логику приложения, но значительно улучшат надежность, производительность и удобство поддержки базы данных "movie".`