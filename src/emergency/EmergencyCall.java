package emergency;

public class EmergencyCall {
    public static int count = 1;
    public String id, location, severity;

    public EmergencyCall(String location) {
        this(location, "Low");
    }

    public EmergencyCall(String location, String severity) {
        this.id = "Call-" + count++;
        this.location = location;
        this.severity = (severity == null || severity.trim().isEmpty()) ? "Low" : severity.trim();
    }
}
