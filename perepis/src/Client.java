import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;

public class Client extends JFrame implements ActionListener {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8189;
    private static final int WIDTH = 500;
    private static final int HEIGHT = 400;

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private BufferedWriter out;
    private BufferedReader in;
    private Socket socket;

    public Client() {
        initializeGUI();
        connectToServer();
    }

    private void initializeGUI() {
        setTitle("Локальный чат для двух пользователей");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);

        // Панель чата
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(new Color(240, 240, 240));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        // Панель ввода
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        inputField.addActionListener(this);
        sendButton = new JButton("Отправить");
        sendButton.addActionListener(this);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void connectToServer() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"));
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));

            // Поток для чтения сообщений от сервера
            new Thread(new MessageReader()).start();

            appendToChat("Подключено к серверу...");

        } catch (IOException e) {
            appendToChat("Ошибка подключения: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String message = inputField.getText().trim();
        if (!message.isEmpty()) {
            sendMessage(message);
            inputField.setText("");
        }
    }

    private void sendMessage(String message) {
        try {
            out.write(message);
            out.newLine();
            out.flush();
        } catch (IOException e) {
            appendToChat("Ошибка отправки сообщения: " + e.getMessage());
        }
    }

    private void appendToChat(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private class MessageReader implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    appendToChat(message);
                }
            } catch (IOException e) {
                appendToChat("Соединение с сервером потеряно");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Client();
            // Запустите второй экземпляр вручную для тестирования
            // new Client();
        });
    }
}