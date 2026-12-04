const path = require('node:path');
const mysql = require('mysql2/promise');
const dotenv = require('dotenv');

dotenv.config({ path: path.join(__dirname, '.env') });

function createPool(database = process.env.DB_NAME || 'biblioteca') {
    const user = process.env.DB_USER;

    if (!user || user === 'TU_USUARIO') {
        throw new Error('Configura DB_USER en el archivo .env.');
    }

    return mysql.createPool({
        host: process.env.DB_HOST || 'localhost',
        port: Number(process.env.DB_PORT || 3306),
        user,
        password: process.env.DB_PASSWORD || '',
        database,
        waitForConnections: true,
        connectionLimit: 5,
        charset: 'utf8mb4'
    });
}

module.exports = { createPool };
