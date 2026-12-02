package ru.rescuehub.view;

import ru.rescuehub.controller.MatchController;
import ru.rescuehub.controller.ReportController;
import ru.rescuehub.model.Report;
import ru.rescuehub.model.ReportStatus;
import ru.rescuehub.service.MatchService;
import ru.rescuehub.service.ReportService;
import ru.rescuehub.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private final ReportController reportController;
    private final MatchController matchController;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private DashboardPanel dashboardPanel;
    private ReportsPanel reportsPanel;
    private MatchesPanel matchesPanel;
    private ReportForm reportForm;

    private JPanel formContainer;
    private JButton saveFormBtn;
    private JButton cancelFormBtn;
    private JButton archiveBtn;
    private JButton findForThisBtn;

    private Report currentDetailsReport;

    public MainFrame(ReportController reportController, MatchController matchController) {
        this.reportController = reportController;
        this.matchController = matchController;

        setTitle("Rescue Hub — Система поиска потерянных животных");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        content.setBackground(UIConstants.BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.ACCENT_DARK);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("RESCUE HUB");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JButton newReportBtn = new JButton("Новое объявление");
        newReportBtn.setFocusPainted(false);
        newReportBtn.setFont(UIConstants.NORMAL_FONT);
        newReportBtn.setBackground(new Color(239, 247, 255));
        newReportBtn.setForeground(UIConstants.ACCENT_DARK);
        newReportBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 224, 248)), new EmptyBorder(6, 12, 6, 12)));
        newReportBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newReportBtn.addActionListener(e -> showNewForm());
        header.add(newReportBtn, BorderLayout.EAST);

        // Navigation
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        nav.setBackground(new Color(226, 239, 255));
        JButton dashBtn = navButton("Сводка", "dashboard");
        JButton reportsBtn = navButton("Каталог", "reports");
        JButton matchesBtn = navButton("Совпадения", "matches");
        nav.add(dashBtn);
        nav.add(reportsBtn);
        nav.add(matchesBtn);

        // Content panels
        dashboardPanel = new DashboardPanel(reportController);
        reportsPanel = new ReportsPanel(reportController, this::showDetails, v -> refreshAll());
        matchesPanel = new MatchesPanel(matchController, v -> refreshAll());

        content.add(dashboardPanel, "dashboard");
        content.add(reportsPanel, "reports");
        content.add(matchesPanel, "matches");
        content.add(createFormPanel(), "form");
        content.add(createDetailsPanel(), "details");

        // Layout
        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(nav, BorderLayout.CENTER);
        // Wait, better structure:
        JPanel center = new JPanel(new BorderLayout());
        center.add(nav, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Initial load
        SwingUtilities.invokeLater(this::refreshAll);
        cardLayout.show(content, "dashboard");
    }

    private JButton navButton(String text, String card) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(UIConstants.NORMAL_FONT);
        b.setForeground(UIConstants.TEXT_PRIMARY);
        b.setBackground(UIConstants.CARD_BG);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.BORDER), new EmptyBorder(5, 12, 5, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            if ("dashboard".equals(card)) dashboardPanel.refresh();
            if ("reports".equals(card)) reportsPanel.refresh();
            if ("matches".equals(card)) matchesPanel.refresh();
            cardLayout.show(content, card);
        });
        return b;
    }

    private JPanel createFormPanel() {
        formContainer = new JPanel(new BorderLayout(0, 12));
        formContainer.setBackground(UIConstants.BACKGROUND);
        formContainer.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel h = new JLabel("Создание / редактирование объявления");
        h.setFont(UIConstants.HEADER_FONT);
        formContainer.add(h, BorderLayout.NORTH);

        reportForm = new ReportForm();
        formContainer.add(new JScrollPane(reportForm), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        cancelFormBtn = new JButton("Отмена");
        saveFormBtn = new JButton("Сохранить");
        saveFormBtn.setBackground(UIConstants.ACCENT);
        saveFormBtn.setForeground(Color.WHITE);
        saveFormBtn.setFocusPainted(false);

        cancelFormBtn.addActionListener(e -> cardLayout.show(content, "reports"));
        saveFormBtn.addActionListener(e -> saveForm());

        buttons.add(cancelFormBtn);
        buttons.add(saveFormBtn);
        formContainer.add(buttons, BorderLayout.SOUTH);
        return formContainer;
    }

    private JPanel detailsPanel;
    private JTextArea detailsArea;

    private JPanel createDetailsPanel() {
        detailsPanel = new JPanel(new BorderLayout(0, 12));
        detailsPanel.setBackground(UIConstants.BACKGROUND);
        detailsPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel h = new JLabel("Подробности объявления");
        h.setFont(UIConstants.HEADER_FONT);
        detailsPanel.add(h, BorderLayout.NORTH);

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(UIConstants.NORMAL_FONT);
        detailsArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        detailsPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton backBtn = new JButton("Назад");
        backBtn.addActionListener(e -> {
            reportsPanel.refresh();
            cardLayout.show(content, "reports");
        });

        archiveBtn = new JButton("Архивировать");
        archiveBtn.addActionListener(e -> archiveCurrent());

        JButton editBtn = new JButton("Редактировать");
        editBtn.addActionListener(e -> {
            if (currentDetailsReport != null && currentDetailsReport.getStatus() == ReportStatus.OPEN) {
                reportForm.fillFrom(currentDetailsReport);
                cardLayout.show(content, "form");
            }
        });

        findForThisBtn = new JButton("Найти совпадения");
        findForThisBtn.addActionListener(e -> findForCurrent());

        buttons.add(backBtn);
        buttons.add(editBtn);
        buttons.add(archiveBtn);
        buttons.add(findForThisBtn);
        detailsPanel.add(buttons, BorderLayout.SOUTH);
        return detailsPanel;
    }

    private void showNewForm() {
        reportForm.clear();
        cardLayout.show(content, "form");
    }

    private void showDetails(Report r) {
        currentDetailsReport = r;
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(r.getId()).append("\n");
        sb.append("Тип: ").append(r.getKind()).append("\n");
        sb.append("Вид: ").append(r.getSpecies()).append("\n");
        sb.append("Размер: ").append(r.getSize()).append("\n");
        sb.append("Окрас: ").append(r.getColor()).append("\n");
        sb.append("Район: ").append(r.getDistrict()).append("\n");
        sb.append("Дата происшествия: ").append(r.getEventDate()).append("\n");
        sb.append("Статус: ").append(r.getStatus()).append("\n");
        sb.append("Создано: ").append(r.getCreatedAt()).append("\n\n");
        sb.append("Описание:\n").append(r.getDescription()).append("\n\n");
        sb.append("Контакт: ").append(r.getContact());
        detailsArea.setText(sb.toString());

        boolean isOpen = r.getStatus() == ReportStatus.OPEN;
        archiveBtn.setEnabled(isOpen);
        findForThisBtn.setEnabled(isOpen);

        cardLayout.show(content, "details");
    }

    private void saveForm() {
        try {
            Report r = reportForm.toReport();
            if (r.getId() == null) {
                long id = reportController.createReport(r);
                JOptionPane.showMessageDialog(this, "Объявление создано (ID " + id + ")", "Успех", JOptionPane.INFORMATION_MESSAGE);
            } else {
                reportController.updateReport(r);
                JOptionPane.showMessageDialog(this, "Объявление обновлено", "Успех", JOptionPane.INFORMATION_MESSAGE);
            }
            refreshAll();
            cardLayout.show(content, "reports");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка валидации", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void archiveCurrent() {
        if (currentDetailsReport == null) return;
        int ans = JOptionPane.showConfirmDialog(this,
                "Архивировать объявление #" + currentDetailsReport.getId() + "?\nВсе ожидающие совпадения будут отклонены.",
                "Архивирование", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            reportController.archiveReport(currentDetailsReport.getId());
            refreshAll();
            cardLayout.show(content, "reports");
            JOptionPane.showMessageDialog(this, "Объявление архивировано", "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void findForCurrent() {
        if (currentDetailsReport == null) return;
        findForThisBtn.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                matchController.findMatchesForReport(currentDetailsReport.getId());
                return null;
            }

            @Override
            protected void done() {
                findForThisBtn.setEnabled(true);
                try {
                    get();
                    matchesPanel.refresh();
                    refreshAll();
                    cardLayout.show(content, "matches");
                    JOptionPane.showMessageDialog(MainFrame.this, "Поиск по объявлению выполнен", "Готово", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void refreshAll() {
        dashboardPanel.refresh();
        reportsPanel.refresh();
        matchesPanel.refresh();
    }
}
