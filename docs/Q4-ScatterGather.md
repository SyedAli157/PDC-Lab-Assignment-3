# Q4 – Collective Communication with Scatter and Gather

## 4.1 How collective communication works

A collective operation is called by **all** processes in a communicator with matching arguments. One process, the **root**, is the source or destination of the data.

- **Scatter (one-to-all):** the root's send buffer is split into equal, consecutive blocks. Block *i* goes to the receive buffer of rank *i*, and the root keeps block 0 for itself.
- **Gather (all-to-one):** the inverse. Every rank sends its block, and the root stores them one after another in rank order in its receive buffer.

So Scatter followed by Gather with the same block size returns data to the same positions at the root.

## 4.2 The nine parameters of Scatter() and Gather()

| Parameter | Meaning |
|---|---|
| `sendbuf` | Array holding the data to send (for Scatter only the root's array matters) |
| `sendoffset` | Index in `sendbuf` where sending starts |
| `sendcount` | Number of elements sent **to each process** (Scatter) or **by each process** (Gather) |
| `sendtype` | MPJ datatype of the send elements, e.g. `MPI.INT` |
| `recvbuf` | Array that receives the data (for Gather only the root's array matters) |
| `recvoffset` | Index in `recvbuf` where received data is placed |
| `recvcount` | Number of elements received **by each process** (Scatter) or **from each process** (Gather) |
| `recvtype` | MPJ datatype of the receive elements |
| `root` | Rank that sends (Scatter) or collects (Gather) the data |

## 4.3 Program design (4 processes, unit size 4)

1. `MPI.Init`; get `rank` and `size` (= 4). Then `total = UNIT_SIZE × size = 16`.
2. **Root (rank 0)** fills `sendbuf` with the 16 values 1 … 16 and prints them.
3. **Scatter:** `Scatter(sendbuf, 0, 4, MPI.INT, recvbuf, 0, 4, MPI.INT, 0)`. Rank 0 gets 1–4, rank 1 gets 5–8, rank 2 gets 9–12 and rank 3 gets 13–16.
4. **Local work:** every rank doubles its 4 values and prints before/after.
5. **Gather:** `Gather(recvbuf, 0, 4, MPI.INT, newbuf, 0, 4, MPI.INT, 0)` collects the doubled blocks into `newbuf` at the root.
6. The root prints `2 4 6 … 32`, and all ranks call `MPI.Finalize()`.
