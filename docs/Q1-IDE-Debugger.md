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
