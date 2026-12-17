package Ludo;

public record GameResult(
        Color winner,
        String winnerStrategy,
        int turns,
        boolean bonusAdvancesEnabled
) {
}