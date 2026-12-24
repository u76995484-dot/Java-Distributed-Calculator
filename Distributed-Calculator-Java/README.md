# Distributed Calculator (Java Network Programming Project)

A client-server calculator built with Java Swing and TCP sockets. The client sends calculation requests to a central server; the server performs the requested operation and returns the result. The server supports multiple simultaneous clients using a cached thread pool.

## Features

- Separate Swing GUI applications for the server and client.
- TCP socket communication using a documented, line-based request/response protocol.
- Concurrent handling of multiple connected clients.
- Eight operations: addition, subtraction, multiplication, division, power, square root, percentage, and modulo.
- Input validation and clear server-side error responses (including division by zero).
- Server dashboard showing connection count and activity log.
- Client-side session history.
- Optional console server/client for cloud IDEs and environments without a graphical desktop.
- No third-party libraries required.

## Requirements

- Java Development Kit (JDK) 8 or later.
- Windows: double-click the included `.bat` files, or run the commands below in Command Prompt.
- The server and clients must be able to reach each other over TCP port `5050` (default). Allow the port through the host firewall when using separate computers.

## Run on Windows (GUI)

1. Extract the ZIP file to a normal folder (do not run the project from inside the ZIP).
2. Install a JDK if `java` and `javac` are not recognized in Command Prompt.
3. Double-click `run-server.bat`. The server dashboard opens. Keep it running and click **Start Server**.
4. Double-click `run-client.bat` to open a client window.
5. In the client, enter the server IP address and port `5050`, then click **Connect**.
   - If client and server are on the same computer, use `127.0.0.1`.
   - If they are on different computers on the same LAN, use the server computer's local IPv4 address.
6. Choose an operation, enter the required numbers, and click **Calculate**.
7. Open additional client windows to demonstrate simultaneous clients.

The first launch compiles the source code into `out/`. You can also run `build.bat` manually before starting either application.

## Run from Command Prompt

From the project folder:

```bat
build.bat
java -cp out calculator.server.ServerApp
java -cp out calculator.client.ClientApp
```

Start the server application first, then click **Start Server** in its dashboard. Start one or more client applications and connect them to the server.

## Cloud / terminal test (no GUI required)

Some browser IDEs provide a terminal but do not support desktop Swing windows. In that case, use the optional console entry points:

Terminal 1:

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out calculator.server.ConsoleServerMain 5050
```

Terminal 2 (and another terminal for a second client):

```bash
java -cp out calculator.client.ConsoleClientMain 127.0.0.1 5050
```

The GUI applications remain the main project interface. The console entry points are included only to make the TCP client-server functionality testable in headless cloud environments.

## Run the tests

On Windows, double-click `test.bat`. On Linux/macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out tests/CalculatorEngineTest.java
java -cp out CalculatorEngineTest
```

The included unit tests cover the arithmetic operations and common invalid cases.

## Network protocol

Each request is one UTF-8 text line:

```text
CALC|requestId|operation|firstNumber|secondNumber
```

Successful response:

```text
RESULT|requestId|OK|result
```

Error response:

```text
RESULT|requestId|ERROR|message
```

Supported operation codes: `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`, `POWER`, `SQRT`, `PERCENT`, `MODULO`. For `SQRT`, the second number is ignored. Percentage is calculated as `(firstNumber * secondNumber) / 100`.

## Project structure

```text
Distributed-Calculator-Java/
|-- src/
|   `-- calculator/
|       |-- common/       Shared calculation engine and TCP protocol
|       |-- server/       Multi-client TCP server and Swing dashboard
|       `-- client/       TCP client, Swing GUI, and optional console client
|-- tests/                Arithmetic unit tests
|-- out/                  Compiled class files (created by build.bat)
|-- build.bat             Compile all source files
|-- run-server.bat        Launch server GUI
|-- run-client.bat        Launch client GUI
|-- run-console-server.bat Optional headless server
|-- run-console-client.bat Optional terminal client
|-- test.bat              Compile and run unit tests
`-- README.md             Setup, operation, protocol, and testing guide
```

## Limitations / notes

- This is an educational LAN client-server application, not an internet-facing production service.
- The protocol is intentionally small and is not encrypted or authenticated. Use it on a trusted lab network only.
- The server keeps no permanent database. Client calculation history is kept in the running client window and is cleared when that window closes.
- A firewall or network policy may block inbound TCP connections; allow the server application/port when required.
