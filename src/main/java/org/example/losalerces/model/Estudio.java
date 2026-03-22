package org.example.losalerces.model;

public class Estudio {

    private int id;
    private int pacienteId;
    private String tipoEstudio;
    private String motivo;
    private String fecha;
    private String informe;
    private String carpeta;

    public Estudio(int pacienteId, String tipoEstudio, String motivo,String fecha) {
        this.pacienteId=pacienteId;
        this.tipoEstudio = tipoEstudio;
        this.motivo = motivo;
        this.fecha =fecha;
    }

    public Estudio() {

    }

    // getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getTipoEstudio() {
        return tipoEstudio;
    }

    public void setTipoEstudio(String tipoEstudio) {
        this.tipoEstudio = tipoEstudio;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getInforme() {
        return informe;
    }

    public void setInforme(String informe) {
        this.informe = informe;
    }

    public String getCarpeta() {
        return carpeta;
    }

    public void setCarpeta(String carpeta) {
        this.carpeta = carpeta;
    }
}
