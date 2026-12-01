import mpi.MPI;

/**
 * Question 3 - Point-to-Point Ping-Pong using MPJ Express.
 *
 * Process 0 creates an integer counter (starting at 0) and sends it to
 * Process 1. Process 1 receives it, adds 1, and sends it back. The two
 * processes keep passing the counter until it reaches THRESHOLD (10),
 * then both leave the loop and call MPI.Finalize().
 *
 * Run (multicore): mpjrun.bat -np 2 PingPong
 */
public class PingPong {

    private static final int THRESHOLD = 10;
    private static final int TAG = 99;

    public static void main(String[] args) throws Exception {
        // Stage 1: initialise the MPI environment
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        if (size != 2) {
            if (rank == 0) {
                System.out.println("PingPong needs exactly 2 processes (got " + size + ").");
            }
            MPI.Finalize();
            return;
        }

        // Stage 2: exchange data
    }}
