package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.prefs.Preferences;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * Centraliza la configuración de FlatLaf, paleta de colores, modo claro/oscuro
 * y componentes reutilizables para toda la aplicación.
 */
public class EstilosUI {

    public static final Color VERDE_PRIMARIO = new Color(46, 125, 50);
    public static final Color VERDE_ACENTO = new Color(76, 175, 80);
    public static final Color AZUL_ACENTO = new Color(66, 165, 245);
    public static final Color NARANJA_ACENTO = new Color(255, 152, 0);
    public static final Color MORADO_ACENTO = new Color(171, 71, 188);
    public static final Color ROJO_PELIGRO = new Color(198, 40, 40);

    private static final String PREF_MODO_OSCURO = "modoOscuro";
    private static boolean modoOscuro = false;

    public static void aplicarTemaInicial() {
        String propTema = System.getProperty("lafinca.theme");
        if ("dark".equalsIgnoreCase(propTema)) {
            modoOscuro = true;
        } else if ("light".equalsIgnoreCase(propTema)) {
            modoOscuro = false;
        } else {
            Preferences prefs = Preferences.userNodeForPackage(EstilosUI.class);
            modoOscuro = prefs.getBoolean(PREF_MODO_OSCURO, false);
        }
        configurarPropiedadesGlobales();
        aplicarLaf(modoOscuro);
    }

    public static boolean isModoOscuro() {
        return modoOscuro;
    }

    public static void alternarTema() {
        modoOscuro = !modoOscuro;
        try {
            Preferences prefs = Preferences.userNodeForPackage(EstilosUI.class);
            prefs.putBoolean(PREF_MODO_OSCURO, modoOscuro);
        } catch (Exception ignored) {
        }
        aplicarLaf(modoOscuro);
        FlatLaf.updateUI();
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
            w.repaint();
        }
    }

    private static void configurarPropiedadesGlobales() {
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TitlePane.unifiedBackground", true);
    }

    private static void aplicarLaf(boolean oscuro) {
        try {
            if (oscuro) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            configurarPropiedadesGlobales();
        } catch (Exception e) {
            System.err.println("No se pudo aplicar FlatLaf: " + e.getMessage());
        }
    }

    public static Font fuenteTitulo() {
        return new Font("SansSerif", Font.BOLD, 20);
    }

    public static Font fuenteSubtitulo() {
        return new Font("SansSerif", Font.PLAIN, 13);
    }

    public static Font fuenteSeccion() {
        return new Font("SansSerif", Font.BOLD, 14);
    }

    public static Font fuenteKPI() {
        return new Font("SansSerif", Font.BOLD, 28);
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(VERDE_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    public static JButton crearBotonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(ROJO_PELIGRO);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    public static JPanel crearTarjetaKPI(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, colorAcento),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.putClientProperty("FlatLaf.style", "arc: 12");

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitulo.setForeground(colorAcento);

        lblValor.setFont(fuenteKPI());

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public static void aplicarRenderizadorEstadoEmbarazo(JTable tabla, int columnaEstado) {
        tabla.getColumnModel().getColumn(columnaEstado).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String texto = (value != null) ? value.toString() : "";

                if (!isSelected) {
                    if (texto.contains("PELIGRO")) {
                        c.setBackground(modoOscuro ? new Color(92, 30, 36) : new Color(255, 235, 238));
                        c.setForeground(modoOscuro ? new Color(255, 205, 210) : new Color(183, 28, 28));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (texto.contains("Pre-Parto")) {
                        c.setBackground(modoOscuro ? new Color(90, 56, 24) : new Color(255, 243, 224));
                        c.setForeground(modoOscuro ? new Color(255, 224, 178) : new Color(230, 81, 0));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (texto.contains("Secado")) {
                        c.setBackground(modoOscuro ? new Color(78, 71, 28) : new Color(255, 253, 231));
                        c.setForeground(modoOscuro ? new Color(255, 245, 157) : new Color(141, 110, 0));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (texto.contains("En curso")) {
                        c.setBackground(modoOscuro ? new Color(27, 67, 36) : new Color(232, 245, 233));
                        c.setForeground(modoOscuro ? new Color(200, 230, 201) : new Color(46, 125, 50));
                    } else {
                        c.setBackground(table.getBackground());
                        c.setForeground(table.getForeground());
                    }
                }
                return c;
            }
        });
    }

    /**
     * Escala una imagen manteniendo su proporción original para evitar distorsiones.
     */
    public static ImageIcon escalarImagenProporcional(Path ruta, int maxAncho, int maxAlto) {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            return null;
        }
        try {
            BufferedImage original = ImageIO.read(ruta.toFile());
            if (original == null) {
                return null;
            }
            int w = original.getWidth();
            int h = original.getHeight();
            if (w <= 0 || h <= 0) {
                return null;
            }
            double ratio = Math.min((double) maxAncho / w, (double) maxAlto / h);
            int nuevoW = Math.max(1, (int) Math.round(w * ratio));
            int nuevoH = Math.max(1, (int) Math.round(h * ratio));

            BufferedImage escalada = new BufferedImage(nuevoW, nuevoH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = escalada.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(original, 0, 0, nuevoW, nuevoH, null);
            g2.dispose();
            return new ImageIcon(escalada);
        } catch (IOException e) {
            ImageIcon fallback = new ImageIcon(ruta.toAbsolutePath().toString());
            Image img = fallback.getImage().getScaledInstance(maxAncho, maxAlto, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
    }
}
