package ec.edu.monster.vista.componentes;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Colores, medidas y fuentes: los mismos tokens que estilos.css del proyecto web. */
public final class Tema {

    public static final Color VERDE = new Color(0x607456);
    public static final Color CREMA = new Color(0xEEE0CC);
    public static final Color TERRACOTA = new Color(0xBA6A4C);
    public static final Color VINO = new Color(0x7B2525);
    public static final Color VERDE_OSCURO = new Color(0x4B5C43);
    public static final Color VERDE_PROFUNDO = new Color(0x3A4833);
    public static final Color CREMA_CLARO = new Color(0xF8F1E6);
    public static final Color CREMA_OSCURO = new Color(0xD9C7AB);
    public static final Color CREMA_PAPEL = new Color(0xFFFBF3);
    public static final Color TERRACOTA_OSCURO = new Color(0x9A5238);
    public static final Color TERRACOTA_PROFUNDO = new Color(0x743D29);
    public static final Color VINO_PROFUNDO = new Color(0x5A1A1A);

    public static final Color TEXTO = new Color(0x2E1512);
    public static final Color TEXTO_SEC = new Color(0x6B4A3F);
    public static final Color SOBRE_ACCION = Color.WHITE;
    public static final Color CAMPO_BORDE = new Color(0x8C7B66);
    public static final Color CAMPO_PLACEHOLDER = new Color(0x75655A);
    public static final Color ERROR = VINO;
    public static final Color EXITO = VERDE_OSCURO;
    public static final Color INFO = TERRACOTA_OSCURO;
    public static final Color NEGRO = new Color(0x141414);
    public static final Color BORDE_PIE = new Color(0x2A2A2A);

    public static final int RADIO = 8;
    public static final int RADIO_CAPA = 12;
    public static final int RADIO_GRANDE = 16;
    public static final int ALTO_CONTROL = 44;
    public static final float OPACIDAD_IMAGEN = .22f;

    private static final String FAMILIA = "Segoe UI";
    private static final Locale LOCAL = Locale.forLanguageTag("es-EC");

    private Tema() {
    }

    public static Font fuente(int tamano) {
        return new Font(FAMILIA, Font.PLAIN, tamano);
    }

    public static Font negrita(int tamano) {
        return new Font(FAMILIA, Font.BOLD, tamano);
    }

    public static String numero(long valor) {
        return NumberFormat.getIntegerInstance(LOCAL).format(valor);
    }

    public static Graphics2D suavizado(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** Configura FlatLaf; se llama una sola vez, antes de crear ventanas. */
    public static void instalar() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new FontUIResource(fuente(16)));
        UIManager.put("Component.arc", RADIO);
        UIManager.put("Button.arc", RADIO);
        UIManager.put("TextComponent.arc", RADIO);
        UIManager.put("Component.focusColor", TERRACOTA_OSCURO);
        UIManager.put("Component.focusedBorderColor", TERRACOTA_OSCURO);
        UIManager.put("Component.borderColor", CAMPO_BORDE);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Panel.background", CREMA);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("TextField.background", CREMA_PAPEL);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.placeholderForeground", CAMPO_PLACEHOLDER);
        UIManager.put("ComboBox.background", CREMA_PAPEL);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.buttonStyle", "none");
        UIManager.put("ComboBox.buttonBackground", CREMA_PAPEL);
        UIManager.put("ComboBox.buttonArrowColor", VINO);
        UIManager.put("ComboBox.selectionBackground", CREMA);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("OptionPane.background", CREMA_CLARO);
        UIManager.put("ScrollBar.thumb", CREMA_OSCURO);
        UIManager.put("ScrollBar.track", CREMA_CLARO);
        UIManager.put("Button.default.background", VERDE);
        UIManager.put("Button.default.foreground", SOBRE_ACCION);
    }
}
