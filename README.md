Bounded Print Queue Simulation (CMP3001)

Files:
- PrintJob.java: Ordinary and STOP job model
- BoundedPrintQueue.java: Semaphore-based bounded FIFO queue
- ClientTask.java: Client producer thread
- PrinterTask.java: Printer consumer thread
- Main.java: Simulation driver and verification

Compile: javac *.java
Run (default): java Main
Run (custom): java Main <P> <C> <K> <J> <maxProdDelayMs> <maxPrintDelayMs>
