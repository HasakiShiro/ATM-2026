package app;

import java.net.*;
import java.io.*;

public class Client {

    private Socket s;

    // setting up the client connection
    public Client() throws IOException { // IOException to catch for any network connection error
        // setting up the client socket and bind it to port 4999
        this.s = new Socket("localhost", 4999);
    }

    // send request message to the server
    public void sendRequest(String request, Socket s) throws IOException {
        // IOException to catch any network connection/reading/writing errors
        // allows for writing formatted text to the output stream of the socket
        PrintWriter pr = new PrintWriter(s.getOutputStream());
        pr.println(request); // write the request message to the output stream
        pr.flush(); // ensure that message is immediately sent to the server
    }

    // get reply message from the server
    public String getReply(Socket s) throws IOException {
        // input stream of socket "s" allows for reading
        // char-based input from the input stream
        InputStreamReader in = new InputStreamReader(s.getInputStream());
        // allows for reading a line of text from the input stream
        BufferedReader bf = new BufferedReader(in);
        // read a line of text from the input stream
        String str = bf.readLine();
        return str; // return the input text from server
    }

    // get the socket
    public Socket getSocket() {
        return this.s; // returns socket
    }
}