package game;

import javax.swing.*;
import java.io.*;
import java.util.*;

public class GameStats {
    private static final String FILE = "stats.txt";
    private Map<String, Integer> stats = new HashMap<>();

    public GameStats() {
        load();
    }

    private void load() {
        try {
            File file = new File(FILE);
            if (!file.exists()) {
                return;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    try {
                        String name = parts[0];
                        int wins = Integer.parseInt(parts[1]);
                        stats.put(name, wins);
                    } catch (Exception e) {
                        // Skip errors
                    }
                }
            }

            reader.close();

        } catch (Exception e) {
            System.out.println("Could not load statistics");
        }
    }

    private void save() {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(FILE));

            for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                writer.println(entry.getKey() + " " + entry.getValue());
            }

            writer.close();

        } catch (Exception e) {
            System.out.println("Could not save statistics");
        }
    }

    public void addWin(String playerName) {
        int wins = stats.getOrDefault(playerName, 0);
        stats.put(playerName, wins + 1);
        save();
    }

    public int getWins(String playerName) {
        return stats.getOrDefault(playerName, 0);
    }

    public List<String> getTop10() {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(stats.entrySet());

        entries.sort((a, b) -> b.getValue() - a.getValue());

        List<String> result = new ArrayList<>();
        int limit = Math.min(10, entries.size());

        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            result.add((i + 1) + ". " + entry.getKey() + " - " + entry.getValue() + " wins");
        }

        return result;
    }

    public void showTop10() {
        List<String> top10 = getTop10();

        if (top10.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "No statistics yet",
                    "Top 10",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append("Top 10 players:\n\n");

        for (String line : top10) {
            message.append(line).append("\n");
        }

        JOptionPane.showMessageDialog(null,
                message.toString(),
                "Statistics",
                JOptionPane.INFORMATION_MESSAGE);
    }
}