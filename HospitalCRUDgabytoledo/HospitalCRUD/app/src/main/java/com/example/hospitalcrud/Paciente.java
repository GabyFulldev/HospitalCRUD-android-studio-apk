package com.example.hospitalcrud;





public class Paciente {
    private int id;
    private String nombre;
    private String apellido;
    private String dni;
    private String fechaAdmision;
    private String historial;
    private String condiciones;
    private int idUsuarioRelacionado;

    public Paciente(int id, String nombre, String apellido, String dni, String fechaAdmision,
                    String historial, String condiciones, int idUsuarioRelacionado) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.fechaAdmision = fechaAdmision;
        this.historial = historial;
        this.condiciones = condiciones;
        this.idUsuarioRelacionado = idUsuarioRelacionado;
    }


    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getDni() { return dni; }
    public String getFechaAdmision() { return fechaAdmision; }
    public String getHistorial() { return historial; }
    public String getCondiciones() { return condiciones; }
    public int getIdUsuarioRelacionado() { return idUsuarioRelacionado; }
}
