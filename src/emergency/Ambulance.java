package emergency;

// Abstract Ambulance class extending Thread and implementing Dispatchable
public abstract class Ambulance extends Thread implements Dispatchable {
    public String name;
    public EmergencyCall call;

    public Ambulance(String name) {
        this.name = name;
    }

    public abstract int responseTime();

    @Override
    public void dispatch(EmergencyCall call) {
        this.call = call;
        if (call.severity.equalsIgnoreCase("Critical")) {
            setPriority(Thread.MAX_PRIORITY); // 10
        } else {
            setPriority(Thread.NORM_PRIORITY); // 5
        }
        start();
    }

    @Override
    public void run() {
        try {
            Thread.sleep(responseTime() * 40); // Simulate travel time
        } catch (InterruptedException e) {
            System.out.println("  " + name + " interrupted.");
        }
        System.out.println("  [Arrived] " + name + " reached " + call.location + " (" + call.id + ")");
    }
}
