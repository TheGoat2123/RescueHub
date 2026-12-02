package ru.rescuehub.view;

import ru.rescuehub.model.*;
import ru.rescuehub.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReportForm extends JPanel {

    private final JComboBox<ReportKind> kindBox = new JComboBox<>(ReportKind.values());
    private final JComboBox<Species> speciesBox = new JComboBox<>(Species.values());
    private final JComboBox<AnimalSize> sizeBox = new JComboBox<>(AnimalSize.values());
    private final JComboBox<AnimalColor> colorBox = new JComboBox<>(AnimalColor.values());
    private final JComboBox<String> districtBox = new JComboBox<>(UIConstants.DISTRICTS);
    private final JTextField dateField = new JTextField(12);
    private final JTextArea descriptionArea = new JTextArea(4, 30);
    private final JTextField contactField = new JTextField(25);

    private Long editingId = null;

    public ReportForm() {
        setLayout(new GridBagLayout());
        setBackground(UIConstants.CARD_BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addLabelAndField("Тип *", kindBox, gbc, row++);
        addLabelAndField("Вид *", speciesBox, gbc, row++);
        addLabelAndField("Размер *", sizeBox, gbc, row++);
        addLabelAndField("Окрас *", colorBox, gbc, row++);
        addLabelAndField("Район *", districtBox, gbc, row++);
        addLabelAndField("Дата (YYYY-MM-DD) *", dateField, gbc, row++);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        add(new JLabel("Описание *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        add(new JScrollPane(descriptionArea), gbc);
        row++;

        addLabelAndField("Контакт *", contactField, gbc, row);

        dateField.setText(LocalDate.now().toString());
    }

    private void addLabelAndField(String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UIConstants.NORMAL_FONT);
        add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        add(field, gbc);
    }

    public void clear() {
        editingId = null;
        kindBox.setSelectedIndex(0);
        speciesBox.setSelectedIndex(0);
        sizeBox.setSelectedIndex(0);
        colorBox.setSelectedIndex(0);
        districtBox.setSelectedIndex(0);
        dateField.setText(LocalDate.now().toString());
        descriptionArea.setText("");
        contactField.setText("");
    }

    public void fillFrom(Report r) {
        editingId = r.getId();
        kindBox.setSelectedItem(r.getKind());
        speciesBox.setSelectedItem(r.getSpecies());
        sizeBox.setSelectedItem(r.getSize());
        colorBox.setSelectedItem(r.getColor());
        districtBox.setSelectedItem(r.getDistrict());
        dateField.setText(r.getEventDate().toString());
        descriptionArea.setText(r.getDescription());
        contactField.setText(r.getContact());
    }

    public Report toReport() {
        Report r = new Report();
        r.setId(editingId);
        r.setKind((ReportKind) kindBox.getSelectedItem());
        r.setSpecies((Species) speciesBox.getSelectedItem());
        r.setSize((AnimalSize) sizeBox.getSelectedItem());
        r.setColor((AnimalColor) colorBox.getSelectedItem());
        r.setDistrict((String) districtBox.getSelectedItem());
        try {
            r.setEventDate(LocalDate.parse(dateField.getText().trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Неверный формат даты. Используйте YYYY-MM-DD");
        }
        r.setDescription(descriptionArea.getText());
        r.setContact(contactField.getText());
        return r;
    }

    public Long getEditingId() {
        return editingId;
    }
}
