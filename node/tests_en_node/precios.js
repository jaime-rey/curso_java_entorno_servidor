function precioConIva(precio) {
    return precio * 1.21;
}

function esCaro(precio) {
    return precio > 100;
}

module.exports = { precioConIva, esCaro };