package com.liminalarc.starwars;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingAttributeFieldsTest {
    @Test
    void replacesLinkedFieldsWithNestedCardsAndOmitsUrlFields() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<String> requestedFields = new ArrayList<>();
            JPanel details = SwingHomeView.createAttributeFields(List.of(
                    new AttributeField("url", "https://example.test/person"),
                    new AttributeField("Homeworld", "https://example.test/planet")), (attribute, showFields) -> {
                requestedFields.add(attribute.name());
                if (attribute.link().endsWith("/planet")) {
                    showFields.accept(List.of(new AttributeField("Film", "https://example.test/film")));
                } else {
                    assertEquals("https://example.test/film", attribute.link());
                    showFields.accept(List.of(new AttributeField("Title", "A New Hope")));
                }
            });

            assertEquals(1, details.getComponentCount());
            JPanel homeworld = (JPanel) details.getComponent(0);
            JButton homeworldHeader = (JButton) homeworld.getComponent(0);
            assertEquals("Homeworld", homeworldHeader.getText());
            homeworldHeader.doClick(0);

            JPanel homeworldDetails = (JPanel) componentAt(homeworld, BorderLayout.CENTER);
            JPanel homeworldFields = (JPanel) componentAt(homeworldDetails, BorderLayout.CENTER);
            JPanel film = (JPanel) homeworldFields.getComponent(0);
            JButton filmHeader = (JButton) film.getComponent(0);
            assertEquals("Film", filmHeader.getText());
            filmHeader.doClick(0);

            JPanel filmDetails = (JPanel) componentAt(film, BorderLayout.CENTER);
            JPanel filmFields = (JPanel) componentAt(filmDetails, BorderLayout.CENTER);
            JPanel title = (JPanel) filmFields.getComponent(0);
            JLabel titleLabel = (JLabel) title.getComponent(0);
            assertEquals("Title", titleLabel.getText());
            assertEquals("A New Hope", ((JTextArea) titleLabel.getLabelFor()).getText());

            int expandedFilmHeight = film.getPreferredSize().height;
            ((JButton) componentAt(filmDetails, BorderLayout.NORTH)).doClick(0);
            assertFalse(filmDetails.isVisible());
            assertTrue(filmHeader.isVisible());
            assertTrue(film.getPreferredSize().height < expandedFilmHeight);
            filmHeader.doClick(0);
            assertTrue(filmDetails.isVisible());

            ((JButton) componentAt(homeworldDetails, BorderLayout.NORTH)).doClick(0);
            assertFalse(homeworldDetails.isVisible());
            assertTrue(homeworldHeader.isVisible());
            homeworldHeader.doClick(0);
            assertTrue(homeworldDetails.isVisible());
            assertTrue(filmDetails.isVisible());
            assertEquals(List.of("Homeworld", "Film"), requestedFields);
        });
    }

    private static Component componentAt(JPanel panel, String region) {
        return ((BorderLayout) panel.getLayout()).getLayoutComponent(region);
    }

    @Test
    void presentsEachReturnedFieldWithItsOwnLabelAndReadOnlyValue() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<AttributeField> fields = List.of(
                    new AttributeField("Name", "Tatooine"), new AttributeField("Climate", "Arid"));
            JPanel details = SwingHomeView.createAttributeFields(fields, (attribute, showFields) -> { });

            assertEquals(fields.size(), details.getComponentCount());
            for (int index = 0; index < fields.size(); index++) {
                JPanel row = (JPanel) details.getComponent(index);
                JLabel label = (JLabel) row.getComponent(0);
                JTextArea value = (JTextArea) label.getLabelFor();

                assertEquals(fields.get(index).label(), label.getText());
                assertEquals(fields.get(index).value(), value.getText());
                assertFalse(value.isEditable());
            }
        });
    }
}
