package ec.edu.monster.excepciones;

public class ExcepcionMonster extends RuntimeException {

    public ExcepcionMonster(String mensaje) {
        super(mensaje);
    }

    public ExcepcionMonster(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
