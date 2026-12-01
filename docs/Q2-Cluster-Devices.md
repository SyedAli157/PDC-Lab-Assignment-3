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

## 2.2 Building nativempjdev.dll in Visual Studio

1. **Create the project:** open Visual Studio → **Create a new project → Empty Project (C++)**, name it `nativempjdev`, and set the platform to **x64**.
2. **Make it a DLL:** Project → Properties → *Configuration Properties → General → Configuration Type* = **Dynamic Library (.dll)**.
3. **Include directories:** *C/C++ → General → Additional Include Directories*:
   - `%JAVA_HOME%\include`
   - `%JAVA_HOME%\include\win32`
   - `%MSMPI_INC%` and `%MSMPI_INC%\x64`
4. **Link MS-MPI:**
   - *Linker → General → Additional Library Directories* = `%MSMPI_LIB64%`
   - *Linker → Input → Additional Dependencies* = add `msmpi.lib`
5. **Add the sources:** add the native C source files (`*.c`) and JNI header files (`*.h`) of the native device that come with MPJ Express (`%MPJ_HOME%\src\mpjdev\natmpjdev\lib`) to *Source Files* and *Header Files*.
6. **Build:** choose **Release | x64** → **Build Solution**. The output is `x64\Release\nativempjdev.dll`.
7. **Deploy:** copy `nativempjdev.dll` into `%MPJ_HOME%\lib`. The Java side loads it with `System.loadLibrary("nativempjdev")` when `-dev native` is used.

*Prerequisites:* Visual Studio with the "Desktop development with C++" workload, the MS-MPI SDK (`msmpisdk.msi`) and the MS-MPI runtime (`msmpisetup.exe`).

## 2.3 The machines configuration file

- A plain text file (usually called `machines`) with **one host name or IP address per line**.
- Ranks are given out in the order the hosts are listed. With `-np` larger than the number of lines, the list is reused round-robin.
- Lines starting with `#` are comments.

```
# machines
192.168.1.10
192.168.1.11
192.168.1.12
192.168.1.13
```

It is passed to the runtime with `-machinesfile machines` (default name `machines` in the current folder).

## 2.4 Managing the MPJ daemons

Every compute node runs an `mpjdaemon` that receives job requests from `mpjrun` and starts the JVMs. Administrative scripts (Linux names, run with the machines file):

| Command | What it does |
|---|---|
| `mpjboot machines` | Starts the daemon on every node in the file |
| `mpjstatus machines` | Shows whether each node's daemon is running |
| `mpjclean machines` | Kills leftover MPJ processes from crashed or stuck jobs |
| `mpjhalt machines` | Stops the daemons on all nodes |

On Windows the daemon is started on every node with `mpjdaemon.bat -boot` and stopped with `mpjdaemon.bat -halt` (as stated in MPJ Express's `README-win.txt`).

## 2.5 JVM options, application arguments and logging

- **JVM memory parameters:** `mpjrun -h` lists "...any JVM arguments...", so heap flags are written directly before the class name, e.g. `mpjrun.bat -np 4 -Xms64m -Xmx512m MyClass`. Every process's JVM then starts with that minimum (`-Xms`) and maximum (`-Xmx`) heap. (A `-J` wrapper is not accepted by 0.44: it fails with *Unrecognized option: -J*.)
- **Application arguments:** write them after the class name, e.g. `mpjrun.bat -np 4 MyClass input.txt 100`. Inside the program, `String[] appArgs = MPI.Init(args);` returns the user arguments with the MPJ runtime's own arguments removed.
- **Logging:** log levels are set in `%MPJ_HOME%\conf\mpjexpress.conf` (values `OFF` or `DEBUG`):
  - `mpjexpress.mpjrun.loglevel` – the execution script (`mpjrun`)
  - `mpjexpress.mpi.loglevel` – the core MPI library
  - `mpjexpress.mpjdaemon.loglevel` – the background daemons
  - Logs are written to `%MPJ_HOME%\logs`. Logging slows execution, so keep it `OFF` except while troubleshooting.
