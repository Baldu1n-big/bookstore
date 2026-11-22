# Запити до API

Застосунок працює на `http://localhost:8080`.

## Усі книги

```bash
curl http://localhost:8080/api/books
```

## Фільтр за жанром

```bash
curl -G http://localhost:8080/api/books --data-urlencode "genre=Проза"
```

Якщо термінал на Windows псує кирилицю, можна передати жанр уже закодованим:

```bash
curl "http://localhost:8080/api/books?genre=%D0%9F%D1%80%D0%BE%D0%B7%D0%B0"
```

## Книга за id

```bash
curl http://localhost:8080/api/books/1
```

Неіснуюча книга — 404:

```bash
curl -i http://localhost:8080/api/books/999
```

## Додати книгу (201)

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Ворошиловград","author":"Сергій Жадан","publisher":"Фоліо","price":340.00,"pages":448,"publishedYear":2010,"coverUrl":"/covers/voroshylovhrad.jpg","description":"Роман про повернення додому.","genre":"Проза"}'
```

## Оновити книгу (200, або 404 якщо такої немає)

```bash
curl -i -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Інтернат","author":"Сергій Жадан","publisher":"Meridian Czernowitz","price":399.00,"pages":336,"publishedYear":2017,"coverUrl":"/covers/internat.jpg","description":"Оновлений опис.","genre":"Проза"}'
```

## Видалити книгу (204, або 404 якщо такої немає)

```bash
curl -i -X DELETE http://localhost:8080/api/books/2
```
