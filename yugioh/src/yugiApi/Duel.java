package yugiApi;

import java.util.ArrayList;
import java.util.List;

public class Duel {
    private List<Card> playerCards;
    private List<Card> machineCards;
    private boolean[] playerCardsUsed;
    private boolean[] machineCardsUsed;
    private int playerScore;
    private int machineScore;
    private int currentRound;
    private boolean gameActive;
    private boolean isPlayerTurn;
    private Integer machinePreSelectedCard;
    private BattleListener listener;

    public Duel(List<Card> playerCards, List<Card> machineCards, BattleListener listener) {
        this.playerCards = playerCards;
        this.machineCards = machineCards;
        this.listener = listener;
        this.playerCardsUsed = new boolean[3];
        this.machineCardsUsed = new boolean[3];
        this.playerScore = 0;
        this.machineScore = 0;
        this.currentRound = 1;
        this.gameActive = true;
        this.machinePreSelectedCard = null;
        this.isPlayerTurn = Math.random() < 0.5;
    }

    public void start() {
        listener.onDuelStart(isPlayerTurn);
        listener.onMessage("🎮 ¡DUELO INICIADO!");
        listener.onMessage("════════════════════════════════════");
        
        if (isPlayerTurn) {
            listener.onMessage("🎲 Turno inicial: JUGADOR");
            listener.onMessage("⚔️ Selecciona una de tus cartas");
        } else {
            listener.onMessage("🎲 Turno inicial: IA");
            listener.onMessage("⏳ La IA está eligiendo su carta...");
        }
        
        listener.onMessage("🎯 Primer jugador en ganar 2 rondas gana");
        listener.onMessage("");
    }

    public void executeMachineTurn() {
        if (!gameActive) {
            return;
        }
        int machineCardIndex = selectRandomMachineCard();
        if (machineCardIndex == -1) {
            listener.onMessage("❌ Error: La IA no tiene cartas disponibles.");
            return;
        }

        machinePreSelectedCard = machineCardIndex;
        listener.onMessage("⚔️ Selecciona tu carta");
        listener.onMessage("");
    }

    public void onPlayerCardSelected(int playerCardIndex) {
        if (!gameActive) {
            return;
        }
        if (playerCardsUsed[playerCardIndex]) {
            return;
        }

        int machineCardIndex;
        if (isPlayerTurn) {
            machineCardIndex = selectRandomMachineCard();
            if (machineCardIndex == -1) {
                return;
            }
        } else {
            if (machinePreSelectedCard == null) {
                return;
            }
            machineCardIndex = machinePreSelectedCard;
            machinePreSelectedCard = null;
        }

        executeBattle(playerCardIndex, machineCardIndex);
    }

