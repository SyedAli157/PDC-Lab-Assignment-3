import mpi.MPI;

/**
 * Question 4 - Collective communication with Scatter and Gather.
 *
 * Process 0 (root) fills an array of 16 integers. MPI Scatter sends a block
 * of UNIT_SIZE (4) integers to every process. Each process doubles the
 * values it received, then MPI Gather collects all blocks back into a new
 * array at the root, which prints the final result.
 *
 * Run (multicore): mpjrun.bat -np 4 ScatterGather
 */
public class ScatterGather {

    private static final int UNIT_SIZE = 4;
    private static final int ROOT = 0;

    public static void main(String[] args) throws Exception {
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        int total = UNIT_SIZE * size;          // 16 when run with 4 processes
        int[] sendbuf = new int[total];        // only filled at the root
        int[] recvbuf = new int[UNIT_SIZE];    // each process's block
        int[] newbuf  = new int[total];        // gathered result at the root

        if (rank == ROOT) {
            for (int i = 0; i < total; i++) {
                sendbuf[i] = i + 1;
            }
            System.out.print("Process 0: original array =");
            for (int v : sendbuf) System.out.print(" " + v);
            System.out.println();
        }

        // Scatter(sendbuf, sendoffset, sendcount, sendtype,
        //         recvbuf, recvoffset, recvcount, recvtype, root)
        MPI.COMM_WORLD.Scatter(sendbuf, 0, UNIT_SIZE, MPI.INT,
                               recvbuf, 0, UNIT_SIZE, MPI.INT, ROOT);

        StringBuilder before = new StringBuilder();
        for (int i = 0; i < UNIT_SIZE; i++) {
            before.append(' ').append(recvbuf[i]);
            recvbuf[i] = recvbuf[i] * 2;       // local computation
        }
        StringBuilder after = new StringBuilder();
        for (int v : recvbuf) after.append(' ').append(v);
        System.out.println("Process " + rank + ": received" + before + " -> doubled" + after);

        // Gather(sendbuf, sendoffset, sendcount, sendtype,
        //        recvbuf, recvoffset, recvcount, recvtype, root)
        MPI.COMM_WORLD.Gather(recvbuf, 0, UNIT_SIZE, MPI.INT,
                              newbuf, 0, UNIT_SIZE, MPI.INT, ROOT);

        if (rank == ROOT) {
            System.out.print("Process 0: gathered array =");
            for (int v : newbuf) System.out.print(" " + v);
            System.out.println();
        }

        MPI.Finalize();
    }
}
