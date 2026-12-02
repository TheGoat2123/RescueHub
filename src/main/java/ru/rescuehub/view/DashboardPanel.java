package ru.rescuehub.view;

import ru.rescuehub.controller.ReportController;
import ru.rescuehub.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class DashboardPanel extends JPanel {

    private final ReportController reportController;
    private final JLabel lostLabel = new JLabel("—");
    private final JLabel foundLabel = new JLabel("—");
    private final JLabel pendingLabel = new JLabel("—");
    private final JLabel resolvedLabel = new JLabel("—");

    public DashboardPanel(ReportController reportController) {
        this.reportController = reportController;
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);
        setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Сводка");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 2, 0, 0));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 18, 0));
        cards.setOpaque(false);
        cards.add(createCard("Активные потерянные", lostLabel, UIConstants.DANGER));
        cards.add(createCard("Активные найденные", foundLabel, UIConstants.WARNING));
        cards.add(createCard("Ожидают проверки", pendingLabel, UIConstants.INFO));
        cards.add(createCard("Успешно завершённые", resolvedLabel, UIConstants.SUCCESS));
        add(cards, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new SoftCard(accent);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        heading.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setBackground(accent);
        dot.setOpaque(false);
        heading.add(new AccentDot(accent));

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 14));
        t.setForeground(UIConstants.TEXT_PRIMARY);
        heading.add(t);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 38));
        valueLabel.setForeground(accent);
        valueLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JLabel hint = new JLabel("Всего в системе");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel numberBlock = new JPanel();
        numberBlock.setOpaque(false);
        numberBlock.setLayout(new BoxLayout(numberBlock, BoxLayout.Y_AXIS));
        numberBlock.add(valueLabel);
        numberBlock.add(Box.createVerticalStrut(2));
        numberBlock.add(hint);

        card.add(heading, BorderLayout.NORTH);
        card.add(numberBlock, BorderLayout.CENTER);
        return card;
    }

    private static class AccentDot extends JPanel {
        private final Color color;
        AccentDot(Color color) {
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(12, 12));
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(color);
            g.fillOval(0, 0, 11, 11);
        }
    }

    private static class SoftCard extends JPanel {
        private final Color accent;
        SoftCard(Color accent) {
            this.accent = accent;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g.setColor(new Color(36, 76, 130, 22));
            g.fill(new RoundRectangle2D.Float(2, 5, w - 4, h - 7, 24, 24));
            g.setColor(UIConstants.CARD_BG);
            g.fill(new RoundRectangle2D.Float(1, 1, w - 3, h - 8, 24, 24));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 65));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new RoundRectangle2D.Float(1, 1, w - 3, h - 8, 24, 24));
            // A restrained color accent along the lower edge, rather than a solid saturated card.
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 24));
            g.fill(new RoundRectangle2D.Float(2, h - 30, w - 5, 20, 18, 18));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setPaint(new GradientPaint(0, 0, new Color(245, 249, 255), 0, getHeight(), new Color(225, 238, 255)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
        super.paintComponent(graphics);
    }

    public void refresh() {
        try {
            int[] stats = reportController.getDashboardStats();
            lostLabel.setText(String.valueOf(stats[0]));
            foundLabel.setText(String.valueOf(stats[1]));
            pendingLabel.setText(String.valueOf(stats[2]));
            resolvedLabel.setText(String.valueOf(stats[3]));
        } catch (Exception e) {
            lostLabel.setText("?");
            foundLabel.setText("?");
            pendingLabel.setText("?");
            resolvedLabel.setText("?");
        }
    }
}
