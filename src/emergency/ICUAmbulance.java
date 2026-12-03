package emergency;

public class ICUAmbulance extends Ambulance {
    public ICUAmbulance() {
        super("ICU Ambulance");
    }

    @Override
    public int responseTime() {
        return 5; // 5 mins
    }
}
