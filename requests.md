# Запити до API

Застосунок працює на `http://localhost:8080`.

## Усі книги

```bash
curl http://localhost:8080/api/books
```

## Книга за id

```bash
curl http://localhost:8080/api/books/1
```

## Неіснуюча книга (404)

```bash
curl -i http://localhost:8080/api/books/999
```
