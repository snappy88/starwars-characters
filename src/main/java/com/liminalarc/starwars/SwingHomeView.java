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
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public final class SwingHomeView implements HomeView {
    private final JPanel cardsPanel = new JPanel(new GridLayout(0, 1, 8, 8));
    private final JPanel attributeInformationPanel = new JPanel(new BorderLayout());
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = new JButton("Search");
    private Consumer<String> searchAction = ignored -> { };
    private Consumer<CharacterAttribute> attributeSelectionAction = ignored -> { };
    private final JFrame frame;

    public SwingHomeView() {
        frame = new JFrame("Star Wars Characters");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchField.addActionListener(event -> searchAction.accept(searchField.getText()));
        searchButton.addActionListener(event -> searchAction.accept(searchField.getText()));
        frame.add(searchPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(cardsPanel), BorderLayout.CENTER);
        frame.add(attributeInformationPanel, BorderLayout.SOUTH);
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
        characters.forEach(character -> cardsPanel.add(createCard(character)));
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(StarWarsCharacter character) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEtchedBorder());
        JButton toggle = new JButton(character.name());
        JPanel attributesPanel = new JPanel(new GridLayout(0, 1));
        character.attributes().forEach((name, value) -> {
            if (value.startsWith("http://") || value.startsWith("https://")) {
                attributesPanel.add(createLinkCard(new CharacterAttribute(name, value)));
            } else {
                attributesPanel.add(new JLabel(name + ": " + value));
            }
        });
        attributesPanel.setVisible(false);
        toggle.addActionListener(event -> {
            attributesPanel.setVisible(!attributesPanel.isVisible());
            card.revalidate();
            card.repaint();
        });
        card.add(toggle, BorderLayout.NORTH);
        card.add(attributesPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLinkCard(CharacterAttribute attribute) {
        JPanel linkCard = new JPanel(new BorderLayout());
        linkCard.setBorder(BorderFactory.createTitledBorder(attribute.name()));
        JButton linkButton = new JButton(attribute.link());
        linkButton.addActionListener(event -> attributeSelectionAction.accept(attribute));
        linkCard.add(linkButton, BorderLayout.CENTER);
        return linkCard;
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
    public void displayAttributeInformation(String attributeName, String information) {
        attributeInformationPanel.removeAll();
        attributeInformationPanel.setBorder(BorderFactory.createTitledBorder(attributeName));
        attributeInformationPanel.add(new JScrollPane(new JTextArea(information)), BorderLayout.CENTER);
        attributeInformationPanel.revalidate();
        attributeInformationPanel.repaint();
    }
}
