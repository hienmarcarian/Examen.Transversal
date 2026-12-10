package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.dao.BibliotecaDAO;
import cl.duoc.biblioteca.dao.BibliotecaDAOImpl;
import cl.duoc.biblioteca.model.MaterialBibliografico;
import java.sql.SQLException;
import java.util.List;


     // Repositorio que centraliza las operaciones del catálogo bibliográfico.
     // Actúa como intermediario entre el Controller y la capa DAO.


    public class BibliotecaRepository {

        private final BibliotecaDAO bibliotecaDAO;

        public BibliotecaRepository() {
            this.bibliotecaDAO = new BibliotecaDAOImpl();
        }

        public BibliotecaRepository(BibliotecaDAO bibliotecaDAO) {
            this.bibliotecaDAO = bibliotecaDAO;
        }

        // Guarda un nuevo material validando que no sea nulo ni tenga código repetido
        public void agregarMaterial(MaterialBibliografico material) throws SQLException {
            if (material == null) {
                throw new IllegalArgumentException("El material bibliográfico no puede ser nulo.");
            }
            if (bibliotecaDAO.existeCodigo(material.getCodigo())) {
                throw new IllegalArgumentException("Ya existe un material con el código: " + material.getCodigo());
            }
            bibliotecaDAO.insertar(material);
        }

        // Actualiza un material existente
        public void actualizarMaterial(MaterialBibliografico material) throws SQLException {
            if (material == null || material.getCodigo() == null || material.getCodigo().trim().isEmpty()) {
                throw new IllegalArgumentException("Debe indicar un material válido con código para actualizar.");
            }
            bibliotecaDAO.actualizar(material);
        }

        // Elimina un material por su código
        public void eliminarMaterial(String codigo) throws SQLException {
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new IllegalArgumentException("El código del material no puede estar vacío.");
            }
            bibliotecaDAO.eliminar(codigo.trim());
        }

        // Devuelve todos los materiales del catálogo
        public List<MaterialBibliografico> obtenerTodos() throws SQLException {
            return bibliotecaDAO.listarTodos();
        }

        // Busca por texto; si viene vacío, devuelve toda la lista
        public List<MaterialBibliografico> buscarMateriales(String filtro) throws SQLException {
            if (filtro == null || filtro.trim().isEmpty()) {
                return bibliotecaDAO.listarTodos();
            }
            return bibliotecaDAO.buscar(filtro.trim());
        }

        // Verifica si el código ya está registrado en la base de datos
        public boolean verificarCodigoExistente(String codigo) throws SQLException {
            if (codigo == null || codigo.trim().isEmpty()) {
                return false;
            }
            return bibliotecaDAO.existeCodigo(codigo.trim());
        }
    }
