package cl.duocuc.tecnocel.model;

import cl.duocuc.tecnocel.model.Estado;

import java.time.Year;

public abstract class Equipo {

    public static final int ANIO_MINIMO = 2010;

    private int id;
    private String imei;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private String falla;
    private Estado estado = new Estado(Estado.RECIBIDO);
    private Cliente cliente;

    protected Equipo(Cliente cliente, String imei, String marca, String modelo, int anioFabricacion, String falla) {
        setCliente(cliente);
        setImei(imei);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setFalla(falla);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getImei() {
        return imei;
    }

    private void setImei(String imei) {
        if (imei == null || !imei.trim().matches("\\d{15}")) {
            throw new IllegalArgumentException("El IMEI debe tener exactamente 15 dígitos.");
        }
        this.imei = imei.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        int anioActual = Year.now().getValue();
        if (anioFabricacion < ANIO_MINIMO || anioFabricacion > anioActual) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public String getFalla() {
        return falla;
    }

    public void setFalla(String falla) {
        if (falla == null || falla.isBlank()) {
            throw new IllegalArgumentException("La descripción de la falla no puede estar vacía.");
        }
        this.falla = falla.trim();
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El equipo debe pertenecer a un cliente.");
        }
        this.cliente = cliente;
    }
    public boolean estaEntregado() {
        return estado.getNombre().equals(Estado.ENTREGADO);
    }

    public void validarModificable() {
        if (estaEntregado()) {
            throw new IllegalStateException(
                    "Un equipo en estado Entregado no puede editarse ni eliminarse.");
        }
    }

    public void avanzarEstado() {
        Estado siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new IllegalStateException("El equipo ya fue entregado.");
        }
        estado = siguiente;
    }

    public abstract String getTipo();

    public abstract int getCapacidadMaxima();

    public abstract double calcularCostoEstimado();
}