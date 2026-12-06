package cl.duocuc.tecnocel.model;

public class Estado {

    public static final String RECIBIDO = "Recibido";
    public static final String EN_DIAGNOSTICO = "En diagnóstico";
    public static final String EN_REPARACION = "En reparación";
    public static final String LISTO = "Listo";
    public static final String ENTREGADO = "Entregado";


    private String nombre;


    public Estado(String nombre) {
        setNombre(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    private void setNombre(String nombre) {

        if (nombre == null){
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        if (!nombre.equals(RECIBIDO) && !nombre.equals(EN_DIAGNOSTICO) && !nombre.equals(EN_REPARACION)
                && !nombre.equals(LISTO) && !nombre.equals(ENTREGADO)){
            throw new IllegalArgumentException("El estado no es válido");
        }
        this.nombre = nombre;
    }


    public Estado siguiente() {
        if (nombre.equals(RECIBIDO)){
            return new Estado(EN_DIAGNOSTICO);
        }
        if (nombre.equals(EN_DIAGNOSTICO)){
            return new Estado(EN_REPARACION);
        }
        if (nombre.equals(EN_REPARACION)){
            return new Estado(LISTO);
        }
        if (nombre.equals(LISTO)){
            return new Estado(ENTREGADO);
        }
        return null;
    }

    @Override
    public String toString() {
        return nombre;
    }
}