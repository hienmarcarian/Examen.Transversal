package cl.duoc.biblioteca.model;

public class Revista extends MaterialBibliografico {

    private int numeroEdicion;

    public Revista(long id, String codigo, String titulo, int numeroEdicion) {
        super(id, codigo, titulo);
        setNumeroEdicion(numeroEdicion);  // Se le coloca setnumeroedicion para que asi pase por validacion , para evitar que de numeros negativos.
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        if (numeroEdicion <= 0) {
            throw new IllegalArgumentException("El número de edición debe ser un número positivo mayor a 0.");
        }
        this.numeroEdicion = numeroEdicion;
    }

    @Override
    public String mostrarInfo() {
        return getCodigo() + " - " + getTitulo() + " - Edición " + numeroEdicion;
    }
}