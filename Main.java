import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Main {

    // Default simulation configuration constants
    private static final int DEFAULT_P_CLIENTS = 4;
    private static final int DEFAULT_C_PRINTERS = 3;
    private static final int DEFAULT_K_CAPACITY = 5;
    private static final int DEFAULT_J_JOBS_PER_CLIENT = 10;
    private static final int DEFAULT_MAX_PROD_DELAY_MS = 40;
    private static final int DEFAULT_MAX_PRINT_DELAY_MS = 70;

    public static void main(String[] args) throws InterruptedException {
        int P = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_P_CLIENTS;
        int C = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_C_PRINTERS;
        int K = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_K_CAPACITY;
        int J = args.length > 3 ? Integer.parseInt(args[3]) : DEFAULT_J_JOBS_PER_CLIENT;
        int maxProdDelay = args.length > 4 ? Integer.parseInt(args[4]) : DEFAULT_MAX_PROD_DELAY_MS;
        int maxPrintDelay = args.length > 5 ? Integer.parseInt(args[5]) : DEFAULT_MAX_PRINT_DELAY_MS;

        if (P <= 0 || C <= 0 || K <= 0 || J < 0 || maxProdDelay < 0 || maxPrintDelay < 0) {
            throw new IllegalArgumentException(
                    "Invalid parameters: P, C, K must be > 0; J and delays must be >= 0.");
        }

        System.out.printf("=== Bounded Print Queue Simulation ===%n");
        System.out.printf("Clients (P)=%d, Printers (C)=%d, Capacity (K)=%d, Jobs/Client (J)=%d%n",
                P, C, K, J);
        System.out.printf("Max Production Delay=%dms, Max Print Delay=%dms%n%n",
                maxProdDelay, maxPrintDelay);

        BoundedPrintQueue queue = new BoundedPrintQueue(K);

        ClientTask[] clientTasks = new ClientTask[P];
        Thread[] clientThreads = new Thread[P];
        for (int i = 0; i < P; i++) {
            clientTasks[i] = new ClientTask(i + 1, J, maxProdDelay, queue);
            clientThreads[i] = new Thread(clientTasks[i], "Client-" + (i + 1));
        }

        PrinterTask[] printerTasks = new PrinterTask[C];
        Thread[] printerThreads = new Thread[C];
        for (int i = 0; i < C; i++) {
            printerTasks[i] = new PrinterTask(i + 1, maxPrintDelay, queue);
            printerThreads[i] = new Thread(printerTasks[i], "Printer-" + (i + 1));
        }

        long startTime = System.currentTimeMillis();

        // Start all printers and clients
        for (Thread pt : printerThreads) {
            pt.start();
        }
        for (Thread ct : clientThreads) {
            ct.start();
        }

        // Wait for all clients to finish submitting ordinary jobs
        for (Thread ct : clientThreads) {
            ct.join();
        }

        // Enqueue exactly C stop jobs so each printer cleanly terminates after draining ordinary jobs
        for (int i = 1; i <= C; i++) {
            queue.put(PrintJob.stop(i));
        }

        // Wait for all printers to drain remaining jobs and terminate
        for (Thread pt : printerThreads) {
            pt.join();
        }

        long elapsedMs = System.currentTimeMillis() - startTime;

        // Post-join verification (safe without locks because all worker threads have terminated)
        verifyResults(P, C, J, clientTasks, printerTasks, elapsedMs);
    }

    private static void verifyResults(int P, int C, int J,
                                      ClientTask[] clientTasks,
                                      PrinterTask[] printerTasks,
                                      long elapsedMs) {
        int expectedTotal = P * J;
        List<String> allInserted = new ArrayList<>();
        for (ClientTask ct : clientTasks) {
            allInserted.addAll(ct.getInsertedJobs());
        }

        List<String> allCompleted = new ArrayList<>();
        for (PrinterTask pt : printerTasks) {
            allCompleted.addAll(pt.getCompletedJobs());
        }

        Set<String> uniqueInserted = new HashSet<>(allInserted);
        Set<String> uniqueCompleted = new HashSet<>(allCompleted);

        boolean exactCountMatch = (allInserted.size() == expectedTotal)
                && (allCompleted.size() == expectedTotal);
        boolean noDuplicates = (uniqueInserted.size() == allInserted.size())
                && (uniqueCompleted.size() == allCompleted.size());
        boolean exactSetMatch = uniqueInserted.equals(uniqueCompleted);

        System.out.printf("%n=== Verification Summary ===%n");
        System.out.printf("Elapsed Time       : %d ms%n", elapsedMs);
        System.out.printf("Expected Jobs      : %d%n", expectedTotal);
        System.out.printf("Total Inserted     : %d (Unique: %d)%n",
                allInserted.size(), uniqueInserted.size());
        System.out.printf("Total Completed    : %d (Unique: %d)%n",
                allCompleted.size(), uniqueCompleted.size());

        for (int i = 0; i < C; i++) {
            System.out.printf("  Printer-%d processed: %d jobs%n",
                    i + 1, printerTasks[i].getCompletedJobs().size());
        }

        if (exactCountMatch && noDuplicates && exactSetMatch) {
            System.out.println("STATUS             : PASS (Every job processed exactly once)");
        } else {
            System.out.println("STATUS             : FAIL (Discrepancy detected)");
            System.exit(1);
        }
    }
}