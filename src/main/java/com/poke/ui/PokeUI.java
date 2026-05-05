package com.poke.ui;

import com.poke.PokeClient;
import com.poke.modelo.Pokemon;
import java.awt.*;
import java.net.URI;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PokeUI extends JFrame {

    private final PokeClient client = new PokeClient();

    // Componentes
    private JTextField searchField;
    private JButton searchBtn;
    private JLabel spriteLabel;
    private JLabel nameLabel;
    private JLabel idLabel;
    private JLabel heightLabel;
    private JLabel weightLabel;
    private JPanel typesPanel;
    private JLabel statusLabel;

    public PokeUI() {
        setTitle("PokéSearch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        // Panel principal
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(30, 30, 40));
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // ── Barra de búsqueda ──
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(new Color(30, 30, 40));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchField.setBackground(new Color(50, 50, 65));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 130), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.putClientProperty("JTextField.placeholderText", "Ej: pikachu");

        searchBtn = new JButton("Buscar");
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchBtn.setBackground(new Color(255, 203, 5));   // amarillo Pokémon
        searchBtn.setForeground(new Color(30, 30, 40));
        searchBtn.setFocusPainted(false);
        searchBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);

        // ── Tarjeta del Pokémon ──
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(45, 45, 60));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 110), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Sprite
        spriteLabel = new JLabel();
        spriteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        spriteLabel.setPreferredSize(new Dimension(200, 200));
        spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Nombre
        nameLabel = new JLabel("---");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ID
        idLabel = new JLabel("#000");
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        idLabel.setForeground(new Color(180, 180, 200));
        idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tipos
        typesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        typesPanel.setBackground(new Color(45, 45, 60));
        typesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        statsPanel.setBackground(new Color(45, 45, 60));
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.setMaximumSize(new Dimension(300, 60));

        heightLabel = statBox("Altura", "---");
        weightLabel = statBox("Peso", "---");
        statsPanel.add(heightLabel);
        statsPanel.add(weightLabel);

        card.add(spriteLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(idLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(typesPanel);
        card.add(Box.createVerticalStrut(14));
        card.add(statsPanel);

        // ── Status ──
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(new Color(200, 100, 100));

        main.add(searchPanel, BorderLayout.NORTH);
        main.add(card, BorderLayout.CENTER);
        main.add(statusLabel, BorderLayout.SOUTH);

        add(main);

        // ── Acciones ──
        searchBtn.addActionListener(e -> buscar());
        searchField.addActionListener(e -> buscar());
    }

    private JLabel statBox(String title, String value) {
        JLabel lbl = new JLabel(
            "<html><div style='text-align:center'>"
            + "<span style='color:#aaaacc;font-size:10px'>" + title + "</span><br>"
            + "<span style='color:white;font-size:16px;font-weight:bold'>" + value + "</span>"
            + "</div></html>",
            SwingConstants.CENTER
        );
        lbl.setOpaque(true);
        lbl.setBackground(new Color(35, 35, 50));
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 100), 1),
            new EmptyBorder(8, 8, 8, 8)
        ));
        return lbl;
    }

    private void buscar() {
        String nombre = searchField.getText().trim().toLowerCase();
        if (nombre.isEmpty()) return;

        searchBtn.setEnabled(false);
        statusLabel.setForeground(new Color(200, 200, 100));
        statusLabel.setText("Buscando " + nombre + "...");

        // Hilo separado para no bloquear la UI
        new Thread(() -> {
            try {
                Pokemon p = client.fetchPokemon(nombre);
                String spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/" + p.id() + ".png";

                Image img = ImageIO.read(URI.create(spriteUrl).toURL());
                Image scaled = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH);

                SwingUtilities.invokeLater(() -> {
                    // Imagen
                    spriteLabel.setIcon(new ImageIcon(scaled));

                    // Nombre e ID
                    nameLabel.setText(capitalize(p.name()));
                    idLabel.setText("#" + String.format("%03d", p.id()));

                    // Tipos
                    typesPanel.removeAll();
                    for (var slot : p.types()) {
                        String tipo = slot.type().name();
                        JLabel badge = new JLabel(tipo.toUpperCase());
                        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        badge.setForeground(Color.WHITE);
                        badge.setOpaque(true);
                        badge.setBackground(typeColor(tipo));
                        badge.setBorder(new EmptyBorder(4, 12, 4, 12));
                        typesPanel.add(badge);
                    }
                    typesPanel.revalidate();
                    typesPanel.repaint();

                    // Stats
                    double alturaM  = p.height() / 10.0;
                    double pesoKg   = p.weight() / 10.0;

                    heightLabel.setText(
                        "<html><div style='text-align:center'>"
                        + "<span style='color:#aaaacc;font-size:10px'>Altura</span><br>"
                        + "<span style='color:white;font-size:16px;font-weight:bold'>" + alturaM + " m</span>"
                        + "</div></html>"
                    );
                    weightLabel.setText(
                        "<html><div style='text-align:center'>"
                        + "<span style='color:#aaaacc;font-size:10px'>Peso</span><br>"
                        + "<span style='color:white;font-size:16px;font-weight:bold'>" + pesoKg + " kg</span>"
                        + "</div></html>"
                    );

                    statusLabel.setText(" ");
                    searchBtn.setEnabled(true);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setForeground(new Color(220, 80, 80));
                    statusLabel.setText("Pokémon no encontrado: " + nombre);
                    searchBtn.setEnabled(true);
                });
            }
        }).start();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // Colores oficiales por tipo
    private Color typeColor(String type) {
        return switch (type.toLowerCase()) {
            case "fire"     -> new Color(255, 68,  0);
            case "water"    -> new Color(0,  153, 255);
            case "grass"    -> new Color(60, 180,  60);
            case "electric" -> new Color(255, 195,  0);
            case "psychic"  -> new Color(220,  50, 120);
            case "ice"      -> new Color(100, 210, 230);
            case "dragon"   -> new Color(80,   80, 200);
            case "dark"     -> new Color(60,   50,  60);
            case "fairy"    -> new Color(230, 130, 200);
            case "fighting" -> new Color(180,  60,  30);
            case "flying"   -> new Color(130, 160, 220);
            case "poison"   -> new Color(150,  50, 180);
            case "ground"   -> new Color(200, 160,  80);
            case "rock"     -> new Color(160, 140,  80);
            case "bug"      -> new Color(110, 160,  20);
            case "ghost"    -> new Color(90,   80, 150);
            case "steel"    -> new Color(140, 160, 180);
            case "normal"   -> new Color(160, 160, 140);
            default         -> new Color(100, 100, 100);
        };
    }
}