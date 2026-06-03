import java.io.*;
import java.net.*;
import java.util.Vector;

public class MultiThreadedServer {  

    public static Vector connectedClients;
    public static void main(String[] args) {
        connectedClients = new Vector();
        try{
            ServerSocket server = new ServerSocket(3333);
            while(true){
                Socket client = server.accept();
                System.out.println("Client connected!");
                new ClientServiceThread(client);

                
            }
        }
        catch(IOException e){
            
            // e.printStackTrace();
        }
    }
}
