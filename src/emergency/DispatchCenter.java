package emergency;

public class DispatchCenter implements Dispatchable {
    public Ambulance icu = null, basic = null;
    public EmergencyCall[] queue = new EmergencyCall[50];
    public int queueCount = 0;

    public void receiveCall(EmergencyCall call) {
        System.out.println("\n[" + call.id + "] " + call.location + " (" + call.severity + " Severity)");
        try {
            dispatch(call);
        } catch (NoAmbulanceAvailableException e) {
            if (queueCount < queue.length) queue[queueCount++] = call;
            System.out.println("  -> " + e.getMessage());
            System.out.println("  -> " + call.id + " placed in waiting queue.");
        }
    }

    @Override
    public void dispatch(EmergencyCall call) throws NoAmbulanceAvailableException {
        boolean icuFree = (icu == null || !icu.isAlive());
        boolean basicFree = (basic == null || !basic.isAlive());
        boolean critical = call.severity.equalsIgnoreCase("Critical");

        if (critical && icuFree) {
            System.out.println("  -> Sent: ICU Ambulance (Priority 10, ETA: 5m)");
            (icu = new ICUAmbulance()).dispatch(call);
            return;
        }
        if (basicFree) {
            System.out.println("  -> Sent: Basic Ambulance (Priority " + (critical ? 10 : 5) + ", ETA: 12m)");
            (basic = new BasicAmbulance()).dispatch(call);
            return;
        }

        throw new NoAmbulanceAvailableException(
            (!critical && icuFree) ? "Basic busy (ICU kept for Critical)" : "All ambulances currently busy");
    }

    public void waitForIdle() {
        while (queueCount > 0 || (icu != null && icu.isAlive()) || (basic != null && basic.isAlive())) {
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            if (queueCount > 0 && !dispatchFromQueue("Critical")) {
                dispatchFromQueue("Low");
            }
        }
        try {
            if (icu != null) icu.join();
            if (basic != null) basic.join();
        } catch (InterruptedException ignored) {}
    }

    private boolean dispatchFromQueue(String priority) {
        for (int i = 0; i < queueCount; i++) {
            EmergencyCall c = queue[i];
            if (c.severity.equalsIgnoreCase(priority)) {
                try {
                    dispatch(c);
                    for (int j = i; j < queueCount - 1; j++) queue[j] = queue[j + 1];
                    queue[--queueCount] = null;
                    System.out.println("  [Queue] Rescued " + priority + " " + c.id + " from queue!");
                    return true;
                } catch (NoAmbulanceAvailableException ignored) {}
            }
        }
        return false;
    }
}
