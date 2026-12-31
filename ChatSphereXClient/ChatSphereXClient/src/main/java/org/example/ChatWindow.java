package org.example;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.net.*;
import java.io.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ChatWindow
{
    /** One line in the chat area. sender is null for system notices. */
    private record ChatEntry(LocalDateTime time, String timeText, String sender,
                             String content, boolean isPrivate) {}

    // Matches: [11:32] [Private] demoo: Hello   (time and [Private] are optional)
    private static final Pattern MESSAGE = Pattern.compile(
            "^(?:\\[(\\d{1,2}:\\d{2})(?::\\d{2})?\\]\\s*)?"
                    + "(?:\\[((?i:private|public)[^\\]]*)\\]\\s*)?"
                    + "(?:\\[(\\d{1,2}:\\d{2})(?::\\d{2})?\\]\\s*)?"
                    + "([^:\\[\\]]{1,50}?)\\s*:\\s?(.*)$");

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    private Socket socket;
    private PrintStream output;
    private BufferedReader input;
    private JFrame frame;
    private JTextPane messageArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton publicButton;
    private JList<String> userList;
    private JLabel chatLabel;
    private JLabel statusLabel;
    private javax.swing.Timer userRefreshTimer;
    private String username;

    // Conversation state (only touched on the Swing thread)
    private String selectedUser;                 // null = public chat
    private final List<ChatEntry> publicMessages = new ArrayList<>();
    private final List<ChatEntry> privateMessages = new ArrayList<>(); // with selectedUser
    private final Set<String> onlineUsers = new LinkedHashSet<>();
    private final Map<String, Integer> unread = new HashMap<>();
    private String historyNotice;
    private int historyRequest;
    private boolean updatingUserList;
    private int unreadPublic;

    private void receiveMessages()
    {
        Thread thread = new Thread(() ->
        {
            try
            {
                String message;

                while ((message = input.readLine()) != null)
                {
                    String receivedMessage = message;

                    SwingUtilities.invokeLater(() -> handleServerLine(receivedMessage));
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }

            SwingUtilities.invokeLater(this::connectionLost);
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void handleServerLine(String line)
    {
        if (line.startsWith("Online Users :"))
        {
            updateUsers(line.substring("Online Users :".length()));
            return;
        }

        if (line.trim().isEmpty())
        {
            return;
        }

        Matcher m = MESSAGE.matcher(line);

        if (m.matches())
        {
            String tag = m.group(2) == null ? "" : m.group(2).toLowerCase();
            String sender = m.group(4).trim();

            // Our own messages are already shown when we send them
            if (sender.equalsIgnoreCase("You") || sender.equalsIgnoreCase(username)
                    || tag.startsWith("private to "))
            {
                return;
            }

            // A sender with spaces is a server notice, unless it is a known user
            if (!sender.contains(" ") || isOnline(sender))
            {
                String time = m.group(1) != null ? m.group(1) : m.group(3);
                LocalDateTime now = LocalDateTime.now();
                ChatEntry entry = new ChatEntry(now,
                        time != null ? time : now.format(CLOCK),
                        sender, m.group(5), tag.startsWith("private"));

                if (!entry.isPrivate())
                {
                    publicMessages.add(entry);
                    if (selectedUser != null)
                    {
                        unreadPublic++;
                        updateHeader();
                    }
                    render();
                }
                else if (sender.equalsIgnoreCase(selectedUser))
                {
                    privateMessages.add(entry);
                    render();
                }
                else
                {
                    // Belongs to another conversation: only show a badge
                    unread.merge(sender.toLowerCase(), 1, Integer::sum);
                    userList.repaint();
                }
                return;
            }
        }

        String lower = line.toLowerCase();

        if (lower.contains("not found") && selectedUser != null)
        {
            privateMessages.add(notice(line));
        }
        else
        {
            publicMessages.add(notice(line));
        }
        render();
    }

    private void updateUsers(String users)
    {
        Set<String> latest = new LinkedHashSet<>();

        for (String name : users.split(","))
        {
            String trimmed = name.trim();

            if (!trimmed.isEmpty() && !trimmed.equalsIgnoreCase(username))
            {
                latest.add(trimmed);
            }
        }

        if (latest.equals(onlineUsers))
        {
            return;
        }

        onlineUsers.clear();
        onlineUsers.addAll(latest);

        DefaultListModel<String> model = new DefaultListModel<>();
        onlineUsers.forEach(model::addElement);

        // Keep the current selection without reloading the conversation
        updatingUserList = true;
        userList.setModel(model);
        userList.clearSelection();
        for (int i = 0; i < model.size(); i++)
        {
            if (model.get(i).equalsIgnoreCase(selectedUser))
            {
                userList.setSelectedIndex(i);
            }
        }
        updatingUserList = false;

        updateHeader();
    }

    private boolean isOnline(String name)
    {
        return onlineUsers.stream().anyMatch(user -> user.equalsIgnoreCase(name));
    }

    private void connectToServer(String username)
    {
        try
        {
            socket = new Socket();
            socket.connect(new InetSocketAddress("localhost", 5100), 5000);

            output = new PrintStream(socket.getOutputStream(), true);

            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            output.println(username);
            output.println("/users");
            receiveMessages();

            // Refresh the online list so that disconnected users disappear
            userRefreshTimer = new javax.swing.Timer(3000, e -> output.println("/users"));
            userRefreshTimer.start();

            statusLabel.setText("Connected");
        }
        catch (Exception e)
        {
            setDisconnected("Not connected to chat server");
            JOptionPane.showMessageDialog(null,
                    "Unable to connect to chat server");
        }
    }

    private void connectionLost()
    {
        setDisconnected("Disconnected from chat server");
        publicMessages.add(notice("Connection error: the chat server is not available."));
        if (selectedUser != null)
        {
            privateMessages.add(notice("Connection error: the chat server is not available."));
        }
        render();
        JOptionPane.showMessageDialog(frame, "Connection to chat server lost");
    }

    private void setDisconnected(String status)
    {
        if (userRefreshTimer != null)
        {
            userRefreshTimer.stop();
        }
        output = null;
        statusLabel.setText(status);
        statusLabel.setForeground(new Color(185, 28, 28));
        sendButton.setEnabled(false);
        messageField.setEnabled(false);
        updateUsers("");
    }

    private void selectConversation(String user)
    {
        selectedUser = user;
        privateMessages.clear();
        historyNotice = null;
        historyRequest++;

        if (user == null)
        {
            unreadPublic = 0;
            updatingUserList = true;
            userList.clearSelection();
            updatingUserList = false;
        }
        else
        {
            unread.remove(user.toLowerCase());
            historyNotice = "Loading messages...";
            loadChatHistory(user);
        }

        updateHeader();
        userList.repaint();
        render();
        messageField.requestFocusInWindow();
    }

    private void loadChatHistory(String selectedUser)
    {
        int request = historyRequest;

        // Load in the background so the window does not freeze
        Thread thread = new Thread(() ->
        {
            List<ChatEntry> history = new ArrayList<>();
            String error = null;

            try
            {
                String url = "http://localhost:8080/api/messages/"
                        + encode(username) + "/" + encode(selectedUser);

                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(5))
                        .build();

                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        httpRequest,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() == 200)
                {
                    ObjectMapper mapper = new ObjectMapper();

                    JsonNode messages = mapper.readTree(response.body());

                    for (JsonNode message : messages)
                    {
                        String sender = message.get("sender").asText();
                        String content = message.get("content").asText();
                        LocalDateTime time = readTime(message);

                        history.add(new ChatEntry(time,
                                time == null ? null : time.format(CLOCK),
                                sender, content, true));
                    }
                }
                else
                {
                    error = "Failed to load chat history (status " + response.statusCode() + ")";
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
                error = "Connection error: unable to reach the backend server.";
            }

            String failure = error;

            SwingUtilities.invokeLater(() ->
            {
                // Ignore the result if another conversation was selected meanwhile
                if (request != historyRequest)
                {
                    return;
                }

                // Keep messages that arrived while history was loading
                List<ChatEntry> live = new ArrayList<>(privateMessages);
                live.removeIf(l -> history.stream().anyMatch(h -> h.sender() != null
                        && h.sender().equalsIgnoreCase(l.sender())
                        && h.content().equals(l.content())
                        && h.time() != null
                        && Math.abs(Duration.between(h.time(), l.time()).getSeconds()) < 60));

                privateMessages.clear();
                privateMessages.addAll(history);
                privateMessages.addAll(live);

                if (failure != null)
                {
                    historyNotice = failure;
                }
                else
                {
                    historyNotice = privateMessages.isEmpty() ? "No previous messages" : null;
                }
                render();
            });
        });

        thread.setDaemon(true);
        thread.start();
    }

    private static String encode(String value)
    {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** Reads the message time, whichever common field name and format the API uses. */
    private static LocalDateTime readTime(JsonNode message)
    {
        String[] names = {"timestamp", "sentAt", "createdAt", "time", "sentTime", "dateTime"};

        for (String name : names)
        {
            JsonNode value = message.get(name);

            if (value == null || value.isNull())
            {
                continue;
            }

            try
            {
                if (value.isArray())
                {
                    return LocalDateTime.of(value.get(0).asInt(), value.get(1).asInt(),
                            value.get(2).asInt(), value.get(3).asInt(), value.get(4).asInt(),
                            value.has(5) ? value.get(5).asInt() : 0);
                }
                if (value.isNumber())
                {
                    return LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(value.asLong()), ZoneId.systemDefault());
                }

                String text = value.asText().replace(' ', 'T');

                if (text.matches(".*(Z|[+-]\\d{2}:?\\d{2})$"))
                {
                    text = text.replaceAll("([+-]\\d{2})(\\d{2})$", "$1:$2");
                    return OffsetDateTime.parse(text)
                            .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
                }
                return LocalDateTime.parse(text);
            }
            catch (RuntimeException e)
            {
                System.out.println("Unrecognised message time: " + value);
            }
        }
        return null;
    }

    private static ChatEntry notice(String text)
    {
        return new ChatEntry(LocalDateTime.now(), null, null, text, false);
    }

    private void sendMessage()
    {
        String message = messageField.getText().trim();

        if (message.isEmpty() || output == null)
        {
            return;
        }

        if (selectedUser != null && !isOnline(selectedUser))
        {
            privateMessages.add(notice("User not found: " + selectedUser + " is offline."));
            render();
            return;
        }

        if (selectedUser != null)
        {
            output.println("/msg " + selectedUser + " " + message);
        }
        else
        {
            output.println(message);
        }

        if (output.checkError())
        {
            connectionLost();
            return;
        }

        // Show the sent message immediately (commands such as /users are not chat)
        if (selectedUser != null || !message.startsWith("/"))
        {
            LocalDateTime now = LocalDateTime.now();
            ChatEntry entry = new ChatEntry(now, now.format(CLOCK), username,
                    message, selectedUser != null);

            (selectedUser != null ? privateMessages : publicMessages).add(entry);
        }

        messageField.setText("");
        render();
    }

    private void updateHeader()
    {
        if (selectedUser == null)
        {
            chatLabel.setText("Public chat (everyone)");
        }
        else
        {
            chatLabel.setText("Private chat with " + selectedUser
                    + (isOnline(selectedUser) ? "" : " (offline)"));
        }
        publicButton.setText("Public chat"
                + (unreadPublic > 0 ? "  (" + unreadPublic + " new)" : ""));
        publicButton.setEnabled(selectedUser != null);
    }

    /** Redraws the chat area: either the public chat or the selected private conversation. */
    private void render()
    {
        // Public and private messages are kept in separate views
        List<ChatEntry> entries = selectedUser == null ? publicMessages : privateMessages;

        messageArea.setText("");

        if (selectedUser != null && historyNotice != null
                && !(historyNotice.equals("No previous messages")
                && privateMessages.stream().anyMatch(e -> e.sender() != null)))
        {
            addLine(notice(historyNotice));
        }

        entries.forEach(this::addLine);
        messageArea.setCaretPosition(messageArea.getDocument().getLength());
    }

    private void addLine(ChatEntry entry)
    {
        boolean system = entry.sender() == null;
        boolean mine = !system && entry.sender().equalsIgnoreCase(username);

        String text;

        if (system)
        {
            text = entry.content();
        }
        else
        {
            text = (entry.timeText() == null ? "" : "[" + entry.timeText() + "] ")
                    + (entry.isPrivate() ? "[Private] " : "")
                    + (mine ? "You" : entry.sender()) + ": " + entry.content();
        }

        SimpleAttributeSet paragraph = new SimpleAttributeSet();
        StyleConstants.setAlignment(paragraph, system ? StyleConstants.ALIGN_CENTER
                : mine ? StyleConstants.ALIGN_RIGHT : StyleConstants.ALIGN_LEFT);
        StyleConstants.setSpaceBelow(paragraph, 8);

        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, "SansSerif");
        StyleConstants.setFontSize(style, system ? 12 : 14);
        StyleConstants.setItalic(style, system);
        StyleConstants.setForeground(style, system ? UiTheme.MUTED : UiTheme.TEXT);

        if (!system)
        {
            // Blue = sent by you, grey = received, purple = private received
            StyleConstants.setBackground(style, mine ? new Color(219, 234, 254)
                    : entry.isPrivate() ? new Color(237, 233, 254)
                    : new Color(229, 231, 235));
        }

        StyledDocument document = messageArea.getStyledDocument();

        try
        {
            int start = document.getLength();
            document.insertString(start, text, style);
            document.setParagraphAttributes(start, text.length(), paragraph, true);
            document.insertString(document.getLength(), "\n", null);
        }
        catch (BadLocationException e)
        {
            e.printStackTrace();
        }
    }

    public ChatWindow(String username) {
        this.username = username;

        frame = new JFrame("ChatSphereX - " + username);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        mainPanel.setBackground(UiTheme.BACKGROUND);

        JPanel userPanel = new JPanel(new BorderLayout(0, 8));
        userPanel.setOpaque(false);
        JPanel chatPanel = new JPanel(new BorderLayout(0, 8));
        chatPanel.setOpaque(false);

        messageArea = new JTextPane();
        messageArea.setEditable(false);
        messageArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        userPanel.setPreferredSize(new Dimension(220, 500));

        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setOpaque(false);

        messageField = new JTextField(15);
        UiTheme.field(messageField);
        messageField.addActionListener(e -> sendMessage()); // Enter key sends

        sendButton = new JButton("Send");
        UiTheme.primaryButton(sendButton);
        sendButton.addActionListener(e -> sendMessage());

        JLabel userLabel = new JLabel("Online Users");
        userLabel.setFont(UiTheme.BOLD);
        userList = new JList<>();
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setFixedCellHeight(34);
        userList.setCellRenderer(new DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused)
            {
                super.getListCellRendererComponent(list, value, index, selected, false);

                int count = unread.getOrDefault(value.toString().toLowerCase(), 0);

                setText("\u25CF  " + value + (count > 0 ? "  (" + count + " new)" : ""));
                setFont(selected || count > 0 ? UiTheme.BOLD : UiTheme.PLAIN);
                setBackground(selected ? UiTheme.PRIMARY : Color.WHITE);
                setForeground(selected ? Color.WHITE : UiTheme.TEXT);
                setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return this;
            }
        });

        publicButton = new JButton("Public chat");
        UiTheme.secondaryButton(publicButton);
        publicButton.addActionListener(e -> selectConversation(null));

        chatLabel = new JLabel();
        chatLabel.setFont(UiTheme.BOLD);

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setFont(UiTheme.TITLE);
        statusLabel = new JLabel("Connecting...");
        statusLabel.setForeground(UiTheme.MUTED);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.EAST);

        JScrollPane userScroll = new JScrollPane(userList);
        userScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));

        userPanel.add(userLabel, BorderLayout.NORTH);
        userPanel.add(userScroll, BorderLayout.CENTER);
        userPanel.add(publicButton, BorderLayout.SOUTH);
        chatPanel.add(chatLabel, BorderLayout.NORTH);
        chatPanel.add(scrollPane, BorderLayout.CENTER);

        userList.addListSelectionListener(e ->
        {
            if (!e.getValueIsAdjusting() && !updatingUserList)
            {
                String user = userList.getSelectedValue();

                if (user != null && !user.equalsIgnoreCase(selectedUser))
                {
                    selectConversation(user);
                }
            }
        });

        inputPanel.add(messageField, BorderLayout.CENTER);

        inputPanel.add(sendButton, BorderLayout.EAST);

        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        mainPanel.add(userPanel, BorderLayout.WEST);
        mainPanel.add(chatPanel, BorderLayout.CENTER);
        mainPanel.add(header, BorderLayout.NORTH);

        frame.add(mainPanel);

        frame.setSize(900, 600);
        frame.setMinimumSize(new Dimension(650, 420));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        updateHeader();
        connectToServer(username);

        frame.setVisible(true);
    }
}
