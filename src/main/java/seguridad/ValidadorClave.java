package seguridad;

public class ValidadorClave {

    private static final int LONGITUD_MINIMA = 12;

    public boolean esValida(String clave, String cedula) {
        return clave != null
                && clave.length() >= LONGITUD_MINIMA
                && clave.chars().anyMatch(Character::isUpperCase)
                && clave.chars().anyMatch(Character::isDigit)
                && !clave.contains(cedula);
    }
}
