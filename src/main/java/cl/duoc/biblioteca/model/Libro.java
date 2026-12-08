package cl.duoc.biblioteca.model;

public class Libro extends MaterialBibliografico {

    private int paginas;

    public Libro(long id, String codigo, String titulo, int paginas) {
        super(id, codigo, titulo);
        setPaginas(paginas);
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
            if (paginas <= 0) {
            throw new IllegalArgumentException("La cantidad de paginas a registrar debe ser mayor que 0 ,intente nuevamente");
           }
            this.paginas = paginas;{
    }
}

    @Override
    public String mostrarInfo() {
        return getCodigo() + " - " + getTitulo() + " - " + paginas + " paginas  " ; //  Sobrescritura del metodo de la interfaz Mostrable: define la acción concreta de mostrar información en String combinando los atributos heredados de MaterialBibliografico y el atributo propio de Libro
    }
}


// Se implementaron los atributos, constructores, getters y setters con validaciones (excepciones) y la sobrescritura de la interfaz Mostrable.