package com.jvm_thread_analyzer.example;

import javax.management.MBeanServerConnection;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.err.println("Execution Aborted: Missing Target Process ID (PID).");
            System.err.println("Usage Command: java -jar jvm-analyzer.jar <PID>");
            System.exit(1);
        }

        String targetPid = args[0];
        System.out.println("Initializing Diagnostic Scanner for Target PID: " + targetPid + "...\n");

        try {
            // Handshake class)
            String address = Handshake.hand(targetPid);

            if (address == null) {
                System.err.println("Failed to extract JMX address from Target PID.");
                System.exit(1);
            }

            // 3. Open the network pipeline
            MBeanServerConnection connection = pipeline.pipe(address);

            // 4. (Using your DiagnosticEngine class)
            DiagnosticEngine engine = new DiagnosticEngine();
            engine.runAnalysis(connection);

            // 5. Print the formatted data to the terminal
            ReportPrinter printer = new ReportPrinter();
            printer.printDashboard(engine);

        } catch (Exception e) {
            System.err.println("\nSystem Failure Encountered: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}