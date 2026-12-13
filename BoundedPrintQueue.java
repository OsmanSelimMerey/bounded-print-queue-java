import java.util.concurrent.Semaphore;

public class BoundedPrintQueue {
    private final PrintJob[] buffer;
    private final int capacity;
    private int head;
    private int tail;
    private int count;

    private final Semaphore emptySlots;
    private final Semaphore filledSlots;
    private final Semaphore mutex;

    public BoundedPrintQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity K must be a positive integer.");
        }
        this.capacity = capacity;
        this.buffer = new PrintJob[capacity];
        this.head = 0;
        this.tail = 0;
        this.count = 0;

        this.emptySlots = new Semaphore(capacity, true);
        this.filledSlots = new Semaphore(0, true);
        this.mutex = new Semaphore(1, true);
    }

    public void put(PrintJob job) throws InterruptedException {
        if (job == null) {
            throw new IllegalArgumentException("Null PrintJob cannot be inserted.");
        }

        emptySlots.acquire();

        try {
            mutex.acquire();
        } catch (InterruptedException e) {
            emptySlots.release();
            throw e;
        }

        try {
            buffer[tail] = job;
            tail = (tail + 1) % capacity;
            count++;
        } finally {
            mutex.release();
        }

        filledSlots.release();
    }

    public PrintJob take() throws InterruptedException {
        filledSlots.acquire();

        try {
            mutex.acquire();
        } catch (InterruptedException e) {
            filledSlots.release();
            throw e;
        }

        PrintJob job;
        try {
            job = buffer[head];
            buffer[head] = null;
            head = (head + 1) % capacity;
            count--;
        } finally {
            mutex.release();
        }

        emptySlots.release();
        return job;
    }

    public int getCapacity() {
        return capacity;
    }
}