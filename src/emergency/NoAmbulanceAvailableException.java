package emergency;

public class NoAmbulanceAvailableException extends Exception {
    public NoAmbulanceAvailableException(String msg) {
        super(msg);
    }
}
