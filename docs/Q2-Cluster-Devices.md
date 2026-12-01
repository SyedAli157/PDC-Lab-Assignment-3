# Q2 – Cluster Execution, Device Drivers, Native Compilation and Daemons

## 2.1 MPJ Express communication devices

**niodev (Java New I/O device)**
- Written fully in Java on top of Java NIO socket channels (TCP).
- Each pair of processes keeps socket channels for reading and writing, and non-blocking selectors watch for incoming data.
- Small messages are sent eagerly; large messages use a rendezvous handshake, so the receiver allocates its buffer first.
- Portable: it runs anywhere Java runs. It is the default device for cluster mode.
- Usage: `mpjrun.bat -np 4 -dev niodev -machinesfile machines MyClass`

**hybdev (hybrid device)**
- Made for clusters whose nodes are multicore machines.
- Inside a node, processes talk through **shared memory** (the `smpdev` threads device, the same mechanism as multicore mode).
- Between nodes, it uses **niodev** sockets.
- This gives shared-memory speed for intra-node messages and still scales across the network.
- Usage: `mpjrun.bat -np 8 -dev hybdev -machinesfile machines MyClass`

**native device**
- A thin JNI layer that forwards MPJ calls to a **native MPI library** (MS-MPI on Windows, MPICH or Open MPI on Linux).
- Message passing is done by the native MPI, so it can use fast interconnects (e.g. InfiniBand) and the vendor's tuned collectives.
- Needs the JNI wrapper library (`nativempjdev.dll` on Windows, `libnativempjdev.so` on Linux) in `%MPJ_HOME%\lib`.
- Usage: `mpjrun.bat -np 4 -dev native MyClass` (the job is launched through the native MPI launcher).

| | niodev | hybdev | native |
|---|---|---|---|
| Written in | Pure Java | Pure Java | Java + C (JNI) |
| Transport | TCP sockets | Shared memory + TCP | Native MPI |
| Best for | Portable clusters | Clusters of multicore nodes | HPC with fast interconnect |
| Extra install | None | None | MPI library + DLL |
