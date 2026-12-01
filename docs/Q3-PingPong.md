# Q3 – MPI Lifecycle, Communicators and Point-to-Point Ping-Pong

## 3.1 Three-stage lifecycle of an MPI program

1. **Initialise** – `MPI.Init(args)` starts the MPI environment: it connects the processes, creates `MPI.COMM_WORLD` and gives each process a rank. No other MPI call may come before it.
2. **Exchange data** – processes find out who they are (`Rank`, `Size`) and communicate with point-to-point (`Send`/`Recv`) or collective calls (`Bcast`, `Scatter`, `Gather`, …).
3. **Exit cleanly** – `MPI.Finalize()` waits for pending communication to complete and frees MPI resources. No MPI call may come after it.
