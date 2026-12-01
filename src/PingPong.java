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
        int[] counter = new int[1];

        if (rank == 0) {
            counter[0] = 0;
            System.out.println("Process 0: starting ping-pong with counter = " + counter[0]);
            while (true) {
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 1, TAG);
                System.out.println("Process 0: PING -> sent counter " + counter[0] + " to Process 1");
                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 1, TAG);
                System.out.println("Process 0: PONG <- received counter " + counter[0] + " from Process 1");
                if (counter[0] >= THRESHOLD) {
                    System.out.println("Process 0: threshold " + THRESHOLD + " reached, stopping.");
                    break;
                }
            }
        } else {
            while (true) {
                MPI.COMM_WORLD.Recv(counter, 0, 1, MPI.INT, 0, TAG);
                counter[0]++;
                System.out.println("Process 1: received, incremented counter to " + counter[0]);
                MPI.COMM_WORLD.Send(counter, 0, 1, MPI.INT, 0, TAG);
                if (counter[0] >= THRESHOLD) {
                    System.out.println("Process 1: threshold " + THRESHOLD + " reached, stopping.");
                    break;
                }
            }
        }

        // Stage 3: exit cleanly
        MPI.Finalize();
    }
}
