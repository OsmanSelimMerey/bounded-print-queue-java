public final class PrintJob {
    public enum Type {
        ORDINARY,
        STOP
    }

    private final Type type;
    private final int clientId;
    private final int sequenceNumber;
    private final String jobId;

    private PrintJob(Type type, int clientId, int sequenceNumber, String jobId) {
        this.type = type;
        this.clientId = clientId;
        this.sequenceNumber = sequenceNumber;
        this.jobId = jobId;
    }

    public static PrintJob ordinary(int clientId, int sequenceNumber) {
        String id = "C" + clientId + "-J" + sequenceNumber;
        return new PrintJob(Type.ORDINARY, clientId, sequenceNumber, id);
    }

    public static PrintJob stop(int stopIndex) {
        return new PrintJob(Type.STOP, -1, stopIndex, "STOP-" + stopIndex);
    }

    public boolean isStopJob() {
        return this.type == Type.STOP;
    }

    public Type getType() {
        return type;
    }

    public int getClientId() {
        return clientId;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getJobId() {
        return jobId;
    }

    @Override
    public String toString() {
        return jobId;
    }
}