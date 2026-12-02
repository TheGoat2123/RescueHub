package ru.rescuehub.view;

import ru.rescuehub.controller.MatchController;
import ru.rescuehub.model.Match;
import ru.rescuehub.model.Report;
import ru.rescuehub.service.MatchScorer;
import ru.rescuehub.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MatchesPanel extends JPanel {

    private final MatchController controller;
    private final Consumer<Void> onDataChanged;

    private final MatchTableModel pendingModel = new MatchTableModel();
    private final MatchTableModel historyModel = new MatchTableModel();
    private final JTable pendingTable = new JTable(pendingModel);
    private final JTable historyTable = new JTable(historyModel);

    private final JButton confirmBtn = new JButton("Подтвердить");
    private final JButton rejectBtn = new JButton("Отклонить");
    private final JButton findBtn = new JButton("Найти совпадения");
    private final JTextArea breakdownArea = new JTextArea(6, 40);

    public MatchesPanel(MatchController controller, Consumer<Void> onDataChanged) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(UIConstants.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top buttons
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        findBtn.setBackground(UIConstants.ACCENT);
        findBtn.setForeground(Color.WHITE);
        findBtn.setFocusPainted(false);
        findBtn.addActionListener(e -> runFindMatches());
        top.add(findBtn);
        top.add(confirmBtn);
        top.add(rejectBtn);

        confirmBtn.addActionListener(e -> doConfirm());
        rejectBtn.addActionListener(e -> doReject());
        confirmBtn.setEnabled(false);
        rejectBtn.setEnabled(false);

        add(top, BorderLayout.NORTH);

        // Center: tables + breakdown
        styleTable(pendingTable);
        styleTable(historyTable);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.55);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ожидают проверки", new JScrollPane(pendingTable));
        tabs.addTab("История (подтверждённые)", new JScrollPane(historyTable));
        split.setTopComponent(tabs);

        breakdownArea.setEditable(false);
        breakdownArea.setBackground(UIConstants.CARD_BG);
        breakdownArea.setForeground(UIConstants.TEXT_PRIMARY);
        breakdownArea.setFont(UIConstants.NORMAL_FONT);
        breakdownArea.setBorder(BorderFactory.createTitledBorder("Расшифровка выбранного совпадения"));
        split.setBottomComponent(new JScrollPane(breakdownArea));

        add(split, BorderLayout.CENTER);

        pendingTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelection();
        });
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                confirmBtn.setEnabled(false);
                rejectBtn.setEnabled(false);
                showBreakdownFromHistory();
            }
        });
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(UIConstants.NORMAL_FONT);
        table.setForeground(UIConstants.TEXT_PRIMARY);
        table.setBackground(UIConstants.CARD_BG);
        table.setGridColor(UIConstants.BORDER);
        table.setSelectionBackground(new Color(207, 235, 225));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(UIConstants.HEADER_FONT);
        table.getTableHeader().setBackground(new Color(222, 239, 232));
        table.getTableHeader().setForeground(UIConstants.TEXT_PRIMARY);
    }

    private void updateSelection() {
        int row = pendingTable.getSelectedRow();
        boolean selected = row >= 0;
        confirmBtn.setEnabled(selected);
        rejectBtn.setEnabled(selected);
        if (selected) {
            Match m = pendingModel.getAt(row);
            showBreakdown(m);
        } else {
            breakdownArea.setText("");
        }
    }

    private void showBreakdown(Match m) {
        if (m.getLostReport() == null || m.getFoundReport() == null) {
            breakdownArea.setText("Данные объявлений не загружены");
            return;
        }
        MatchScorer.ScoreBreakdown b = controller.getBreakdown(m.getLostReport(), m.getFoundReport());
        StringBuilder sb = new StringBuilder();
        sb.append("LOST #").append(m.getLostId()).append("  vs  FOUND #").append(m.getFoundId()).append("\n");
        sb.append("Общий балл: ").append(m.getScore()).append("\n\n");
        if (b != null) {
            sb.append(b.toString()).append("\n\n");
        }
        Report lost = m.getLostReport();
        Report found = m.getFoundReport();
        sb.append("Потерянное: ").append(lost.getSpecies()).append(", ").append(lost.getColor())
                .append(", ").append(lost.getSize()).append(", район ").append(lost.getDistrict())
                .append(", ").append(lost.getEventDate()).append("\n");
        sb.append("Найденное:  ").append(found.getSpecies()).append(", ").append(found.getColor())
                .append(", ").append(found.getSize()).append(", район ").append(found.getDistrict())
                .append(", ").append(found.getEventDate());
        breakdownArea.setText(sb.toString());
    }

    private void showBreakdownFromHistory() {
        int row = historyTable.getSelectedRow();
        if (row >= 0) {
            showBreakdown(historyModel.getAt(row));
        }
    }

    private void runFindMatches() {
        findBtn.setEnabled(false);
        confirmBtn.setEnabled(false);
        rejectBtn.setEnabled(false);
        new SwingWorker<List<Match>, Void>() {
            @Override
            protected List<Match> doInBackground() throws Exception {
                return controller.findMatches();
            }

            @Override
            protected void done() {
                findBtn.setEnabled(true);
                try {
                    get();
                    refresh();
                    onDataChanged.accept(null);
                    JOptionPane.showMessageDialog(MatchesPanel.this,
                            "Поиск завершён. Кандидаты обновлены.", "Готово", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MatchesPanel.this,
                            "Ошибка поиска: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void doConfirm() {
        int row = pendingTable.getSelectedRow();
        if (row < 0) return;
        Match m = pendingModel.getAt(row);

        int ans = JOptionPane.showConfirmDialog(this,
                "Подтвердить совпадение LOST #" + m.getLostId() + " и FOUND #" + m.getFoundId() +
                        " (балл " + m.getScore() + ")?\nОба объявления будут закрыты как RESOLVED.",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;

        confirmBtn.setEnabled(false);
        rejectBtn.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.confirm(m.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    refresh();
                    onDataChanged.accept(null);
                    JOptionPane.showMessageDialog(MatchesPanel.this, "Совпадение подтверждено.", "Успех", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MatchesPanel.this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    confirmBtn.setEnabled(true);
                    rejectBtn.setEnabled(true);
                }
            }
        }.execute();
    }

    private void doReject() {
        int row = pendingTable.getSelectedRow();
        if (row < 0) return;
        Match m = pendingModel.getAt(row);

        int ans = JOptionPane.showConfirmDialog(this,
                "Отклонить совпадение #" + m.getId() + "?", "Отклонение", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;

        try {
            controller.reject(m.getId());
            refresh();
            onDataChanged.accept(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
        try {
            pendingModel.setData(controller.getPending());
            historyModel.setData(controller.getHistory());
            breakdownArea.setText("");
            confirmBtn.setEnabled(false);
            rejectBtn.setEnabled(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки совпадений: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class MatchTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "LOST", "FOUND", "Балл", "Статус", "Создано"};
        private List<Match> data = new ArrayList<>();

        public void setData(List<Match> data) {
            this.data = data != null ? data : new ArrayList<>();
            fireTableDataChanged();
        }

        public Match getAt(int row) { return data.get(row); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Match m = data.get(row);
            return switch (col) {
                case 0 -> m.getId();
                case 1 -> m.getLostId();
                case 2 -> m.getFoundId();
                case 3 -> m.getScore();
                case 4 -> m.getStatus();
                case 5 -> m.getCreatedAt() != null ? m.getCreatedAt().toLocalDate() : "";
                default -> "";
            };
        }
    }
}
