import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.Arrays;
public class ClientServiceThread implements Runnable {

    Socket clientSocket ;
    Thread clientThread;
    String user, pass;
    public ClientServiceThread(Socket s){
        clientSocket = s;
        clientThread = new Thread(this);
        clientThread.start();
    }

    public void run(){
        try{
            PrintWriter clientPw = new PrintWriter(clientSocket.getOutputStream(),true);
            BufferedReader clientBr = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String msg;

            clientPw.println("Enter username: ");
            user = clientBr.readLine();
            clientPw.println("Enter password: ");
            pass = clientBr.readLine();

            if(isValid(user,pass)){
                clientPw.println("User " + user + " connected!");
                new ClientInfo(user, clientSocket);
                try{
                    while(!(msg = clientBr.readLine()).equals("exit")){
                        System.out.println(msg);
                        if(msg.equals("Client requested to GET")){
                            get(clientSocket,clientPw,clientBr);
                        }
                        else if(msg.equals("Client requested to POST")){
                            post(clientSocket,clientPw,clientBr);
                        }
                        else{
                            System.out.println("Client got disconnected!");
                        }
                    }
                }catch(IOException e){
                    // e.printStackTrace();
                    System.out.println("Client left the chat!");
                }
                // System.out.println("valid client");
            }
            else{
                clientPw.println("Unauthenticated");
                clientSocket.close();
                // System.out.println("Invalid client");
            }

            // System.out.println("username = " + user + "\nPassword = " + pass);

            // while(!(msg = clientBr.readLine()).equalsIgnoreCase("exit")){
            //     System.out.println("Inside infinite while loop of server");
            //     System.out.println("Server received: " + msg);
            //     clientPw.println("Server recieved: " + msg);
            //     // msg = clientBr.readLine();  
            // }

            clientSocket.close();

        }
        catch(IOException e){
            // e.printStackTrace();
        }
    }

    private boolean isValid(String username, String password){

        try{
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/client_server","zaid","abcd1234");

            PreparedStatement ps = conn.prepareStatement("SELECT * from clients WHERE username = ? AND password = ?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                return true;
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }

        return false;
    }

    private void post(Socket clientSocket, PrintWriter clientPw, BufferedReader clientBr){
        File uploadFolder = new File("./server_upload");
        if(!uploadFolder.exists()){
            new File("./server_upload").mkdir();
        }
        try{

            
            String filename = "", fileContent = "",text;

            text = clientBr.readLine();
            if(text.equals("No files available for POST")){
                System.out.println("No files uploaded");
            }
            else{
                // System.out.println("Line 108");
                String c = "";
                filename = clientBr.readLine();
                if(filename.equals("No files uploaded!")){
                    // System.out.println("Line 111");
                    System.out.println(filename);
                    
                    return;
                }
                while(!(c = clientBr.readLine()).equals(":done--")){
                    fileContent = fileContent + c + "\n";
                }
                readAndDownloadFile(filename,fileContent,clientSocket);
               
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
        
    }

    private void readAndDownloadFile(String filename,String fileContent,Socket clientSocket){
        String username;
        
        for (int i = 0; i < MultiThreadedServer.connectedClients.size(); i++) {
            // System.out.println((Object)MultiThreadedServer.connectedClients.elementAt(i));
            ClientInfo c = (ClientInfo)MultiThreadedServer.connectedClients.elementAt(i);
            if(c.clientSocket == clientSocket){
                // System.out.println("POST request from client " + c.name + " for file" + filename + " uploading content\n" + fileContent);

                username = c.name;

                File userFolder = new File("./server_upload/" + username);

                if(!userFolder.exists()){
                    userFolder.mkdir();
                }

                try{
                    File uploadFile = new File(userFolder+"/" + filename);
                    FileOutputStream fos = new FileOutputStream(uploadFile);
                    fos.write(fileContent.getBytes());
                    fos.close();
                    System.out.println("File: " + filename + " uploaded by client " + c.name );

                }
                catch(IOException e){
                    e.printStackTrace();
                }

                break;
            }
            

        }
    }

    private void get(Socket clientSocket, PrintWriter clientPw, BufferedReader clientBr) throws IOException{

        File uploadFolder = new File("./server_upload");
        if(!uploadFolder.exists()){
            clientPw.println("No Files to Download!!");

        }
        else{
            String username;
            String filename;
            int lineCount = 0;
            for (int i = 0; i < MultiThreadedServer.connectedClients.size(); i++) {

                ClientInfo c = (ClientInfo)MultiThreadedServer.connectedClients.elementAt(i);
                
                if(c.clientSocket == clientSocket){
                    username = c.name;
                    // System.out.println(username);
                    File userFolder = new File("./server_upload/" + username);

                    if(!userFolder.exists()){
                        String sendMessage;
                        sendMessage = "Client " + username + " has not uploaded any files";
                        clientPw.println(sendMessage);
                    }
                    else{
                        String sendMessage = "";
                        // System.out.println("Heree");
                        clientPw.println("Files available!");
                        // System.out.println("Line 184");
                        String[] filesArr = userFolder.list();

                    
                        clientPw.println(Arrays.toString(filesArr));
                        // System.out.println("Line 189");
                        filename = clientBr.readLine();
                        // System.out.println("Line 191 - file name = " + filename);
                        
                        if(filename.equals("Error")){
                            // System.out.println("Line 194");
                            sendMessage = "No Files Downloaded";
                            clientPw.println(sendMessage);
                        }
                        else{
                            // System.out.println("Line 197");

                            try{
                                File f = new File("./server_upload/"+username+"/"+filename);
                                BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f)));
                                String msg = "";
                                
                               int ch;
                                /*Writing file to client */
                               while((msg = br.readLine())!=null){
                                    // System.out.println("Line 207");
                                    // System.out.println("msg = " + msg);
                                    clientPw.println(msg);
                               }
                               clientPw.println("done:");
                               System.out.println("File: " + filename + " downloaded by client " + username);
                            //    System.out.println("Line 212");
                            //    System.out.println(msg);
                               
                                // clientPw.println(Integer.toString(lineCount));
                               
                                br.close();
                                
                            }catch(IOException e){
                                e.printStackTrace();
                            }

                        }

                    }

                    break;
                }
                
            }
        }
         
    }
    
}
