
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // Start Server in a separate thread
        new Thread(() -> {new Server();}).start();

        // Start Client on Swing's EDT
        SwingUtilities.invokeLater(Client::new);
    }
}
