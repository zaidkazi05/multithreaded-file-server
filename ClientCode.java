import java.io.*;
import java.net.*;

public class ClientCode {
    String fileContent;
    public static void main(String[] args) {
        try{
            Socket s = null;
            BufferedReader consoleBr = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("Enter ip of server: ");
            String ipAdd = consoleBr.readLine();
            
            s = new Socket(ipAdd,3333);
            
        
            
            
            System.out.println("Connected with the server");
            PrintWriter serverPw = new PrintWriter(s.getOutputStream(),true);
            BufferedReader serverBr = new BufferedReader(new InputStreamReader(s.getInputStream()));
            // String msg = "";
            

                
            System.out.print(serverBr.readLine());
            serverPw.println(consoleBr.readLine());
            System.out.print(serverBr.readLine());
            serverPw.println(consoleBr.readLine());
            String ch = "";
            if(serverBr.readLine().endsWith("connected!")){
                while(true){
                    // System.out.println("Line 23 of clientcode");
                    String cont = "";
                    String arrMsg = "";
                    String arr[];
                    System.out.print("1 - GET\n2 - POST\nChoose: ");
                    ch = consoleBr.readLine();
                    if(ch.equals("1")){
                        serverPw.println("Client requested to GET");
                        String msg = serverBr.readLine();
                        System.out.println(msg);
                        if(msg.equals("No Files to Download!!")){

                            
                        }
                        else if(msg.equals("Files available!")){
                            // System.out.println("Line 39");
                            String message;
                            arrMsg = serverBr.readLine();
                            // System.out.println("Line 42");
                            String fileChoosen, filename = "";
                            arrMsg = arrMsg.substring(1, arrMsg.length()-1);
                            String[] arrayOfFiles = arrMsg.split(", ");
                            // System.out.println();
                            for (int i = 0; i < arrayOfFiles.length; i++) {
                                System.out.println((i+1) + " - " + arrayOfFiles[i]);
                            }
                            System.out.println("Choose file: ");
                            fileChoosen = consoleBr.readLine();
                            // System.out.println("Line 52");
                            try{

                                fileChoosen = arrayOfFiles[Integer.parseInt(fileChoosen) - 1];
                                filename = fileChoosen;
                            }catch(ArrayIndexOutOfBoundsException e){
                                // e.printStackTrace();
                                fileChoosen = "Error";
                                serverPw.println(fileChoosen);
                                message = serverBr.readLine();
                                System.out.println(message);
                                continue;   


                            }
                            serverPw.println(fileChoosen);
                            // System.out.println("Line 61");
                            /*File reading from server */

                            while(!(message = serverBr.readLine()).equals("done:")){
                                // System.out.println("Line 65");
                                cont += message + "\n";
                                // System.out.println(message);
                                
                            }

                            if(message.equals("No Files Downloaded")){
                                System.out.println(message);

                            }
                            else{
                                // System.out.println("Line 76");
                                File downFolder = new File("./Downloads");
                                if(!downFolder.exists()){
                                    downFolder.mkdir();
                                }
                                File downFile = new File(downFolder + "/" + filename);
                                FileOutputStream fos = new FileOutputStream(downFile);
                                fos.write(cont.getBytes());
                                fos.close();
                                System.out.println("File " + filename + " downloaded");
                            }
                            

                            
                            

                            
                        }
                        // System.out.println("Line 46 of clientcode");
                        // serverPw.println("");
                        continue;

                    }
                    else if(ch.equals("2")){
                        String line, fileContent,filename = "";
                        serverPw.println("Client requested to POST");
                        File myDrive = new File("./LocalStorage");
                        if(!myDrive.exists()){
                            myDrive.mkdir();
                        }
                        String[] myFiles = myDrive.list();
                        if(myFiles.length == 0){
                            System.out.println("No files available for POST");
                            serverPw.println("No files available for POST");
                        }
                        else{
                            serverPw.println("Files are available!!");
                            System.out.println("Files available are:");
                            for (int i = 0; i < myFiles.length; i++) {
                                System.out.println((i+1)+" - " + myFiles[i]);
                            }
                            
                            System.out.println("Choose: ");
                            try{
                                filename = myFiles[Integer.parseInt(consoleBr.readLine())-1];
                                // System.out.println(filename);
                                serverPw.println(filename);
                                File chosenFile = new File("./LocalStorage/" + filename);
                                BufferedReader fileBr = new BufferedReader(new InputStreamReader(new FileInputStream(chosenFile)));
                                while((fileContent = fileBr.readLine())!=null){
                                    serverPw.println(fileContent);
                                }
                                fileBr.close(); 
                                serverPw.println(":done--");
                                System.out.println("File " + filename + " uploaded");
                                // System.out.println("Line 134");


                            }catch(ArrayIndexOutOfBoundsException | NumberFormatException |IOException e){
                                serverPw.println(filename);
                                System.out.println("No files uploaded!");
                                continue;
                            }

                        }
                        // System.out.println(serverBr.readLine());
                        // serverPw.println(consoleBr.readLine());
                        // System.out.println(serverBr.readLine());
                        // // serverPw.println("Reading contents of the file");

                        // while(!(line = consoleBr.readLine()).equalsIgnoreCase("stop")){
                        //     serverPw.println(line);
                        // }
                        // serverPw.println("stop");

                        
                    }
                    else{
                        
                        System.out.println("BYEE!!");
                        break;
                    }
                }
            }
            else{
                System.out.println("Unauthenticated");
                System.exit(0);
            }
            
        
        }
        catch(UnknownHostException ex){
            System.out.println("Invalid IP");
        }
        catch(IOException e){

            
            
            // e.printStackTrace();
        }
        

    }
}
