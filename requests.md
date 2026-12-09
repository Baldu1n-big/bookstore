# Запити до API

Застосунок працює на `http://localhost:8080`.

## Усі книги

```bash
curl http://localhost:8080/api/books
```

## Фільтри

За жанром:

```bash
curl -G http://localhost:8080/api/books --data-urlencode "genre=Проза"
```

За діапазоном ціни:

```bash
curl "http://localhost:8080/api/books?minPrice=200&maxPrice=320"
```

Пошук за назвою (LIKE, тобто підрядок):

```bash
curl -G http://localhost:8080/api/books --data-urlencode "q=місто"
```

Якщо термінал на Windows псує кирилицю, можна передати значення вже закодованим:

```bash
curl "http://localhost:8080/api/books?genre=%D0%9F%D1%80%D0%BE%D0%B7%D0%B0"
```

## Список жанрів

```bash
curl http://localhost:8080/api/books/genres
```

## Повнотекстовий пошук

Шукає за словом (а не підрядком), з урахуванням усіх форм написання в межах конфігурації
`simple`, і сортує за релевантністю:

```bash
curl -G http://localhost:8080/api/books/search --data-urlencode "q=місто"
```

Кілька слів звужують результат (книги, де є обидва):

```bash
curl -G http://localhost:8080/api/books/search --data-urlencode "q=історичний роман"
```

## Сторінка з пагінацією і сортуванням

`page` рахується з 0, типовий `size` — 20, `sort` у форматі `поле,asc|desc`.

Перша сторінка (книги 1–5 за назвою):

```bash
curl "http://localhost:8080/api/books/page?page=0&size=5&sort=title,asc"
```

Друга сторінка (наступні 5) — ті самі параметри, лише `page=1`:

```bash
curl "http://localhost:8080/api/books/page?page=1&size=5&sort=title,asc"
```

Сторінка з фільтром за жанром і сортуванням за ціною:

```bash
curl "http://localhost:8080/api/books/page?genre=Проза&size=5&sort=price,desc"
```

## Книга за id

```bash
curl http://localhost:8080/api/books/1
```

Неіснуюча книга — 404 зі структурованим тілом:

```bash
curl -i http://localhost:8080/api/books/999
```

## Додати книгу (201)

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Ворошиловград","author":"Сергій Жадан","publisher":"Фоліо","price":340.00,"pages":448,"publishedYear":2010,"coverUrl":"/covers/voroshylovhrad.jpg","description":"Роман про повернення додому.","genre":"Проза","tags":["сучасна проза"]}'
```

Невалідне тіло — 400 з переліком проблем (порожня назва, від'ємна ціна):

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"","author":"","price":-5,"genre":""}'
```

## Оновити книгу (200, або 404 якщо такої немає)

```bash
curl -i -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Інтернат","author":"Сергій Жадан","publisher":"Meridian Czernowitz","price":399.00,"pages":336,"publishedYear":2017,"coverUrl":"/covers/internat.jpg","description":"Оновлений опис.","genre":"Проза","tags":["війна","сучасна проза"]}'
```

## Видалити книгу (204, або 404 якщо такої немає)

```bash
curl -i -X DELETE http://localhost:8080/api/books/2
```
