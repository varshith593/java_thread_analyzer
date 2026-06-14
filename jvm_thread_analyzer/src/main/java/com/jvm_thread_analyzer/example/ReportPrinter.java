package com.jvm_thread_analyzer.example;

import java.lang.management.ThreadInfo;

public class ReportPrinter {

    public void printDashboard(DiagnosticEngine engine) {


        System.out.println("================================================================================");
        System.out.println("                       JVM LIVE THREAD TELEMETRY REPORT                         ");
        System.out.println("================================================================================");
        System.out.println("Active Thread Count     : " + engine.totalThreadsCount);
        System.out.println("Peak Thread Count       : " + engine.peakThreadsCount);
        System.out.println("\n[THREAD STATE AGGREGATION MAP]");
        System.out.println("  ► RUNNABLE        : " + engine.runnableCount);
        System.out.println("  ► TIMED_WAITING   : " + engine.timedWaitingCount);
        System.out.println("  ► WAITING         : " + engine.waitingCount);
        System.out.println("  ► BLOCKED         : " + engine.blockedCount);
        System.out.println("================================================================================\n");

        // ZONE 2: Critical Deadlock Analysis Tree
        if (engine.deadlockedThreadRecords != null && engine.deadlockedThreadRecords.length > 0) {
            System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            System.out.println("         CRITICAL FAULT: CIRCULAR DEADLOCK TRAPPED (" + engine.deadlockedThreadRecords.length + " THREADS)         ");
            System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!\n");

            for (ThreadInfo info : engine.deadlockedThreadRecords) {
                if (info == null) continue;
                System.out.println("\"" + info.getThreadName() + "\" [JVM Thread ID: " + info.getThreadId() + "]");
                System.out.println("  Status         : " + info.getThreadState());
                System.out.println("  Waiting to Lock: " + info.getLockName());
                System.out.println("  Lock Owner     : \"" + info.getLockOwnerName() + "\" (JVM Thread ID: " + info.getLockOwnerId() + ")\n");
                System.out.println("  Trace Execution Coordinates:");

                // Loop through the stack trace to show exact code lines
                StackTraceElement[] trace = info.getStackTrace();
                for (StackTraceElement element : trace) {
                    System.out.println("    at " + element.getClassName() + "." + element.getMethodName() +
                            "(" + element.getFileName() + ":" + element.getLineNumber() + ")");
                }
                System.out.println("────────────────────────────────────────────────────────────────────────────────\n");
            }
        }

        // ZONE 3: CPU
        if (engine.cpuHotspotThread != null) {
            System.out.println("[HIGH-PERFORMANCE CPU HOTSPOT INSPECTOR]");
            System.out.println("Matching JVM Thread Blueprint:");
            System.out.println("  ► Name       : \"" + engine.cpuHotspotThread.getThreadName() + "\"");
            System.out.println("  ► State      : " + engine.cpuHotspotThread.getThreadState());
            System.out.printf("  ► CPU Time   : %.2f ms\n", engine.cpuHotspotMillis);
            System.out.println("  ► Coordinate :");

            // Only print the top 3 lines of the stack trace to keep it clean
            StackTraceElement[] trace = engine.cpuHotspotThread.getStackTrace();
            int limit = Math.min(trace.length, 3);
            for (int i = 0; i < limit; i++) {
                System.out.println("                 at " + trace[i].getClassName() + "." + trace[i].getMethodName() +
                        "(" + trace[i].getFileName() + ":" + trace[i].getLineNumber() + ")");
            }
            System.out.println("================================================================================\n");
        }
    }
}