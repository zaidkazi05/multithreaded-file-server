import java.io.*;
import java.net.*;


public class ClientInfo {
    public String name;
    public Socket clientSocket ;

    ClientInfo(String name , Socket clientSocket){
        this.name = name;
        this.clientSocket = clientSocket;
        MultiThreadedServer.connectedClients.add(this);
        // System.out.println("Vector of connected clients = " + MultiThreadedServer.connectedClients);
    }

}
