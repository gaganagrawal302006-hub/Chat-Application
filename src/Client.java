
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client extends JFrame {

    Socket socket;

    BufferedReader br;
    PrintWriter writer;

    private JLabel heading = new JLabel("Client Area");
    private JTextArea messageArea = new JTextArea();
    private JTextField messageInput = new JTextField();
    private Font font = new Font("Roboto", Font.BOLD, 20);

    public Client() {

        try {
            System.out.println("Sending request to server");

            socket = new Socket("127.0.0.1", 7777);

            System.out.println("Connection done");

            br = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            writer = new PrintWriter(socket.getOutputStream(), true);

            createGUI();
            handleEvents();
            startReading();

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null, "Unable to connect to server");
        }
    }

    private void handleEvents() {

        messageInput.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                String contentToSend = messageInput.getText().trim();

                if (contentToSend.isEmpty()) {
                    return;
                }

                messageArea.append("Me : " + contentToSend + "\n");

                writer.println(contentToSend);

                messageInput.setText("");
                messageInput.requestFocus();
            }
        });
    }

    private void createGUI() {

        this.setTitle("Client Messenger");
        this.setSize(600, 600);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        heading.setFont(font);
        messageArea.setFont(font);
        messageInput.setFont(font);

        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        messageArea.setEditable(false);

        this.setLayout(new BorderLayout());

        this.add(heading, BorderLayout.NORTH);

        JScrollPane jScrollPane = new JScrollPane(messageArea);
        this.add(jScrollPane, BorderLayout.CENTER);

        this.add(messageInput, BorderLayout.SOUTH);

        this.setVisible(true);
    }

    public void startReading() {

        Runnable r1 = () -> {

            System.out.println("Reader started");

            try {
                while (true) {

                    String msg = br.readLine();

                    if (msg == null || msg.equalsIgnoreCase("exit")) {

                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(
                                    this, "Server terminated the chat");

                            messageInput.setEnabled(false);
                        });

                        socket.close();
                        break;
                    }

                    SwingUtilities.invokeLater(() -> {
                        messageArea.append("Server : " + msg + "\n");
                    });
                }

            } catch (IOException e) {
                System.out.println("Connection closed");
            }
        };

        new Thread(r1).start();
    }
}
