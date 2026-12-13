import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PrinterTask implements Runnable {
    private final int printerId;
    private final int maxPrintDelayMs;
    private final BoundedPrintQueue queue;
    private final List<String> completedJobs = new ArrayList<>();

    public PrinterTask(int printerId, int maxPrintDelayMs, BoundedPrintQueue queue) {
        this.printerId = printerId;
        this.maxPrintDelayMs = maxPrintDelayMs;
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                PrintJob job = queue.take();

                if (job.isStopJob()) {
                    System.out.printf("[Printer-%d] Received %s. Shutting down.%n",
                            printerId, job.getJobId());
                    break;
                }

                System.out.printf("[Printer-%d] Printing %s...%n", printerId, job.getJobId());
                if (maxPrintDelayMs > 0) {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(maxPrintDelayMs + 1));
                }

                completedJobs.add(job.getJobId());
                System.out.printf("[Printer-%d] Completed %s%n", printerId, job.getJobId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[Printer-%d] Interrupted.%n", printerId);
        }
    }

    public List<String> getCompletedJobs() {
        return completedJobs;
    }
}