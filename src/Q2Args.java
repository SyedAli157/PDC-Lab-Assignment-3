import mpi.MPI;

/**
 * Question 2 - shows JVM heap settings and application arguments
 * received by every MPJ Express process.
 *
 * Run: mpjrun.bat -np 2 -J "-Xms64m -Xmx512m" Q2Args input.txt 100
 */
public class Q2Args {
    public static void main(String[] args) throws Exception {
        // MPI.Init returns the user's own arguments (MPJ runtime arguments removed)
        String[] appArgs = MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        long maxHeapMB = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        StringBuilder sb = new StringBuilder();
        for (String a : appArgs) sb.append(' ').append(a);

        System.out.println("Process " + rank + " of " + size
                + " | max heap = " + maxHeapMB + " MB"
                + " | app args =" + (sb.length() == 0 ? " (none)" : sb));

        MPI.Finalize();
    }
}
