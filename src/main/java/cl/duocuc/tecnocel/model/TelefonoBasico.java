package cl.duocuc.tecnocel.model;

import cl.duocuc.tecnocel.model.Cliente;
import cl.duocuc.tecnocel.model.Equipo;

public class TelefonoBasico extends Equipo {

    public static final String TIPO = "Teléfono básico";
    public static final int CAPACIDAD_MAXIMA = 5;
    public static final int COSTO_BASE = 15000;
    public static final int RECARGO_DOBLE_SIM = 5000;


    private String tipoTeclado;
    private int cantidadSim;


    public TelefonoBasico(Cliente cliente, String imei, String marca, String modelo, int anioFabricacion, String falla,
                          String tipoTeclado, int cantidadSim) {
        super(cliente, imei, marca, modelo, anioFabricacion, falla);
        setTipoTeclado(tipoTeclado);
        setCantidadSim(cantidadSim);
    }

    public String getTipoTeclado() {
        return tipoTeclado;
    }

    private void setTipoTeclado(String tipoTeclado) {

        if (tipoTeclado == null){
            throw new IllegalArgumentException("El teclado debe ser Físico o Táctil");
        }
        this.tipoTeclado = tipoTeclado;
    }

    public int getCantidadSim() {
        return cantidadSim;
    }

    private void setCantidadSim(int cantidadSim) {

        if (cantidadSim < 1 || cantidadSim > 2){
            throw new IllegalArgumentException("La cantidad de SIM debe ser 1 o 2");
        }
        this.cantidadSim = cantidadSim;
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
        if (cantidadSim == 2){
            return COSTO_BASE + RECARGO_DOBLE_SIM;
        }
        return COSTO_BASE;
    }
}
