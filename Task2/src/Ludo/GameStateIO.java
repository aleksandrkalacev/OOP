package Ludo;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GameStateIO {

    public record SavedGameState(
            int turnCount,
            int turnIdx,
            int consecutiveSixes,
            boolean bonusAdvancesEnabled,
            Board board
    ) {
    }
    /**
     * Сериализует состояние партии и текущие позиции всех фишек в JSON-файл.
     *
     * @param path путь к целевому JSON-файлу
     * @param state сохраняемое состояние игры
     * @throws IOException при ошибке записи в файл
     */
    public static void saveToFile(Path path, SavedGameState state) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"turnCount\": ").append(state.turnCount()).append(",\n");
        sb.append("  \"turnIdx\": ").append(state.turnIdx()).append(",\n");
        sb.append("  \"consecutiveSixes\": ").append(state.consecutiveSixes()).append(",\n");
        sb.append("  \"bonusAdvancesEnabled\": ").append(state.bonusAdvancesEnabled()).append(",\n");
        sb.append("  \"tokens\": [\n");

        List<Token> tokens = state.board().getAllTokens();
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            String comma = (i < tokens.size() - 1) ? "," : "";
            sb.append("    {\"owner\": \"").append(t.getOwner().name())
                    .append("\", \"id\": ").append(t.getId())
                    .append(", \"progress\": ").append(t.getProgress())
                    .append("}").append(comma).append("\n");
        }

        sb.append("  ]\n");
        sb.append("}\n");
        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Загружает состояние партии и восстанавливает прогресс всех фишек из JSON-файла.
     *
     * @param path путь к файлу сохранения
     * @return восстановленное состояние партии
     * @throws IOException при ошибке чтения файла
     */
    public static SavedGameState loadFromFile(Path path) throws IOException {
        int turnCount = 0;
        int turnIdx = 0;
        int consecutiveSixes = 0;
        boolean bonusAdvances = true;
        Board board = new Board();

        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            line = line.trim();

            if (line.startsWith("\"turnCount\":")) {
                turnCount = Integer.parseInt(between(line, ": ", ","));
            } else if (line.startsWith("\"turnIdx\":")) {
                turnIdx = Integer.parseInt(between(line, ": ", ","));
            } else if (line.startsWith("\"consecutiveSixes\":")) {
                consecutiveSixes = Integer.parseInt(between(line, ": ", ","));
            } else if (line.startsWith("\"bonusAdvancesEnabled\":")) {
                bonusAdvances = Boolean.parseBoolean(between(line, ": ", ","));
            } else if (line.startsWith("{\"owner\":")) {
                Color owner = Color.valueOf(between(line, "\"owner\": \"", "\""));
                int id = Integer.parseInt(between(line, "\"id\": ", ","));
                int progress = Integer.parseInt(between(line, "\"progress\": ", "}"));
                board.setTokenProgress(owner, id, progress);
            }
        }

        return new SavedGameState(turnCount, turnIdx, consecutiveSixes, bonusAdvances, board);
    }

    /**
     * Извлекает подстроку, расположенную между строками {@code start} и {@code end}.
     *
     * @param text исходная строка
     * @param start левый разделитель
     * @param end правый разделитель
     * @return найденная подстрока между разделителями
     */
    private static String between(String text, String start, String end) {
        int a = text.indexOf(start) + start.length();
        int b = text.indexOf(end, a);
        return text.substring(a, b);
    }
}