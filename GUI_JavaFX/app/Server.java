package app;

import java.net.*;
import java.io.*;

public class Server {

    private ServerSocket ss;
    private Socket s;

    // setting up server connection
    public Server() throws IOException { // IOException to catch for any network connection error
        // setting up the server socket and bind it to port 4999
        this.ss = new ServerSocket(4999);
        // server waits & listen to the socket for a client to make a connection request
        this.s = ss.accept();
        // to show that client is connected
        System.out.println("client connected");
    }

    // send reply message to client// send reply message to client
    public void sendReply(String reply, Socket s) throws IOException {
        // IOException to catch any network connection/reading/writing errors
        // allows for writing formatted text to the output stream of the socket
        PrintWriter pr = new PrintWriter(s.getOutputStream());
        pr.println(reply); // write the reply message to the output stream
        pr.flush(); // ensure that message is immediately sent to the client
    }

    // get server socket
    public ServerSocket getServerSocket() {
        return this.ss; // returns server socket
    }

    // get socket
    public Socket getSocket() {
        return this.s; // returns socket
    }

    // reads a request message sent by client over the given socket
    public String getRequest(Socket s) throws IOException {
        // IOException to catch any network connection/reading/writing errors
        // input stream of socket "s" allows for reading
        // char-based input from the input stream
        InputStreamReader in = new InputStreamReader(s.getInputStream());
        // allows for reading a line of text from the input stream
        BufferedReader bf = new BufferedReader(in);
        // read a line of text from the input stream
        String str = bf.readLine();
        return str; // return the input text from client
    }

    public static void main(String[] args) throws IOException {
        // IOException to catch any network connection/reading/writing errors
        // declaring an instance of the callClass object
        callClass holder = callClass.getInstance();
        Bank theBank = new Bank("DBS Bank"); // declaring bank obj
        ATM currAtm = new ATM(); // declaring ATM obj
        sqlquery sql = new sqlquery(); // declaring sql obj
        sha256 hashing = new sha256(); // declaring sha256 obj

        // setting the instances of the callClass object
        holder.setSql(sql);
        holder.setATM(currAtm);
        holder.setBank(theBank);
        holder.setHashing(hashing);

        // initializing Server
        Server s = new Server();
        // set initial condition to true to always run the server
        boolean flag = true;
        // infinite loop till exit of client
        while (flag) {
            try {
                // initialize to 0 each time
                String[] requestInfo = new String[0];
                // get the register / login / quit details from client
                String request = s.getRequest(s.getSocket());
                // split the detail into parts to store them into variables separately later on
                requestInfo = request.split(",");
                // requestType = (register / login / quit)
                String requestType = requestInfo[0]; // first element will define the request type

                // switch condition based on the request type (register/login/quit)
                switch (requestType) {
                    case "register":
                        // handle register info
                        String firstName = requestInfo[1]; // saving firstName from 2nd element in requestInfo
                        String lastName = requestInfo[2]; // saving lastName from 3rd element in requestInfo
                        String email = requestInfo[3]; // saving email from 4th element in requestInfo
                        String pin = requestInfo[4]; // saving pin from 5th element in requestInfo

                        // register new user to database after all validation has been done on GUI side
                        String generateUUID = currAtm.register(theBank, hashing, sql, firstName, lastName, email, pin);
                        // sending UUID back to client for display after successful account creation
                        s.sendReply(generateUUID, s.getSocket());
                        break;

                    case "login":
                        // handle login info
                        String uuid = requestInfo[1]; // saving uuid from 2nd element in requestInfo
                        String pw = requestInfo[2]; // saving pw from 3rd element in requestInfo

                        // cross checking with database to see if user exists (validation)
                        boolean exist = theBank.validateUser(uuid, pw, hashing);
                        // converting exist from boolean to a string for return message to client
                        String existString = String.valueOf(exist);
                        // let client know if the login details exists (sends "true"/"false")
                        s.sendReply(existString, s.getSocket());
                        break;

                    case "quit":
                        // handle quit request and set flag to false to exit loop
                        flag = false;
                        break;

                    default:
                        // default error message to be sent if there is no valid request type
                        String errorMessage = "Invalid request type: " + requestType;
                        // sending the error message back to the client
                        s.sendReply(errorMessage, s.getSocket());
                        // setting the flag to be false to exit the while loop
                        flag = false;
                        break;
                }
            } catch (IOException i) { // IOException to catch for any network connection error / input & output
                                      // operation
                // print the type of error catched
                System.out.println("IOException: " + i.getMessage());
                // set flag to false to exit the while loop
                flag = false;
            } catch (Exception e) { // general exception to catch for any type of errors
                // print the type of error catched
                System.out.println("Exception: " + e.getMessage());
                // set flag to false to exit the while loop
                flag = false;
            }
        }
    }
}