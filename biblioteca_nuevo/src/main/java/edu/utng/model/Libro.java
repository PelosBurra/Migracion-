package edu.utng.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public class Libro {

    private final IntegerProperty id;
    private final StringProperty titulo;
    private final StringProperty autor;
    private final IntegerProperty anio;

    public Libro(String titulo, String autor, int anio) {
        this.id = new SimpleIntegerProperty(0);
        this.titulo = new SimpleStringProperty(titulo);
        this.autor = new SimpleStringProperty(autor);
        this.anio = new SimpleIntegerProperty(anio);
    }

    public Libro(int id, String titulo, String autor, int anio) {
        this.id = new SimpleIntegerProperty(id);
        this.titulo = new SimpleStringProperty(titulo);
        this.autor = new SimpleStringProperty(autor);
        this.anio = new SimpleIntegerProperty(anio);
    }

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public String getTitulo() {
        return titulo.get();
    }

    public StringProperty tituloProperty() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo.set(titulo);
    }

    public String getAutor() {
        return autor.get();
    }

    public StringProperty autorProperty() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor.set(autor);
    }

    public int getAnio() {
        return anio.get();
    }

    public IntegerProperty anioProperty() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio.set(anio);
    }
}
