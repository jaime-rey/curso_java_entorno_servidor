const test = require('node:test');
const assert = require('node:assert');
const { precioConIva, esCaro } = require('./precios');

test('El precio de 100 con IVA es 121', () => {
    assert.strictEqual(precioConIva(100), 121);
});

test('Un precio de 250 es caro', () => {
    assert.strictEqual(esCaro(250), true);
});

test('Un precio de 12.5 no es caro', () => {
    assert.strictEqual(esCaro(12.5), false);
});

test('Un precio de 100 no es caro', () => {
    assert.strictEqual(esCaro(100), false);
});
