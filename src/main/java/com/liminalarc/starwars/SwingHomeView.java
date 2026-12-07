package com.liminalarc.starwars;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class SwingHomeView implements HomeView {
    private final JPanel cardsPanel = new JPanel();
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = new JButton("Search");
    private Consumer<String> searchAction = ignored -> { };
    private Consumer<CharacterAttribute> attributeSelectionAction = ignored -> { };
    private Consumer<List<AttributeField>> showSelectedAttribute;
    private final JFrame frame;

    public SwingHomeView() {
        frame = new JFrame("Star Wars Characters");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        cardsPanel.setLayout(new javax.swing.BoxLayout(cardsPanel, javax.swing.BoxLayout.Y_AXIS));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchField.addActionListener(event -> searchAction.accept(searchField.getText()));
        searchButton.addActionListener(event -> searchAction.accept(searchField.getText()));
        frame.add(searchPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(cardsPanel), BorderLayout.CENTER);
        frame.setPreferredSize(new Dimension(360, 240));
        frame.pack();
        frame.setLocationByPlatform(true);
    }

    public void show() {
        frame.setVisible(true);
    }

    @Override
    public void displayCharacters(List<StarWarsCharacter> characters) {
        cardsPanel.removeAll();
        for (int index = 0; index < characters.size(); index++) {
            JPanel card = createCard(characters.get(index));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            cardsPanel.add(card);
            if (index < characters.size() - 1) {
                cardsPanel.add(javax.swing.Box.createVerticalStrut(8));
            }
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(StarWarsCharacter character) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEtchedBorder());
        JButton toggle = new JButton(character.name());
        List<AttributeField> fields = character.attributes().entrySet().stream()
                .filter(field -> !field.getKey().equalsIgnoreCase("url"))
                .map(field -> new AttributeField(field.getKey(), field.getValue()))
                .toList();
        card.add(toggle, BorderLayout.NORTH);
        if (fields.isEmpty()) {
            return card;
        }
        JPanel attributesPanel = createAttributeFields(fields, this::requestAttribute);
        attributesPanel.setVisible(false);
        toggle.addActionListener(event -> {
            attributesPanel.setVisible(!attributesPanel.isVisible());
            card.revalidate();
            card.repaint();
        });
        card.add(attributesPanel, BorderLayout.CENTER);
        return card;
    }

    private static JPanel createLinkCard(CharacterAttribute attribute,
            BiConsumer<CharacterAttribute, Consumer<List<AttributeField>>> requestAttribute) {
        JPanel linkCard = new JPanel(new BorderLayout());
        linkCard.setBorder(BorderFactory.createEtchedBorder());
        JButton header = new JButton();
        header.putClientProperty("html.disable", Boolean.TRUE);
        header.setText(attribute.name());
        header.setHorizontalAlignment(JButton.LEADING);
        header.setContentAreaFilled(false);
        JPanel expanded = new JPanel(new BorderLayout());
        expanded.setBorder(BorderFactory.createTitledBorder(attribute.name()));
        JButton minimize = new JButton("Minimize");
        Runnable showDetails = () -> {
            header.setVisible(false);
            expanded.setVisible(true);
            minimize.requestFocusInWindow();
        };
        minimize.addActionListener(event -> {
            expanded.setVisible(false);
            header.setVisible(true);
            header.requestFocusInWindow();
        });
        expanded.add(minimize, BorderLayout.NORTH);
        header.addActionListener(event -> {
            if (expanded.getParent() != null) {
                showDetails.run();
                return;
            }
            requestAttribute.accept(attribute, fields -> {
                expanded.add(createAttributeFields(fields, requestAttribute), BorderLayout.CENTER);
                linkCard.add(expanded, BorderLayout.CENTER);
                showDetails.run();
            });
        });
        linkCard.add(header, BorderLayout.NORTH);
        return linkCard;
    }

    private void requestAttribute(CharacterAttribute attribute, Consumer<List<AttributeField>> showFields) {
        showSelectedAttribute = showFields;
        try {
            attributeSelectionAction.accept(attribute);
        } finally {
            showSelectedAttribute = null;
        }
    }

    @Override
    public void displayError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void setSearchAction(Consumer<String> searchAction) {
        this.searchAction = searchAction;
    }

    @Override
    public void setAttributeSelectionAction(Consumer<CharacterAttribute> attributeSelectionAction) {
        this.attributeSelectionAction = attributeSelectionAction;
    }

    @Override
    public void displayAttributeInformation(String attributeName, List<AttributeField> fields) {
        if (showSelectedAttribute != null) {
            showSelectedAttribute.accept(fields);
        }
    }

    static JPanel createAttributeFields(List<AttributeField> fields,
            BiConsumer<CharacterAttribute, Consumer<List<AttributeField>>> requestAttribute) {
        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        for (AttributeField field : fields) {
            if (field.label().equalsIgnoreCase("url")) {
                continue;
            }
            if (field.value().startsWith("http://") || field.value().startsWith("https://")) {
                details.add(createLinkCard(new CharacterAttribute(field.label(), field.value()), requestAttribute));
                continue;
            }
            JPanel row = new JPanel(new BorderLayout(0, 2));
            row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

            JLabel label = new JLabel();
            label.putClientProperty("html.disable", Boolean.TRUE);
            label.setText(field.label());
            label.setFont(label.getFont().deriveFont(Font.BOLD));
            JTextArea value = new JTextArea(field.value());
            value.setFont(label.getFont().deriveFont(Font.PLAIN));
            value.setLineWrap(true);
            value.setWrapStyleWord(true);
            value.setEditable(false);
            value.setOpaque(false);
            label.setLabelFor(value);

            row.add(label, BorderLayout.NORTH);
            row.add(value, BorderLayout.CENTER);
            details.add(row);
        }
        if (details.getComponentCount() == 0) {
            details.add(new JLabel("No information available"));
        }
        return details;
    }
}
