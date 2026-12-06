package com.liminalarc.starwars;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

public final class SwingHomeView implements HomeView {
    private final JPanel cardsPanel = new JPanel(new GridLayout(0, 1, 8, 8));
    private final JFrame frame;

    public SwingHomeView() {
        frame = new JFrame("Star Wars Characters");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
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
        characters.forEach(character -> cardsPanel.add(createCard(character)));
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(StarWarsCharacter character) {
        JPanel card = new JPanel(new GridLayout(0, 1));
        card.setBorder(BorderFactory.createTitledBorder(character.name()));
        CharacterCardContent.textFor(character).stream()
                .skip(1)
                .map(JLabel::new)
                .forEach(card::add);
        return card;
    }

    @Override
    public void displayError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
