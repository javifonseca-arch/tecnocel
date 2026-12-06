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

    public void setRut(String rut) {
        String limpio = rut == null ? "" : rut.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-5.");
        }
        String cuerpo = limpio.substring(0, limpio.indexOf('-'));
        if (!calcularDigitoVerificador(cuerpo).equals(limpio.substring(limpio.length() - 1))) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es correcto.");
        }
        this.rut = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    private static String calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }
}