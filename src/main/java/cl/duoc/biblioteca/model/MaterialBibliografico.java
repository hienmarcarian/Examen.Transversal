package cl.duoc.biblioteca.model;


public abstract class MaterialBibliografico implements Mostrable{

    private long id;                  //* AQUI COLOQUE LOS ATRIBUTOS DE NUESTRA SUPERCLASE//
    private String codigo;
    private String titulo;

    public MaterialBibliografico() {
    }

    public MaterialBibliografico(long id, String codigo, String titulo) {
        this.id = id;
        this.codigo = codigo;
        this.titulo = titulo;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {  // Doy la instruccion si esta en nullo o en blanco se da una excepcion
            throw new IllegalArgumentException("El codigo no puede ser nulo ,intente nuevamente ");
        }
            this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El título descriptivo es obligatorio y no puede estar vacío ");
        }
            this.titulo = titulo;
    }


}

