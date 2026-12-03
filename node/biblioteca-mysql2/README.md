# Biblioteca con Node.js y mysql2

Ejercicio de conexión a la base de datos `biblioteca` y consulta/búsqueda de libros.
Las consultas usan `mysql2/promise`; el criterio de búsqueda se envía como parámetro.

## Preparación

Desde esta carpeta:

```powershell
npm install
Copy-Item .env.example .env
```

Edita `.env` e indica el usuario y la contraseña de MySQL. La base `biblioteca`
debe estar creada con el script `sql/biblioteca.sql` del repositorio.

## Ejecución

```powershell
npm start
npm run buscar -- "Ana López"
```

`npm start` lista todos los libros; `buscar` encuentra títulos cuyo autor
contenga el texto indicado.

## Pruebas

```powershell
npm test
```

Las pruebas unitarias no necesitan conexión a MySQL.
