package com.example.hospitalcrud;

public class EventoClinico {
    private int id;
    private String fecha, descripcion, tratamiento;
    public EventoClinico(int id, String fecha, String descripcion, String tratamiento) {
        this.id = id; this.fecha = fecha; this.descripcion = descripcion; this.tratamiento = tratamiento;
    }
    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public String getTratamiento() { return tratamiento; }
}
