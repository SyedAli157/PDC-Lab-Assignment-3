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
