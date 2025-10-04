package yugiApi;

public interface BattleListener {
    void onDuelStart(boolean isPlayerTurn);
    void onRoundStart(int round);
    void onCardSelected(Card card, boolean isPlayer, int cardIndex);
    void onBattleResult(Card playerCard, Card machineCard, boolean playerInAttack, boolean machineInAttack, String winner);
    void onScoreUpdate(int playerScore, int machineScore);
    void onTurnChange(boolean isPlayerTurn);
    void onDuelEnd(String winner, int playerScore, int machineScore);
    void onMessage(String message);
}

