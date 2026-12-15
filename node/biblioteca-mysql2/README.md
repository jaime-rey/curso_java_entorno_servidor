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

## Día 19: academia

Prepara una base de pruebas aislada llamada `academia_pro` con las tablas
`alumno`, `curso` y `matricula` descritas en `sql/academia_pro.sql`, y configura
en `.env` credenciales con permiso de lectura. **Atención:** ese script contiene
`DROP DATABASE IF EXISTS academia_pro` y elimina la base existente con todos sus
datos. Revísalo y no lo ejecutes sobre una base que necesites conservar.

Desde esta carpeta, con la base de pruebas ya preparada:

```powershell
node academia_dia19.js aprobados
node academia_dia19.js suspensos
node academia_dia19.js suspensos 7
node academia_dia19.js suspensos 4
```

La primera consulta muestra alumno, curso y nota de las matrículas aprobadas
(nota igual o superior a 5). La práctica muestra las matrículas con nota
inferior al límite parametrizado (5 por defecto), su total y un mensaje si no
hay resultados. Con límite 5 muestra suspensos; con un límite superior también
puede incluir aprobados. El límite debe estar entre 0 y 10; usa punto para
decimales. Ambas consultas ordenan por nota descendente y excluyen las notas
`NULL`. Usan `academia_pro` aunque `DB_NAME` tenga otro valor y no modifican datos.

## Pruebas

```powershell
npm test
```

Las pruebas unitarias no necesitan conexión a MySQL.