    private void executeBattle(int playerCardIndex, int machineCardIndex) {
        Card playerCard = playerCards.get(playerCardIndex);
        Card machineCard = machineCards.get(machineCardIndex);

        playerCardsUsed[playerCardIndex] = true;
        machineCardsUsed[machineCardIndex] = true;

        boolean playerInAttackMode = Math.random() < 0.5;
        boolean machineInAttackMode = Math.random() < 0.5;

        listener.onRoundStart(currentRound);
        listener.onMessage("━━━━━━━━ RONDA " + currentRound + " ━━━━━━━━");
        listener.onMessage("");
        listener.onMessage("🔵 JUGADOR: " + playerCard.getName());
        listener.onMessage("   Modo: " + (playerInAttackMode ? "⚔️ ATAQUE" : "🛡️ DEFENSA"));
        listener.onMessage("   ATK: " + playerCard.getAtk() + " | DEF: " + playerCard.getDef());
        listener.onMessage("");
        listener.onMessage("🔴 IA: " + machineCard.getName());
        listener.onMessage("   Modo: " + (machineInAttackMode ? "⚔️ ATAQUE" : "🛡️ DEFENSA"));
        listener.onMessage("   ATK: " + machineCard.getAtk() + " | DEF: " + machineCard.getDef());
        listener.onMessage("");

        String winner = determineWinner(playerCard, machineCard, playerInAttackMode, machineInAttackMode);
        
        if (winner.equals("PLAYER")) {
            playerScore++;
            listener.onMessage("⚔️ ¡EL JUGADOR GANA!");
        } else if (winner.equals("IA")) {
            machineScore++;
            listener.onMessage("⚔️ ¡LA IA GANA!");
        } else {
            listener.onMessage("⚖️ ¡EMPATE!");
        }
        
        listener.onMessage("");
        listener.onBattleResult(playerCard, machineCard, playerInAttackMode, machineInAttackMode, winner);
        listener.onScoreUpdate(playerScore, machineScore);

        isPlayerTurn = !isPlayerTurn;
        listener.onTurnChange(isPlayerTurn);

        if (playerScore >= 2) {
            endGame("¡GANASTE EL DUELO! 🏆");
        } else if (machineScore >= 2) {
            endGame("¡LA IA GANÓ EL DUELO! 💀");
        } else if (currentRound < 3) {
            currentRound++;
            listener.onMessage("⏭️ Siguiente ronda...");
            listener.onMessage("");
        } else {
            if (playerScore > machineScore) {
                endGame("¡GANASTE EL DUELO! 🏆");
            } else if (machineScore > playerScore) {
                endGame("¡LA IA GANÓ EL DUELO! 💀");
            } else {
                endGame("¡DUELO EMPATADO! 🤝");
            }
        }
    }

    private int selectRandomMachineCard() {
        List<Integer> availableCards = new ArrayList<>();
        for (int i = 0; i < machineCardsUsed.length; i++) {
            if (!machineCardsUsed[i]) {
                availableCards.add(i);
            }
        }

        if (availableCards.isEmpty()) {
            return -1;
        }

        int randomIndex = (int) (Math.random() * availableCards.size());
        return availableCards.get(randomIndex);
    }

    private String determineWinner(Card playerCard, Card machineCard, boolean playerInAttackMode, boolean machineInAttackMode) {
        int playerValue, machineValue;

        if (playerInAttackMode && machineInAttackMode) {
            playerValue = playerCard.getAtk();
            machineValue = machineCard.getAtk();
            listener.onMessage("💥 ATK vs ATK");
        } else if (!playerInAttackMode && !machineInAttackMode) {
            playerValue = playerCard.getDef();
            machineValue = machineCard.getDef();
            listener.onMessage("🛡️ DEF vs DEF");
        } else if (playerInAttackMode && !machineInAttackMode) {
            playerValue = playerCard.getAtk();
            machineValue = machineCard.getDef();
            listener.onMessage("⚔️ Jugador-> ATK vs IA-> DEF");
        } else {
            playerValue = playerCard.getDef();
            machineValue = machineCard.getAtk();
            listener.onMessage("⚔️ IA-> ATK vs Jugador-> DEF");
        }

        if (playerValue > machineValue) {
            return "PLAYER";
        } else if (machineValue > playerValue) {
            return "IA";
        } else {
            return "EMPATE";
        }
    }

    private void endGame(String message) {
        gameActive = false;
        listener.onMessage("═══════════════════════");
        listener.onMessage(message);
        listener.onMessage("═══════════════════════");
        listener.onMessage("");
        listener.onMessage("🔄 Presiona 'RECARGAR CARTAS' para jugar de nuevo");
        listener.onDuelEnd(message, playerScore, machineScore);
    }

    public boolean isGameActive() {
        return gameActive;
    }
    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }
    public int getCurrentRound() {
        return currentRound;
    }
    public int getPlayerScore() {
        return playerScore;
    }
    public int getMachineScore() {
        return machineScore;
    }
    public boolean[] getPlayerCardsUsed() {
        return playerCardsUsed;
    }
    public boolean[] getMachineCardsUsed() {
        return machineCardsUsed;
    }
}