package emergency;

public class BasicAmbulance extends Ambulance {
    public BasicAmbulance() {
        super("Basic Ambulance");
    }

    @Override
    public int responseTime() {
        return 12; // 12 mins
    }
}
