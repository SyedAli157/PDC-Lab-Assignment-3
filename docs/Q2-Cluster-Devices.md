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
