package edu.utng.dao.interfaces;

import edu.utng.model.Libro;
import java.util.List;

public interface LibroDAO {

    boolean insertar(Libro libro);

    List<Libro> listar();

    boolean actualizar(Libro libro);

    boolean eliminar(int id);
}
