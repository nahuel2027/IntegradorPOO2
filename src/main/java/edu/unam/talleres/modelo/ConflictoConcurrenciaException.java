package edu.unam.talleres.modelo;

public class ConflictoConcurrenciaException extends RuntimeException {

    public ConflictoConcurrenciaException(String message) {
        super(message);
    }
}
