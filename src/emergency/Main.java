package emergency;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DispatchCenter center = new DispatchCenter();

        System.out.println("===== CITY AMBULANCE DISPATCH SYSTEM =====");

        while (true) {
            System.out.print("\n1. Enter Call(s)  2. Run Demo  3. Exit\nChoice: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                System.out.print("How many calls? ");
                int count = 1;
                try { count = Integer.parseInt(sc.nextLine().trim()); } catch (NumberFormatException ignored) {}

                EmergencyCall[] calls = new EmergencyCall[count];
                for (int i = 0; i < count; i++) {
                    System.out.print("Call " + (i + 1) + " Location: ");
                    String loc = sc.nextLine().trim();
                    if (loc.isEmpty()) loc = "Street " + (i + 1);

                    System.out.print("Call " + (i + 1) + " Severity (Critical / Enter for Low): ");
                    String sev = sc.nextLine().trim();

                    calls[i] = sev.isEmpty() ? new EmergencyCall(loc) : new EmergencyCall(loc, sev);
                }

                for (int i = 0; i < count; i++) center.receiveCall(calls[i]);
                center.waitForIdle();
                System.out.println("\n--- All Calls Completed ---");

            } else if (choice.equals("2")) {
                runDemo();
            } else if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Enter 1, 2, or 3.");
            }
        }
        sc.close();
    }

    static void runDemo() {
        System.out.println("\n--- DEMO START ---");
        EmergencyCall.count = 1;
        DispatchCenter demo = new DispatchCenter();

        demo.receiveCall(new EmergencyCall("Market Road", "Low"));
        demo.receiveCall(new EmergencyCall("Park Lane", "Low"));
        demo.receiveCall(new EmergencyCall("Metro Station", "Critical"));
        demo.receiveCall(new EmergencyCall("Highway Cross", "Critical"));

        demo.waitForIdle();
        System.out.println("\n--- DEMO END ---");
    }
}
