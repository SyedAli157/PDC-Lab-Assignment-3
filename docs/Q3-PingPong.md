# Q3 – MPI Lifecycle, Communicators and Point-to-Point Ping-Pong

## 3.1 Three-stage lifecycle of an MPI program

1. **Initialise** – `MPI.Init(args)` starts the MPI environment: it connects the processes, creates `MPI.COMM_WORLD` and gives each process a rank. No other MPI call may come before it.
2. **Exchange data** – processes find out who they are (`Rank`, `Size`) and communicate with point-to-point (`Send`/`Recv`) or collective calls (`Bcast`, `Scatter`, `Gather`, …).
3. **Exit cleanly** – `MPI.Finalize()` waits for pending communication to complete and frees MPI resources. No MPI call may come after it.

## 3.2 The six core MPI routines

| C name | MPJ Express call | Role |
|---|---|---|
| `MPI_INIT` | `MPI.Init(args)` | Starts MPI; must be called first |
| `MPI_COMM_SIZE` | `MPI.COMM_WORLD.Size()` | Number of processes in the communicator |
| `MPI_COMM_RANK` | `MPI.COMM_WORLD.Rank()` | ID of the calling process (0 … size−1) |
| `MPI_SEND` | `COMM_WORLD.Send(buf, offset, count, type, dest, tag)` | Sends a message to one process |
| `MPI_RECV` | `COMM_WORLD.Recv(buf, offset, count, type, source, tag)` | Receives a matching message (blocks until it arrives) |
| `MPI_FINALIZE` | `MPI.Finalize()` | Shuts MPI down |

## 3.3 Point-to-point vs collective communication

- **Point-to-point:** one sender and one receiver, identified by rank and tag (`Send`/`Recv`, `Isend`/`Irecv`). Used for pipelines and request/reply patterns, like the ping-pong below.
- **Collective:** *every* process in the communicator takes part in the same call (`Bcast`, `Scatter`, `Gather`, `Reduce`, `Barrier`). Used to distribute or combine data across a whole group in one step.

## 3.4 Predefined communicators

- **`MPI.COMM_WORLD`** – contains all processes started by `mpjrun`. It is the default communicator.
- **`MPI.COMM_SELF`** – contains only the calling process (size 1). It is useful for calls that need a communicator but involve only the process itself.
- **`MPI.COMM_NULL`** – an invalid "no communicator" handle. Operations that create communicators return it to processes that are not members, and it is used to check that.

## 3.5 Ping-pong design

- Runs with exactly **2 processes** (`mpjrun.bat -np 2 PingPong`). Otherwise rank 0 prints a message and both ranks finalize.
- The counter is a one-element `int[]` buffer, because MPJ sends arrays.
- **Process 0:** sets `counter[0] = 0` and then loops:
  - `Send` the counter to rank 1 (**ping**)
  - `Recv` the counter back from rank 1 (**pong**)
  - stop when `counter[0] >= 10`
- **Process 1:** loops:
  - `Recv` from rank 0
  - `counter[0]++`
  - `Send` the counter back
  - stop once the value it sent reaches 10
- Both ranks use the same tag (99) and the same stopping test, so they leave the loop in the same round. No message is left unmatched, and both call `MPI.Finalize()`.

Sequence: 0 → (P1 makes 1) → 1 → (P1 makes 2) → … → (P1 makes 10) → 10 → both stop. In total that is 10 pings and 10 pongs.
