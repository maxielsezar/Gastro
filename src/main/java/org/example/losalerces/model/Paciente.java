package org.example.losalerces.model;

public class Paciente {
    private int id;
    private String nombre;
    private String apellido;
    private int edad;
    private String obraSocial;

    public Paciente() {
    }

    public Paciente(int id, String nombre, String apellido, int edad, String obraSocial) {
        this.id=id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.obraSocial = obraSocial;
    }

    public Paciente(String nombre, String apellido, int edad, String obraSocial) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.obraSocial = obraSocial;
    }

    //getter
    public int getId() {
        return this.id;
    }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public int getEdad() {
        return edad;
    }
    public String getObraSocial() {
        return obraSocial;
    }

    //setter
    public void setId(int id) {
        this.id = id;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }
    public void setEdad(int edad) {
        this.edad = edad;
    }
    public void setObraSocial(String obraSocial) {
        this.obraSocial = obraSocial;
    }


}
