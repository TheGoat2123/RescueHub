package ru.rescuehub;

import ru.rescuehub.controller.MatchController;
import ru.rescuehub.controller.ReportController;
import ru.rescuehub.repository.SQLiteConnection;
import ru.rescuehub.service.MatchService;
import ru.rescuehub.service.ReportService;
import ru.rescuehub.view.MainFrame;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class App {

    public static void main(String[] args) {
        // Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                SQLiteConnection.initDatabase();

                // Seed if empty
                seedIfNeeded();

                MatchService matchService = new MatchService();
                ReportService reportService = new ReportService(matchService);

                ReportController reportController = new ReportController(reportService, matchService);
                MatchController matchController = new MatchController(matchService);

                MainFrame frame = new MainFrame(reportController, matchController);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Ошибка запуска: " + e.getMessage(),
                        "Критическая ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void seedIfNeeded() {
        try {
            var repo = new ru.rescuehub.repository.ReportRepository();
            if (repo.findAll().isEmpty()) {
                Path seed = Path.of("sql/seed.sql");
                if (Files.exists(seed)) {
                    // Simple execution of seed
                    String sql = Files.readString(seed);
                    try (var conn = SQLiteConnection.getConnection();
                         var stmt = conn.createStatement()) {
                        for (String s : sql.split(";")) {
                            String trimmed = s.trim();
                            if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                                stmt.execute(trimmed);
                            }
                        }
                    }
                    System.out.println("База наполнена тестовыми данными из seed.sql");
                }
            }
        } catch (Exception e) {
            System.err.println("Не удалось выполнить seed: " + e.getMessage());
        }
    }
}
