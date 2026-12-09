package cl.duoc.biblioteca.dao;

import cl.duoc.biblioteca.model.MaterialBibliografico;
import java.sql.SQLException;
import java.util.List;

public interface BibliotecaDAO {

    // Inserta un nuevo Libro o Revista en la tabla MATERIAL_BIBLIOGRAFICO
    void insertar(MaterialBibliografico material) throws SQLException;

    // Actualiza los datos de un material existente buscando por su código
    void actualizar(MaterialBibliografico material) throws SQLException;

    // Elimina un registro de la base de datos según su código único
    void eliminar(String codigo) throws SQLException;

    // Obtiene la lista completa de libros y revistas registrados
    List<MaterialBibliografico> listarTodos() throws SQLException;

    // Busca materiales cuyo código o título coincidan parcialmente con el texto ingresado
    List<MaterialBibliografico> buscar(String filtro) throws SQLException;

    // Verifica si un código ya está registrado en Oracle para evitar duplicados
    boolean existeCodigo(String codigo) throws SQLException;
}