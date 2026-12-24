# Discussion Questions and Suggested Answers

**1. What is a distributed calculator?**  
A calculator in which the client sends arithmetic requests over a network to a server that performs the calculations and returns the results.

**2. Why is TCP used?**  
TCP provides a reliable, ordered connection-oriented byte stream, which is suitable for request/response communication.

**3. What is the role of ServerSocket?**  
It listens on a specified port and accepts incoming TCP client connections.

**4. What is the role of Socket?**  
It represents the communication endpoint used to exchange data between a client and the server.

**5. How does the server handle multiple clients?**  
It accepts each connection and submits a separate client-handling task to an executor service, allowing clients to be served concurrently.

**6. What is multithreading?**  
It is the execution of multiple threads within a process. Here it prevents one connected client from blocking all other clients while they communicate.

**7. What happens if a client divides by zero?**  
The server detects the invalid operation and sends an error response instead of terminating the server.

**8. What is the protocol used by the project?**  
A simple UTF-8 line-based protocol. A request contains a request ID, operation code, and two numeric fields separated by vertical bars.

**9. Can the client and server run on different computers?**  
Yes, if both computers can communicate over the network and the server port is reachable through the firewall.

**10. What is the difference between localhost and a LAN IP address?**  
`127.0.0.1` refers to the same computer. A LAN IP address identifies the server computer to other devices on the local network.

**11. Why is input validation important?**  
It prevents malformed or invalid requests from crashing request processing and allows meaningful error messages to be returned.

**12. Does the application store history permanently?**  
No. The current client window keeps a session history in memory. Permanent storage would require adding a database or file persistence layer.

**13. Is the communication encrypted?**  
No. The current educational implementation uses plain TCP. It should be used on a trusted lab network; a production version should add authentication and TLS encryption.
