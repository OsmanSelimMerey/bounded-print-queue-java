import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ClientTask implements Runnable {
    private final int clientId;
    private final int jobsToProduce;
    private final int maxProdDelayMs;
    private final BoundedPrintQueue queue;
    private final List<String> insertedJobs = new ArrayList<>();

    public ClientTask(int clientId, int jobsToProduce, int maxProdDelayMs, BoundedPrintQueue queue) {
        this.clientId = clientId;
        this.jobsToProduce = jobsToProduce;
        this.maxProdDelayMs = maxProdDelayMs;
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            for (int seq = 1; seq <= jobsToProduce; seq++) {
                if (maxProdDelayMs > 0) {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(maxProdDelayMs + 1));
                }

                PrintJob job = PrintJob.ordinary(clientId, seq);
                queue.put(job);
                insertedJobs.add(job.getJobId());
                System.out.printf("[Client-%d] Inserted %s%n", clientId, job.getJobId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.printf("[Client-%d] Interrupted.%n", clientId);
        }
    }

    public List<String> getInsertedJobs() {
        return insertedJobs;
    }
}