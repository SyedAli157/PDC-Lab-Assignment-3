# PDC Lab – Assignment 3 (CS-426L)

**Student:** Syed Ali Haider · **Reg. No:** 247172 · **Section:** BS-CYS-F24-B
**Instructor:** Mr. Qaiser Ali · Air University, Kharian Campus

Parallel Java programs written with **MPJ Express**.

| Question | Topic | Files |
|---|---|---|
| Q1 | Eclipse setup, MPJ debugger plugin, local and remote debugging | `docs/Q1-IDE-Debugger.md` |
| Q2 | niodev / hybdev / native devices, nativempjdev.dll, cluster daemons | `docs/Q2-Cluster-Devices.md`, `config/machines` |
| Q3 | MPI lifecycle and point-to-point Ping-Pong | `src/PingPong.java` |
| Q4 | Collective Scatter and Gather | `src/ScatterGather.java` |

## Running (multicore mode, Windows)

Tested with MPJ Express 0.44 (`E:\mpj-v0_44\mpj-v0_44`) and JDK 27.

```bat
set MPJ_HOME=E:\mpj-v0_44\mpj-v0_44
set PATH=%MPJ_HOME%\bin;%PATH%
javac -cp .;%MPJ_HOME%\lib\mpj.jar -d bin src\*.java
cd bin
mpjrun.bat -np 2 PingPong
mpjrun.bat -np 4 ScatterGather
```

Or just double-click `scripts\run_q3.bat` / `scripts\run_q4.bat`.
