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
    }}
