package com.example.hospitalcrud;

public class Turno {
    private int id;
    private String fecha, hora;
    public Turno(int id, String fecha, String hora) {
        this.id = id; this.fecha = fecha; this.hora = hora;
    }
    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
}
