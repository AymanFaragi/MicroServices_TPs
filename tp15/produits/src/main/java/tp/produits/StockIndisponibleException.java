package tp.produits;

public class StockIndisponibleException extends RuntimeException {

    public StockIndisponibleException(String message) {
        super(message);
    }
}
