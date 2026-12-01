
import org.w3c.dom.Text;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

class Server {

    ServerSocket serverSocket;
    Socket socket;

    BufferedReader br;
    PrintWriter writer;


    public Server() {
        try {
            serverSocket = new ServerSocket(7777);

            System.out.println("Server is ready to accept connection");

            socket = serverSocket.accept();

            System.out.println("Client connected");

            br = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            writer = new PrintWriter(socket.getOutputStream(), true);

            startReading();
            startWriting();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startReading() {

        Runnable r1 = () -> {
            System.out.println("Reader started");

            try {
                while (true) {

                    String msg = br.readLine();

                    if (msg == null || msg.equalsIgnoreCase("exit")) {
                        System.out.println("Client terminated the chat");
                        break;
                    }

                    System.out.println("Client : " + msg);
                }

            } catch (IOException e) {
                System.out.println("Connection closed");
            }
        };

        new Thread(r1).start();
    }

    public void startWriting() {

        System.out.println("Writer started");

        Runnable r2 = () -> {

            BufferedReader br1 = new BufferedReader(
                    new InputStreamReader(System.in));

            try {
                while (!socket.isClosed()) {

                    String content = br1.readLine();

                    if (content == null) {
                        break;
                    }

                    writer.println(content);

                    if (content.equalsIgnoreCase("exit")) {
                        socket.close();
                        break;
                    }
                }

            } catch (IOException e) {
                System.out.println("Connection closed");
            }
        };

        new Thread(r2).start();
    }


}
