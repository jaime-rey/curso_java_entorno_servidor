package com.cursojava.tiendajdbc.repositorio;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.cursojava.tiendajdbc.modelo.Producto;

// Contrato de acceso a datos para la tabla producto. La capa de servicio
// y las apps de consola dependen de esta interfaz, nunca de una implementación
// concreta. La impl por defecto es JdbcProductoRepository; los tests pueden
// inyectar un fake en memoria sin tocar ni el servicio ni las apps.
public interface ProductoRepository {

    boolean insertar(Producto p);

    List<Producto> listarTodos();

    Producto buscarPorId(int id);

    Map<Integer, Producto> buscarPorIds(Collection<Integer> ids);

    boolean actualizar(Producto p);

    boolean eliminar(int id);

    List<Producto> buscarPorNombre(String nombre);

    List<Producto> listarConStockBajo(int umbral);

    boolean actualizarStock(int id, int nuevoStock);

    int contarTotalProductos();
}
