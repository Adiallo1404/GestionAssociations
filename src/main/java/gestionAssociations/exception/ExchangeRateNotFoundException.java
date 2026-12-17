package gestionAssociations.exception;

public class ExchangeRateNotFoundException extends IllegalStateException {
    public ExchangeRateNotFoundException(String message) {
        super(message);
    }
}
