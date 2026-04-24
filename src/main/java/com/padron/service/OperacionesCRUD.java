package com.padron.service;

import java.util.List;
import java.util.Optional;

/**
 * 🔹 INTERFAZ — Define el contrato CRUD genérico.
 * Aplicación de ABSTRACCIÓN mediante interfaz.
 * Usa GENÉRICOS para reutilización: <T> es el tipo de entidad, <ID> el tipo de clave.
 *
 * Implementada por: CiudadanoService
 */
public interface OperacionesCRUD<T, ID> {

    /**
     * Crea o guarda una entidad.
     */
    void crear(T entidad);

    /**
     * Devuelve todas las entidades.
     */
    List<T> listarTodos();

    /**
     * Actualiza una entidad existente identificada por su ID.
     */
    boolean actualizar(ID id, T entidadActualizada);

    /**
     * Elimina la entidad con el ID dado.
     */
    boolean eliminar(ID id);

    /**
     * Busca una entidad por su ID.
     */
    Optional<T> buscarPorId(ID id);

    /**
     * Busca entidades cuyo texto coincida con el criterio.
     */
    List<T> buscar(String criterio);
}
