# Project Report: Distributed Calculator

## 1. Introduction

The Distributed Calculator is a network programming application that separates the user interface from the arithmetic processing service. A client submits a calculation request to a server over a TCP connection. The server validates the request, performs the calculation, and sends a response to the client.

## 2. Objectives

- Demonstrate TCP socket programming in Java.
- Apply the client-server architectural model.
- Support concurrent client connections.
- Build graphical interfaces for both server administration and client interaction.
- Handle invalid input and arithmetic errors safely.

## 3. System architecture

The system has three logical parts:

1. **Client application:** accepts the server address, operation, and operands; sends a request and displays the response.
2. **Server application:** listens on a TCP port, accepts client sockets, and delegates each connection to a worker thread.
3. **Shared calculation engine/protocol:** defines supported arithmetic operations and the text message format exchanged over the network.

## 4. Networking concepts

- `ServerSocket` listens for incoming TCP connections.
- `Socket` represents an established client-server connection.
- `accept()` waits for a new client.
- Buffered character streams exchange UTF-8 request and response lines.
- A cached thread pool allows multiple client handlers to run concurrently.
- TCP provides reliable, ordered byte-stream delivery.

## 5. Supported operations

Addition, subtraction, multiplication, division, exponentiation, square root, percentage, and modulo. The server checks invalid operations, division/modulo by zero, negative square roots, malformed requests, and non-finite results.

## 6. Test plan

| Test | Expected result |
|---|---|
| Connect a client to a running server | Connection succeeds |
| Calculate 25 + 15 | 40 |
| Calculate 20 / 4 | 5 |
| Calculate 2 to the power 5 | 32 |
| Calculate square root of 81 | 9 |
| Divide by zero | Error message; server remains available |
| Connect two clients | Both clients can submit requests |
| Stop the server | Clients receive a connection error/disconnect |

## 7. Conclusion

The project demonstrates a practical distributed application using Java TCP sockets, concurrent server-side request handling, and graphical client/server interfaces. It can be demonstrated on one computer using the loopback address or across computers connected to the same local network.
