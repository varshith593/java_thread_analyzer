package com.jvm_thread_analyzer.example;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.lang.management.ThreadInfo;
import java.lang.Thread.State;
import javax.management.MBeanServerConnection;

public class DiagnosticEngine {

    // Storage fields to hold the processed analysis results
    public int totalThreadsCount;
    public int peakThreadsCount;
    public int runnableCount;
    public int timedWaitingCount;
    public int waitingCount;
    public int blockedCount;

    // Storage for the trapped deadlock records
    public ThreadInfo[] deadlockedThreadRecords;

    // Storage for the highest CPU consumer metrics
    public ThreadInfo cpuHotspotThread;
    public double cpuHotspotMillis;

    public void runAnalysis(MBeanServerConnection pipeline) throws Exception {

        // 1. Hook up the proxy remote control using only the pipeline parameter
        ThreadMXBean remoteThreadBean = ManagementFactory.newPlatformMXBeanProxy(
                pipeline,
                ManagementFactory.THREAD_MXBEAN_NAME,
                ThreadMXBean.class
        );

        // 2. Enable deep tracking locks and performance timing metrics internally
        remoteThreadBean.setThreadContentionMonitoringEnabled(true);
        if (remoteThreadBean.isThreadCpuTimeSupported()) {
            remoteThreadBean.setThreadCpuTimeEnabled(true);
        }

        // 3. Extract the master snapshot array of all threads
        ThreadInfo[] allThreads = remoteThreadBean.dumpAllThreads(true, true);

        // Reset temporary counters before calculation
        int runnable = 0, timedWaiting = 0, waiting = 0, blocked = 0;
        long maxCpuTime = -1;
        ThreadInfo hotspotThread = null;

        // 4. Processing Loop: Aggregation and CPU Hotspot tracking
        for (ThreadInfo thread : allThreads) {
            State s = thread.getThreadState();

            if (s == State.RUNNABLE) runnable++;
            else if (s == State.TIMED_WAITING) timedWaiting++;
            else if (s == State.WAITING) waiting++;
            else if (s == State.BLOCKED) blocked++;

            // Method call to calculate CPU time consumption
            long cpuTime = remoteThreadBean.getThreadCpuTime(thread.getThreadId());
            if (cpuTime > maxCpuTime) {
                maxCpuTime = cpuTime;
                hotspotThread = thread;
            }
        }

        // 5. Compute structural deadlocks without printing
        long[] deadlockedIds = remoteThreadBean.findDeadlockedThreads();
        if (deadlockedIds != null && deadlockedIds.length > 0) {
            // Method call to fetch specific targets inside the deadlock loop and store them
            this.deadlockedThreadRecords = remoteThreadBean.getThreadInfo(deadlockedIds, true, true);
        } else {
            this.deadlockedThreadRecords = new ThreadInfo[0];
        }

        // 6. Direct variable storage mapping
        this.totalThreadsCount = allThreads.length;
        this.peakThreadsCount = remoteThreadBean.getPeakThreadCount();
        this.runnableCount = runnable;
        this.timedWaitingCount = timedWaiting;
        this.waitingCount = waiting;
        this.blockedCount = blocked;

        this.cpuHotspotThread = hotspotThread;
        this.cpuHotspotMillis = maxCpuTime / 1000000.0; // Converted from nanoseconds to milliseconds
    }
}
