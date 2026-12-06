package cl.duocuc.tecnocel.model;

import cl.duocuc.tecnocel.model.Cliente;
import cl.duocuc.tecnocel.model.Equipo;

public class Smartphone extends Equipo {

    public static final String TIPO = "Smartphone";
    public static final int CAPACIDAD_MAXIMA = 10;
    public static final int COSTO_BASE = 35000;
    public static final int RECARGO_IOS = 20000;
    public static final int RECARGO_ALMACENAMIENTO = 10000;


    private int almacenamientoGb;
    private String sistemaOperativo;


    public Smartphone(Cliente cliente, String imei, String marca, String modelo, int anioFabricacion, String falla,
                      int almacenamientoGb, String sistemaOperativo) {
        super(cliente, imei, marca, modelo, anioFabricacion, falla);
        setAlmacenamientoGb(almacenamientoGb);
        setSistemaOperativo(sistemaOperativo);
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    private void setAlmacenamientoGb(int almacenamientoGb) {

        if (almacenamientoGb < 32 || almacenamientoGb > 1024){
            throw new IllegalArgumentException("El almacenamiento debe estar entre 32 y 1024 GB");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    private void setSistemaOperativo(String sistemaOperativo) {

        if (sistemaOperativo == null){
            throw new IllegalArgumentException("El sistema operativo debe ser Android o iOS");
        }
        this.sistemaOperativo = sistemaOperativo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularCostoEstimado() {
        double costo = COSTO_BASE;
        if (sistemaOperativo.equals("iOS")){
            costo = costo + RECARGO_IOS;
        }
        if (almacenamientoGb >= 512){
            costo = costo + RECARGO_ALMACENAMIENTO;
        }
        return costo;
    }
}