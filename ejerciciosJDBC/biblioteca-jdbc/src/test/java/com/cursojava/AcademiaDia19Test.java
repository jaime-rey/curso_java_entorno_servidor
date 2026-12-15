package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AcademiaDia19Test {
    private String url;
    private Connection connection;
    private ByteArrayOutputStream bytes;
    private PrintStream salida;

    @BeforeEach
    void preparar() throws Exception {
        url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL";
        connection = DriverManager.getConnection(url, "sa", "");
        bytes = new ByteArrayOutputStream();
        salida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        try (Statement s = connection.createStatement()) {
            s.execute("CREATE TABLE alumno (id_alumno INT PRIMARY KEY, nombre VARCHAR(80) NOT NULL, "
                    + "ciudad VARCHAR(50) NOT NULL, email VARCHAR(100) NOT NULL UNIQUE)");
            s.execute("CREATE TABLE curso (id_curso INT PRIMARY KEY, titulo VARCHAR(100) NOT NULL, "
                    + "horas INT NOT NULL, precio DECIMAL(8,2) NOT NULL)");
            s.execute("CREATE TABLE matricula (id_matricula INT AUTO_INCREMENT PRIMARY KEY, "
                    + "id_alumno INT NOT NULL REFERENCES alumno(id_alumno), "
                    + "id_curso INT NOT NULL REFERENCES curso(id_curso), fecha_matricula DATE NOT NULL, "
                    + "nota_final DECIMAL(4,2), UNIQUE(id_alumno, id_curso))");
            s.execute("INSERT INTO alumno VALUES (1, 'Ana', 'Sevilla', 'ana@example.test'), "
                    + "(2, 'Luis', 'Málaga', 'luis@example.test'), (3, 'Sofía', 'Cádiz', 'sofia@example.test')");
            s.execute("INSERT INTO curso VALUES (1, 'Java', 90, 250), (2, 'SQL', 60, 180), "
                    + "(3, 'Node', 80, 320), (4, 'Docker', 30, 120)");
            s.execute("INSERT INTO matricula (id_alumno, id_curso, fecha_matricula, nota_final) VALUES "
                    + "(1, 1, DATE '2026-10-01', 8.50), (1, 2, DATE '2026-10-02', 0), "
                    + "(2, 1, DATE '2026-10-03', NULL)");
        }
    }

    @AfterEach
    void cerrar() throws Exception {
        salida.close();
        connection.close();
    }

    private String texto() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private AcademiaConsola.Conexion nuevaConexion() {
        return () -> DriverManager.getConnection(url, "sa", "");
    }

    private void ejecutar(AcademiaConsola.Operacion operacion, String datos) throws SQLException {
        try (Scanner entrada = new Scanner(datos)) {
            operacion.ejecutar(entrada, salida, nuevaConexion());
        }
    }

    @Test
    void ejemplosConsultanPrecioMedioYRecuentanMatriculasPorCiudad() throws Exception {
        ejecutar(CursosSobreMediaJDBC::ejecutar, "");
        assertTrue(texto().contains("Node (80 h) -> 320,00 €"));
        assertTrue(texto().contains("Java (90 h) -> 250,00 €"));
        assertFalse(texto().contains("SQL"));
        bytes.reset();
        ejecutar(MatriculasPorCiudad::ejecutar, "Sevilla\n");
        assertTrue(texto().contains("Ana | Java | nota 8,50"));
        assertTrue(texto().contains("Ana | SQL | nota 0,00"));
        assertTrue(texto().contains("Matrículas encontradas: 2"));
        assertFalse(texto().contains("Luis"));
        bytes.reset();
        ejecutar(MatriculasPorCiudad::ejecutar, "Málaga\n");
        assertTrue(texto().contains("Luis | Java | sin nota"));
        bytes.reset();
        ejecutar(MatriculasPorCiudad::ejecutar, "' OR 1=1 --\n");
        assertTrue(texto().contains("No hay matrículas"));
        try (Statement s = connection.createStatement()) {
            s.executeUpdate("DELETE FROM matricula");
            s.executeUpdate("DELETE FROM curso");
        }
        bytes.reset();
        CursosSobreMediaJDBC.mostrar(connection, salida);
        MatriculasPorCiudad.mostrar(connection, "Cádiz", salida);
        assertTrue(texto().contains("No hay cursos"));
        assertTrue(texto().contains("No hay matrículas"));
    }

    @Test
    void notaMinimaValidaAntesDeConectarYFiltraNotasConJoin() throws Exception {
        AcademiaConsola.Conexion prohibida = () -> { throw new AssertionError("No debe abrir conexión"); };
        for (String invalida : new String[] { "-0.01", "10.01", "NaN", "", "  " }) {
            try (Scanner entrada = new Scanner(invalida + "\n")) {
                assertThrows(IllegalArgumentException.class,
                        () -> AlumnosNotaMinima.ejecutar(entrada, salida, prohibida));
            }
        }
        assertThrows(IllegalArgumentException.class, () -> AlumnosNotaMinima.mostrar(connection, null, salida));
        bytes.reset();
        ejecutar(AlumnosNotaMinima::ejecutar, "0\n");
        assertTrue(texto().contains("Ana - Java: 8,50"));
        assertTrue(texto().contains("Ana - SQL: 0,00"));
        assertTrue(texto().contains("Matrículas encontradas: 2"));
        assertTrue(texto().indexOf("Ana - Java") < texto().indexOf("Ana - SQL"));
        assertFalse(texto().contains("Luis"));
        bytes.reset();
        ejecutar(AlumnosNotaMinima::ejecutar, "10\n");
        assertTrue(texto().contains("No hay matrículas"));
    }

    @Test
    void matricularUsaFechaActualMuestraNotasYPropagaRestricciones() throws Exception {
        ejecutar(MatricularAlumno::ejecutar, "1\n3\n");
        assertTrue(texto().contains("Matrícula insertada."));
        assertTrue(texto().contains("Node: Sin nota"));
        assertTrue(texto().contains("Java: 8,50"));
        assertTrue(texto().contains("SQL: 0,00"));
        try (Statement s = connection.createStatement();
                ResultSet rs = s.executeQuery("SELECT fecha_matricula, nota_final FROM matricula "
                        + "WHERE id_alumno = 1 AND id_curso = 3")) {
            assertTrue(rs.next());
            assertEquals(LocalDate.now(), rs.getDate(1).toLocalDate());
            assertEquals(null, rs.getBigDecimal(2));
        }
        assertThrows(SQLException.class, () -> MatricularAlumno.matricular(connection, 1, 3, salida));
        assertThrows(SQLException.class, () -> MatricularAlumno.matricular(connection, 99, 3, salida));
    }

    @Test
    void boletinCalculaMediaSoloDeNotasYReconoceAusenciasYEmailLiteral() throws Exception {
        ejecutar(BoletinAlumno::ejecutar, "ana@example.test\n");
        assertTrue(texto().contains("Boletín de ANA"));
        assertTrue(texto().contains("Media: 4,25"));
        bytes.reset();
        ejecutar(BoletinAlumno::ejecutar, "luis@example.test\n");
        assertTrue(texto().contains("Java: Sin nota"));
        assertTrue(texto().contains("Media: sin notas"));
        bytes.reset();
        ejecutar(BoletinAlumno::ejecutar, "sofia@example.test\n");
        assertTrue(texto().contains("Sin matrículas"));
        assertTrue(texto().contains("Media: sin notas"));
        bytes.reset();
        ejecutar(BoletinAlumno::ejecutar, "' OR 1=1 --\n");
        assertTrue(texto().contains("No existe un alumno"));
        assertFalse(texto().contains("Boletín de"));
    }

    @Test
    void ponerNotaActualizaSoloLaMatriculaIndicadaYValida() throws Exception {
        ejecutar(PonerNota::ejecutar, "2\n1\n10\n");
        assertTrue(texto().contains("Nota actualizada"));
        bytes.reset();
        BoletinAlumno.mostrar(connection, "luis@example.test", salida);
        assertTrue(texto().contains("Media: 10,00"));
        bytes.reset();
        PonerNota.actualizar(connection, 1, 3, 0, salida);
        assertTrue(texto().contains("No existe esa matrícula"));
        assertThrows(IllegalArgumentException.class,
                () -> PonerNota.actualizar(connection, 1, 1, 11, salida));
        try (Statement s = connection.createStatement();
                ResultSet rs = s.executeQuery("SELECT nota_final FROM matricula WHERE id_alumno=1 AND id_curso=1")) {
            assertTrue(rs.next());
            assertEquals(new BigDecimal("8.50"), rs.getBigDecimal(1));
        }
    }

    @Test
    void entradasInvalidasNoAbrenConexion() {
        AcademiaConsola.Conexion prohibida = () -> { throw new AssertionError("No debe abrir conexión"); };
        for (String datos : new String[] { "abc\n", "0\n", "-1\n", "" }) {
            try (Scanner entrada = new Scanner(datos)) {
                assertThrows(IllegalArgumentException.class,
                        () -> MatricularAlumno.ejecutar(entrada, salida, prohibida));
            }
        }
        try (Scanner entrada = new Scanner("1\n2\n-1\n")) {
            assertThrows(IllegalArgumentException.class, () -> PonerNota.ejecutar(entrada, salida, prohibida));
        }
        try (Scanner entrada = new Scanner("1\n2\n7,5\n")) {
            assertThrows(IllegalArgumentException.class, () -> PonerNota.ejecutar(entrada, salida, prohibida));
        }
        try (Scanner entrada = new Scanner("\n")) {
            assertThrows(IllegalArgumentException.class, () -> BoletinAlumno.ejecutar(entrada, salida, prohibida));
        }
    }
}
