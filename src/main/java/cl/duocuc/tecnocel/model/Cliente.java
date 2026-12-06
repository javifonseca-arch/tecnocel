package cl.duocuc.tecnocel.model;

public class Cliente {

    public static final int MAX_EQUIPOS = 3;


    private String rut;
    private String nombre;
    private String telefono;


    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    private void setRut(String rut) {

        if (rut == null || rut.length() < 9 || rut.length() > 10){
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5");
        }
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    private void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    private void setTelefono(String telefono) {

        if (telefono == null || telefono.length() != 9){
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos");
        }
        this.telefono = telefono;
    }
}