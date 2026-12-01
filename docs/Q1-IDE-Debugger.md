# Q1 – IDE Setup, Debugger Plugin, and Multicore / Remote Debugging

## 1.1 System prerequisites

- **Java Development Kit (JDK)** – used to compile and run MPJ programs. On this machine the JDK is at `E:\oracleJdk-27` and `JAVA_HOME` points to it.
- **MPJ Express** – the Java message-passing library (version 0.44 here, at `E:\mpj-v0_44\mpj-v0_44`). The `MPJ_HOME` environment variable must point to this folder, and `%MPJ_HOME%\bin` must be on `PATH` so `mpjrun.bat` can be found.
- **Eclipse IDE for Java Developers** – the IDE in which the program is written, run and debugged (`E:\eclipse-java-2026-09-R-win32-x86_64\eclipse`).
- **MPJ Express Debugger plugin** – `MPJ_Express_Debugger_1.0.0.jar`, which adds the *MPJ Express Application* launch type to Eclipse.
- **Administrator rights** – Eclipse must be able to write to its own install folder and open debug sockets, so it is started as Administrator.

## 1.2 Installing the MPJ Express Debugger plugin

1. Unpack `mpj_debugger-v_1.0.0.zip`. It contains the folder `MPJ_Express_Debugger` with the file `MPJ_Express_Debugger_1.0.0.jar`.
2. Copy `MPJ_Express_Debugger_1.0.0.jar` into the `plugins` folder of the Eclipse installation (`...\eclipse\plugins`).
3. Close Eclipse if it is open. Right-click `eclipse.exe` and choose **Run as administrator** so the new plugin is registered.
4. Open **Run → Run Configurations…**. If the install worked, **MPJ Express Application** appears in the list of launch types on the left.

## 1.3 Creating the Java project and linking mpj.jar

1. **File → New → Java Project**, name it (e.g. `PDC_Assignment3`) and click Finish.
2. Right-click the project → **Build Path → Configure Build Path… → Libraries → Classpath → Add External JARs…**
3. Browse to `%MPJ_HOME%\lib\mpj.jar` (`E:\mpj-v0_44\mpj-v0_44\lib\mpj.jar`) and click **Apply and Close**.
4. Add the classes (`PingPong.java`, `ScatterGather.java`) to the `src` folder. The `import mpi.*;` statements now resolve.

## 1.4 Multicore run configuration

1. **Run → Run Configurations…**, right-click **MPJ Express Application → New Configuration**.
2. **Main** tab: select the project and the main class (e.g. `PingPong`).
3. **MPJ Express** tab:
   - *MPJ_HOME / environment path*: `E:\mpj-v0_44\mpj-v0_44`
   - *Number of processes*: `2` for PingPong, `4` for ScatterGather
   - *Device*: `multicore`
4. Click **Apply → Run**. The Console shows `MPJ Express (0.44) is started in the multicore configuration`, followed by the program output.

In multicore mode every MPJ process runs as a Java thread inside a single JVM, and messages are passed through shared memory.

## 1.5 Local debugging workflow

1. Open the same configuration and go to the **MPJ Parameters** tab. Click **Add** and enter the debug port parameter with **value = 8000**. This is the same as `mpjrun`'s `-debug` option (`mpjrun -h` shows its default, 24500). The runtime then opens a JDWP debug socket starting at port 8000.
2. Place breakpoints by double-clicking the left margin of the editor, e.g. on the `Send` and `Recv` lines of `PingPong`.
3. Start with **Run → Debug Configurations → Debug** (or the bug icon). Eclipse asks to switch to the **Debug Perspective**. Accept.
4. The **Debug** view lists one thread per MPJ process (rank 0, rank 1, …). Selecting a thread shows its own call stack, and the **Variables** view shows that rank's values (e.g. `rank`, `counter[0]`).
5. Step through the selected process:
   - **Step Into (F5)** – enter the method on the current line (e.g. into `Send`).
   - **Step Over (F6)** – run the current line and stop at the next one.
   - **Step Return (F7)** – finish the current method and return to the caller.
   - **Resume (F8)** – run to the next breakpoint.

This lets you watch, for example, rank 1 waiting inside `Recv` while rank 0 is stopped before its `Send`.

## 1.6 Remote debugging: multicore vs. cluster mode

| | Multicore mode | Cluster (distributed) mode |
|---|---|---|
| Where processes run | Threads in one JVM on the local host | Separate JVMs on different nodes |
| How the debugger connects | One socket on the host, e.g. `localhost:8000` | One debug port per node/process, attached to `host:port` |
| What tells MPJ where to run | `-dev multicore`, no hosts file | A configuration (machines) file listing node names/IPs, plus `-dev niodev` or `hybdev` |
| Eclipse setup | *Remote Java Application* → host `localhost`, port `8000` | One *Remote Java Application* per node → that node's IP and port |
| Daemons | Not needed | `mpjdaemon` must be running on every node |

In cluster mode the MPJ daemons on each node start the processes. Each JVM is started with a JDWP agent on the debug port, and Eclipse attaches to each one.

## 1.7 Fixing working-directory / state partition errors in cluster mode

In cluster mode the daemon on each node starts the JVM in a working directory and loads the class files from there. If the path that exists on the head node does not exist on the other nodes, the processes fail to start or the job ends partly started (a *partitioned* state where some ranks run and others don't). To fix this:

- Put the compiled classes in the **same absolute path on every node**, or use a shared folder (NFS/SMB) that all nodes mount at the same path.
- Pass the directory explicitly with `mpjrun -wdir <path>` so every daemon uses it.
- Clear leftover processes from the failed run with `mpjclean machines` (or restart the daemons with `mpjhalt` / `mpjboot`), then run again.
- Check that every node in the machines file is reachable and that its daemon is up (`mpjstatus machines`).
