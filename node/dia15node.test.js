// Importa el motor de pruebas nativo incluido en Node.js
const test = require('node:test');
// Importa la herramienta de comprobaciones (equivalente a Assertions de JUnit)
const assert = require('node:assert');
// Función sencilla en Node.js que queremos poner a prueba
function sumar(a, b) {
// Devuelve la suma de ambos números
return a + b;
// Cierra la función sumar
}
// Creamos una prueba unitaria (el equivalente exacto al @Test de JUnit en Java):
// Define el nombre de la prueba y su función flecha
test('Comprobar que sumar 4 + 6 devuelve 10 en Node.js', () => {
// ¡Ojo! En Node va primero el valor REAL y después el ESPERADO (al revés que
// assertEquals)
assert.strictEqual(sumar(4, 6), 10);
// Cierra la prueba (al ejecutar 'node --test' en la terminal saldrá en verde)
});