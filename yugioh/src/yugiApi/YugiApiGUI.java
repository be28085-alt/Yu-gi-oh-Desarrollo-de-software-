package yugiApi;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.net.URL;
import java.util.List;

public class YugiApiGUI extends JFrame implements BattleListener {
    private JPanel mainPanel;
    private JPanel playerCardsPanel;
    private JPanel machineCardsPanel;
    private JButton loadCardsButton;
    private JLabel titleLabel;
    private JLabel roundLabel;
    private JLabel scoreLabel;
    private JLabel turnLabel;
    private JTextArea battleLogArea;
    private JPanel duelInfoPanel;

    private YgoApiClient apiClient;
    private List<Card> playerCards;
    private List<Card> machineCards;
    private Duel currentDuel;

    public YugiApiGUI() {
        apiClient = new YgoApiClient();
        initComponents();

        setTitle("Yu-Gi-Oh! Simulator");
        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1350, 800);
        setLocationRelativeTo(null);

        loadCardsButton.addActionListener(e -> loadCards());

        setVisible(true);
    }

    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(45, 45, 48));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 45, 48));
        titleLabel = new JLabel("YU-GI-OH! DUEL");
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(2, 1, 10, 10));
        centerPanel.setBackground(new Color(45, 45, 48));

        JPanel machineSection = new JPanel();
        machineSection.setLayout(new BorderLayout(5, 5));
        machineSection.setBackground(new Color(45, 45, 48));
        
        JLabel machineLabel = new JLabel("CARTAS DE LA IA");
        machineLabel.setFont(new Font("Arial", Font.BOLD, 16));
        machineLabel.setForeground(Color.RED);
        machineLabel.setHorizontalAlignment(SwingConstants.CENTER);
        machineSection.add(machineLabel, BorderLayout.NORTH);

        machineCardsPanel = new JPanel();
        machineCardsPanel.setLayout(new GridLayout(1, 3, 10, 10));
        machineCardsPanel.setBackground(new Color(45, 45, 48));
        machineSection.add(machineCardsPanel, BorderLayout.CENTER);

        JPanel playerSection = new JPanel();
        playerSection.setLayout(new BorderLayout(5, 5));
        playerSection.setBackground(new Color(45, 45, 48));

        JLabel playerLabel = new JLabel("TUS CARTAS");
        playerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        playerLabel.setForeground(new Color(0, 120, 255));
        playerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        playerSection.add(playerLabel, BorderLayout.NORTH);

        playerCardsPanel = new JPanel();
        playerCardsPanel.setLayout(new GridLayout(1, 3, 10, 10));
        playerCardsPanel.setBackground(new Color(45, 45, 48));
        playerSection.add(playerCardsPanel, BorderLayout.CENTER);

        centerPanel.add(machineSection);
        centerPanel.add(playerSection);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        createDuelInfoPanel();
        mainPanel.add(duelInfoPanel, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(45, 45, 48));
        loadCardsButton = new JButton("CARGAR CARTAS");
        loadCardsButton.setFont(new Font("Arial", Font.BOLD, 14));
        loadCardsButton.setPreferredSize(new Dimension(200, 40));
        buttonPanel.add(loadCardsButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void createDuelInfoPanel() {
        duelInfoPanel = new JPanel();
        duelInfoPanel.setLayout(new BorderLayout(5, 5));
        duelInfoPanel.setBackground(new Color(30, 30, 35));
        duelInfoPanel.setPreferredSize(new Dimension(250, 0));
        duelInfoPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        JPanel infoTopPanel = new JPanel();
        infoTopPanel.setLayout(new BoxLayout(infoTopPanel, BoxLayout.Y_AXIS));
        infoTopPanel.setBackground(new Color(30, 30, 35));
        infoTopPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel infoPanelTitle = new JLabel("INFORMACIÓN DEL DUELO");
        infoPanelTitle.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanelTitle.setForeground(Color.YELLOW);
        infoPanelTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoTopPanel.add(infoPanelTitle);
        infoTopPanel.add(Box.createVerticalStrut(15));

        roundLabel = new JLabel("Ronda: 0/3");
        roundLabel.setFont(new Font("Arial", Font.BOLD, 16));
        roundLabel.setForeground(Color.WHITE);
        roundLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoTopPanel.add(roundLabel);
        infoTopPanel.add(Box.createVerticalStrut(10));

        scoreLabel = new JLabel("<html><center>Jugador: 0<br>IA: 0</center></html>");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        scoreLabel.setForeground(Color.CYAN);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoTopPanel.add(scoreLabel);
        infoTopPanel.add(Box.createVerticalStrut(10));

        turnLabel = new JLabel("Turno: ---");
        turnLabel.setFont(new Font("Arial", Font.BOLD, 13));
        turnLabel.setForeground(Color.ORANGE);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoTopPanel.add(turnLabel);
        infoTopPanel.add(Box.createVerticalStrut(15));

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(230, 2));
        separator.setForeground(Color.GRAY);
        infoTopPanel.add(separator);
        infoTopPanel.add(Box.createVerticalStrut(10));

        duelInfoPanel.add(infoTopPanel, BorderLayout.NORTH);

        JLabel logTitle = new JLabel("  LOG DE BATALLA");
        logTitle.setFont(new Font("Arial", Font.BOLD, 12));
        logTitle.setForeground(Color.ORANGE);
        duelInfoPanel.add(logTitle, BorderLayout.CENTER);

        battleLogArea = new JTextArea();
        battleLogArea.setEditable(false);
        battleLogArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        battleLogArea.setBackground(new Color(20, 20, 25));
        battleLogArea.setForeground(Color.WHITE);
        battleLogArea.setLineWrap(true);
        battleLogArea.setWrapStyleWord(true);
        battleLogArea.setText("Esperando inicio del duelo...\n");

        JScrollPane scrollPane = new JScrollPane(battleLogArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        scrollPane.setPreferredSize(new Dimension(230, 400));
        
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(new Color(30, 30, 35));
        logPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        logPanel.add(scrollPane, BorderLayout.CENTER);
        
        duelInfoPanel.add(logPanel, BorderLayout.CENTER);
    }

    private void loadCards() {
        loadCardsButton.setEnabled(false);
        loadCardsButton.setText("CARGANDO...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.loadMonsters();
                playerCards = apiClient.getRandomCards(3);
                machineCards = apiClient.getRandomCards(3);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    initializeGame();
                    displayCards();
                    loadCardsButton.setText("RECARGAR CARTAS");
                    loadCardsButton.setEnabled(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(YugiApiGUI.this,
                            "Error al cargar las cartas: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    loadCardsButton.setText("CARGAR CARTAS");
                    loadCardsButton.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void initializeGame() {
        currentDuel = new Duel(playerCards, machineCards, this);
        currentDuel.start();

        if (!currentDuel.isPlayerTurn()) {
            Timer timer = new Timer(1500, e -> currentDuel.executeMachineTurn());
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void displayCards() {
        playerCardsPanel.removeAll();
        machineCardsPanel.removeAll();

        for (int i = 0; i < playerCards.size(); i++) {
            final int cardIndex = i;
            JPanel cardPanel = createCardPanel(playerCards.get(i), i + 1, true);
            
            if (!currentDuel.getPlayerCardsUsed()[i]) {
                cardPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                cardPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        currentDuel.onPlayerCardSelected(cardIndex);
                        displayCards();
                    }
                    
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        if (currentDuel.isGameActive() && !currentDuel.getPlayerCardsUsed()[cardIndex]) {
                            cardPanel.setBorder(new LineBorder(Color.GREEN, 4));
                        }
                    }
                    
                    @Override
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        if (!currentDuel.getPlayerCardsUsed()[cardIndex]) {
                            cardPanel.setBorder(new LineBorder(new Color(0, 120, 255), 3));
                        }
                    }
                });
            } else {
                cardPanel.setBorder(new LineBorder(Color.GRAY, 3));
                cardPanel.setBackground(new Color(200, 200, 200));
            }
            
            playerCardsPanel.add(cardPanel);
        }

        for (int i = 0; i < machineCards.size(); i++) {
            JPanel cardPanel = createCardPanel(machineCards.get(i), i + 1, false);
            
            if (currentDuel.getMachineCardsUsed()[i]) {
                cardPanel.setBorder(new LineBorder(Color.GRAY, 3));
                cardPanel.setBackground(new Color(200, 200, 200));
            }
            
            machineCardsPanel.add(cardPanel);
        }

        playerCardsPanel.revalidate();
        playerCardsPanel.repaint();
        machineCardsPanel.revalidate();
        machineCardsPanel.repaint();
    }

    private JPanel createCardPanel(Card card, int cardNumber, boolean isPlayer) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new LineBorder(isPlayer ? new Color(0, 120, 255) : Color.RED, 3));
        panel.setBackground(Color.WHITE);

        JLabel numberLabel = new JLabel("Carta #" + cardNumber);
        numberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        numberLabel.setFont(new Font("Arial", Font.BOLD, 11));
        numberLabel.setForeground(isPlayer ? new Color(0, 120, 255) : Color.RED);
        panel.add(Box.createVerticalStrut(3));
        panel.add(numberLabel);
        panel.add(Box.createVerticalStrut(3));

        JLabel imageLabel = new JLabel("Cargando...");
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imageLabel.setPreferredSize(new Dimension(120, 163));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(imageLabel);

        loadCardImage(card.getImageUrl(), imageLabel, 120, 163);

        panel.add(Box.createVerticalStrut(5));

        JPanel namePanel = new JPanel();
        namePanel.setBackground(new Color(240, 240, 240));
        namePanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        namePanel.setMaximumSize(new Dimension(280, 35));
        
        JLabel nameLabel = new JLabel("<html><center><b>" + card.getName() + "</b></center></html>");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 10));
        nameLabel.setForeground(Color.BLACK);
        namePanel.add(nameLabel);
        panel.add(namePanel);

        panel.add(Box.createVerticalStrut(3));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 1));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setMaximumSize(new Dimension(280, 18));

        JLabel attributeLabel = new JLabel(card.getAttribute());
        attributeLabel.setFont(new Font("Arial", Font.PLAIN, 9));
        attributeLabel.setForeground(new Color(100, 100, 100));
        
        JLabel levelLabel = new JLabel("NIVEL" + card.getLevel());
        levelLabel.setFont(new Font("Arial", Font.PLAIN, 9));
        levelLabel.setForeground(new Color(200, 150, 0));

        infoPanel.add(attributeLabel);
        infoPanel.add(new JLabel("|"));
        infoPanel.add(levelLabel);
        panel.add(infoPanel);

        panel.add(Box.createVerticalStrut(3));

        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new GridLayout(1, 2, 5, 0));
        statsPanel.setBackground(new Color(50, 50, 50));
        statsPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        statsPanel.setMaximumSize(new Dimension(280, 40));

        JPanel atkPanel = new JPanel();
        atkPanel.setLayout(new BoxLayout(atkPanel, BoxLayout.Y_AXIS));
        atkPanel.setBackground(new Color(200, 50, 50));
        JLabel atkLabel = new JLabel("ATK");
        atkLabel.setFont(new Font("Arial", Font.BOLD, 10));
        atkLabel.setForeground(Color.WHITE);
        atkLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel atkValue = new JLabel(String.valueOf(card.getAtk()));
        atkValue.setFont(new Font("Arial Black", Font.BOLD, 14));
        atkValue.setForeground(Color.YELLOW);
        atkValue.setAlignmentX(Component.CENTER_ALIGNMENT);
        atkPanel.add(atkLabel);
        atkPanel.add(atkValue);

        JPanel defPanel = new JPanel();
        defPanel.setLayout(new BoxLayout(defPanel, BoxLayout.Y_AXIS));
        defPanel.setBackground(new Color(50, 100, 200));
        JLabel defLabel = new JLabel("DEF");
        defLabel.setFont(new Font("Arial", Font.BOLD, 10));
        defLabel.setForeground(Color.WHITE);
        defLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel defValue = new JLabel(String.valueOf(card.getDef()));
        defValue.setFont(new Font("Arial Black", Font.BOLD, 14));
        defValue.setForeground(Color.CYAN);
        defValue.setAlignmentX(Component.CENTER_ALIGNMENT);
        defPanel.add(defLabel);
        defPanel.add(defValue);

        statsPanel.add(atkPanel);
        statsPanel.add(defPanel);
        panel.add(statsPanel);

        panel.add(Box.createVerticalStrut(5));

        return panel;
    }

    private void loadCardImage(String imageUrl, JLabel imageLabel, int width, int height) {
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URL url = new URL(imageUrl);
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    imageLabel.setIcon(icon);
                    imageLabel.setText("");
                } catch (Exception e) {
                    imageLabel.setText("Error al cargar imagen");
                    e.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    @Override
    public void onDuelStart(boolean isPlayerTurn) {
        roundLabel.setText("Ronda: 1/3");
        scoreLabel.setText("<html><center> Jugador: 0<br> IA: 0</center></html>");
        updateTurnLabel(isPlayerTurn);
    }

    @Override
    public void onRoundStart(int round) {
        roundLabel.setText("Ronda: " + round + "/3");
    }

    @Override
    public void onCardSelected(Card card, boolean isPlayer, int cardIndex) {
    }

    @Override
    public void onBattleResult(Card playerCard, Card machineCard, boolean playerInAttack, boolean machineInAttack, String winner) {
    }

    @Override
    public void onScoreUpdate(int playerScore, int machineScore) {
        scoreLabel.setText("<html><center> Jugador: " + playerScore + 
                          "<br> IA: " + machineScore + "</center></html>");
    }

    @Override
    public void onTurnChange(boolean isPlayerTurn) {
        updateTurnLabel(isPlayerTurn);
        
        if (!isPlayerTurn && currentDuel.isGameActive()) {
            Timer timer = new Timer(1500, e -> currentDuel.executeMachineTurn());
            timer.setRepeats(false);
            timer.start();
        }
    }

    @Override
    public void onDuelEnd(String winner, int playerScore, int machineScore) {
        updateTurnLabel(false);
        JOptionPane.showMessageDialog(this, winner, "Fin del juego", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onMessage(String message) {
        battleLogArea.append(message + "\n");
        battleLogArea.setCaretPosition(battleLogArea.getDocument().getLength());
    }

    private void updateTurnLabel(boolean isPlayerTurn) {
        if (currentDuel != null && currentDuel.isGameActive()) {
            if (isPlayerTurn) {
                turnLabel.setText("Turno: 🔵 JUGADOR");
            } else {
                turnLabel.setText("Turno: 🔴 IA");
            }
        } else {
            turnLabel.setText("Turno: ---");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new YugiApiGUI());
    }
}
