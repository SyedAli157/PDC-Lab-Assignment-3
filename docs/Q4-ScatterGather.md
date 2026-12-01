# Q4 – Collective Communication with Scatter and Gather

## 4.1 How collective communication works

A collective operation is called by **all** processes in a communicator with matching arguments. One process, the **root**, is the source or destination of the data.

- **Scatter (one-to-all):** the root's send buffer is split into equal, consecutive blocks. Block *i* goes to the receive buffer of rank *i*, and the root keeps block 0 for itself.
- **Gather (all-to-one):** the inverse. Every rank sends its block, and the root stores them one after another in rank order in its receive buffer.

So Scatter followed by Gather with the same block size returns data to the same positions at the root.
