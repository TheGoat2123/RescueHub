package ru.rescuehub.view;

import ru.rescuehub.controller.ReportController;
import ru.rescuehub.model.*;
import ru.rescuehub.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ReportsPanel extends JPanel {

    private final ReportController controller;
    private final Consumer<Report> onOpenDetails;
    private final Consumer<Void> onRefreshNeeded;

    private final JTabbedPane tabs = new JTabbedPane();
    private final ReportTableModel lostModel = new ReportTableModel();
    private final ReportTableModel foundModel = new ReportTableModel();
    private final JTable lostTable = new JTable(lostModel);
    private final JTable foundTable = new JTable(foundModel);

    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> districtFilter = new JComboBox<>();
    private final JComboBox<String> speciesFilter = new JComboBox<>();
    private final JComboBox<String> statusFilter = new JComboBox<>();

    public ReportsPanel(ReportController controller, Consumer<Report> onOpenDetails, Consumer<Void> onRefreshNeeded) {
        this.controller = controller;
        this.onOpenDetails = onOpenDetails;
        this.onRefreshNeeded = onRefreshNeeded;

        setLayout(new BorderLayout(0, 12));
        setBackground(UIConstants.BACKGROUND);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Filters
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setOpaque(false);

        districtFilter.addItem("Все районы");
        for (String d : UIConstants.DISTRICTS) districtFilter.addItem(d);

        speciesFilter.addItem("Все виды");
        for (Species s : Species.values()) speciesFilter.addItem(s.name());

        statusFilter.addItem("Все статусы");
        for (ReportStatus s : ReportStatus.values()) statusFilter.addItem(s.name());

        filterBar.add(new JLabel("Поиск:"));
        filterBar.add(searchField);
        filterBar.add(new JLabel("Район:"));
        filterBar.add(districtFilter);
        filterBar.add(new JLabel("Вид:"));
        filterBar.add(speciesFilter);
        filterBar.add(new JLabel("Статус:"));
        filterBar.add(statusFilter);

        JButton applyBtn = new JButton("Применить");
        applyBtn.addActionListener(e -> refresh());
        filterBar.add(applyBtn);

        add(filterBar, BorderLayout.NORTH);

        // Tables
        setupTable(lostTable);
        setupTable(foundTable);

        JScrollPane lostScroll = new JScrollPane(lostTable);
        JScrollPane foundScroll = new JScrollPane(foundTable);
        lostScroll.getViewport().setBackground(UIConstants.CARD_BG);
        foundScroll.getViewport().setBackground(UIConstants.CARD_BG);
        tabs.addTab("Потерялись", lostScroll);
        tabs.addTab("Найдены", foundScroll);
        add(tabs, BorderLayout.CENTER);

        // Double click
        lostTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) openSelected(lostTable, lostModel);
            }
        });
        foundTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) openSelected(foundTable, foundModel);
            }
        });
    }

    private void setupTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(UIConstants.NORMAL_FONT);
        table.setForeground(UIConstants.TEXT_PRIMARY);
        table.setBackground(UIConstants.CARD_BG);
        table.setGridColor(UIConstants.BORDER);
        table.setSelectionBackground(new Color(207, 235, 225));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UIConstants.HEADER_FONT);
        table.getTableHeader().setBackground(new Color(222, 239, 232));
        table.getTableHeader().setForeground(UIConstants.TEXT_PRIMARY);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
    }

    private void openSelected(JTable table, ReportTableModel model) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            onOpenDetails.accept(model.getReportAt(row));
        }
    }

    public void refresh() {
        try {
            String q = searchField.getText().trim();
            String dist = districtFilter.getSelectedIndex() == 0 ? null : (String) districtFilter.getSelectedItem();
            Species sp = speciesFilter.getSelectedIndex() == 0 ? null : Species.valueOf((String) speciesFilter.getSelectedItem());
            ReportStatus st = statusFilter.getSelectedIndex() == 0 ? null : ReportStatus.valueOf((String) statusFilter.getSelectedItem());

            List<Report> lost;
            List<Report> found;
            if (!q.isEmpty()) {
                List<Report> all = controller.search(q);
                lost = all.stream().filter(r -> r.getKind() == ReportKind.LOST).toList();
                found = all.stream().filter(r -> r.getKind() == ReportKind.FOUND).toList();
            } else {
                lost = controller.getFiltered(ReportKind.LOST, dist, sp, st);
                found = controller.getFiltered(ReportKind.FOUND, dist, sp, st);
            }
            lostModel.setData(lost);
            foundModel.setData(found);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Table Model ---
    static class ReportTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Вид", "Окрас", "Район", "Дата", "Статус"};
        private List<Report> data = new ArrayList<>();

        public void setData(List<Report> data) {
            this.data = data != null ? data : new ArrayList<>();
            fireTableDataChanged();
        }

        public Report getReportAt(int row) {
            return data.get(row);
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Report r = data.get(row);
            return switch (col) {
                case 0 -> r.getId();
                case 1 -> r.getSpecies();
                case 2 -> r.getColor();
                case 3 -> r.getDistrict();
                case 4 -> r.getEventDate();
                case 5 -> r.getStatus();
                default -> "";
            };
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof ReportStatus status) {
                setText(status.name());
                if (!isSelected) {
                    switch (status) {
                        case OPEN -> setForeground(UIConstants.ACCENT_DARK);
                        case RESOLVED -> setForeground(UIConstants.SUCCESS);
                        case ARCHIVED -> setForeground(UIConstants.TEXT_SECONDARY);
                    }
                }
            }
            return c;
        }
    }
}
