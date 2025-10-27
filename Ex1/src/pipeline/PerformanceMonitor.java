package pipeline;

public class PerformanceMonitor {
    private long start;
    private long end;
    public void start() { start = System.nanoTime(); }
    public void stop() { end = System.nanoTime(); }
    public long getDurationMs() { return (end - start) / 1_000_000; }
}
