package com.liminalarc.starwars;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

public final class SwingHomeView implements HomeView {
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JFrame frame;

    public SwingHomeView() {
        frame = new JFrame("Star Wars Characters");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(new JList<>(listModel)), BorderLayout.CENTER);
        frame.setPreferredSize(new Dimension(360, 240));
        frame.pack();
        frame.setLocationByPlatform(true);
    }

    public void show() {
        frame.setVisible(true);
    }

    @Override
    public void displayCharacterNames(List<String> names) {
        listModel.clear();
        names.forEach(listModel::addElement);
    }

    @Override
    public void displayError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
