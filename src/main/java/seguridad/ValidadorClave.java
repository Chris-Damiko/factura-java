package seguridad;

public class ValidadorClave {

    private static final int LONGITUD_MINIMA = 12;

    public boolean esValida(String clave, String cedula) {
        return clave != null
                && tieneLongitudMinima(clave)
                && tieneMayuscula(clave)
                && tieneNumero(clave)
                && noContieneCedula(clave, cedula);
    }

    private boolean tieneLongitudMinima(String clave) {
        return clave.length() >= LONGITUD_MINIMA;
    }

    private boolean tieneMayuscula(String clave) {
        return clave.chars().anyMatch(Character::isUpperCase);
    }

    private boolean tieneNumero(String clave) {
        return clave.chars().anyMatch(Character::isDigit);
    }

    private boolean noContieneCedula(String clave, String cedula) {
        return !clave.contains(cedula);
    }
}
