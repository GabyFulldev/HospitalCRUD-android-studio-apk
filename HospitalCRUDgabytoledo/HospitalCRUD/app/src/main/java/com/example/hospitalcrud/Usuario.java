package com.example.hospitalcrud;


public class Usuario {
    private int id;
    private String username;
    private String password;
    private String tipo; // "doctor" o "paciente"

    public Usuario(int id, String username, String password, String tipo) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getTipo() { return tipo; }
}
