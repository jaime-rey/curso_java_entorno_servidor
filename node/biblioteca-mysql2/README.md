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

Para la práctica 10 del día 18, crea antes `tienda_estadisticas` con el script
`sql/dia18.sql` (su primera sentencia borra esa base si ya existe) y ejecuta:

```powershell
node informe_dia18.js
```

El informe usa las credenciales de `.env`, pero se conecta a `tienda_estadisticas`
independientemente del valor de `DB_NAME`.

## Pruebas

```powershell
npm test
```

Las pruebas unitarias no necesitan conexión a MySQL.
