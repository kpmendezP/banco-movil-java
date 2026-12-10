import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BancoMovil extends JPanel {
    long saldo = 2_500_000, monto;
    final CardLayout paso = new CardLayout();
    final JPanel raiz = new JPanel(paso);
    final JComboBox<String> cmbDestino = new JComboBox<>(new String[]{"Ana Gómez", "Carlos Ruiz", "Sofía Pérez"});
    final JTextField txtMonto = new JTextField();
    final JLabel lblSaldo = new JLabel(), lblError = new JLabel(" "), lblResumen = new JLabel(), lblExito = new JLabel();

    BancoMovil() {
        super(new BorderLayout());
        raiz.add(pantallaUno(), "1"); raiz.add(pantallaDos(), "2"); raiz.add(pantallaTres(), "3");
        add(raiz); setPreferredSize(new Dimension(360, 520)); reiniciar();
    }
    static String pesos(long v) { return String.format("$%,d", v).replace(',', '.'); }

    JButton boton(String texto, Color fondo, ActionListener accion) {
        JButton b = new JButton(texto);
        b.setBackground(fondo); b.setForeground(Color.WHITE); b.setOpaque(true); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(280, 44)); // área táctil mínima de 44 px
        b.addActionListener(accion);
        return b;
    }
    JPanel panel() {
        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        return p;
    }
    JPanel pantallaUno() {
        JPanel p = panel();
        txtMonto.getAccessibleContext().setAccessibleName("Monto a transferir");
        txtMonto.addKeyListener(new KeyAdapter() {      // evento: solo se aceptan dígitos
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && !Character.isISOControl(e.getKeyChar())) e.consume();
            }
        });
        lblError.setForeground(new Color(180, 30, 30));
        p.add(new JLabel("Paso 1 de 3")); p.add(lblSaldo);
        p.add(new JLabel("Destinatario")); p.add(cmbDestino);
        p.add(new JLabel("Monto a transferir")); p.add(txtMonto); p.add(lblError);
        p.add(boton("Continuar", new Color(20, 90, 170), e -> continuar()));
        p.add(boton("Cancelar", new Color(190, 60, 60), e -> reiniciar()));
        return p;
    }
    JPanel conBotones(String titulo, JLabel contenido, JButton principal, JButton secundario) {
        JPanel p = new JPanel(new BorderLayout(0, 20)), abajo = new JPanel(new GridLayout(2, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        contenido.setFont(contenido.getFont().deriveFont(15f));
        abajo.add(principal); abajo.add(secundario);
        p.add(new JLabel(titulo), BorderLayout.NORTH); p.add(contenido); p.add(abajo, BorderLayout.SOUTH);
        return p;
    }
    JPanel pantallaDos() {
        return conBotones("Paso 2 de 3 - Revisa y confirma", lblResumen,
                boton("Confirmar", new Color(20, 90, 170), e -> confirmar()),
                boton("Cancelar", new Color(190, 60, 60), e -> reiniciar()));
    }
    JPanel pantallaTres() {
        return conBotones("Paso 3 de 3", lblExito,
                boton("Nueva transferencia", new Color(20, 90, 170), e -> reiniciar()),
                boton("Salir", new Color(110, 110, 110), e -> System.exit(0)));
    }
    void mostrarError(String m) { lblError.setText("<html>" + m + "</html>"); }

    void continuar() {                                   // evento: clic en "Continuar"
        try { monto = Long.parseLong(txtMonto.getText().trim()); }
        catch (NumberFormatException ex) { mostrarError("Ingresa un monto válido."); return; }
        if (monto <= 0) { mostrarError("El monto debe ser mayor que cero."); return; }
        if (monto > saldo) { mostrarError("El monto supera tu saldo disponible; ingresa un valor menor."); return; }
        lblResumen.setText("<html>Destinatario: <b>" + cmbDestino.getSelectedItem() + "</b><br>Monto: <b>"
                + pesos(monto) + "</b><br>Costo: $0 (gratis)<br>Total: <b>" + pesos(monto) + "</b></html>");
        paso.show(raiz, "2");
    }
    void confirmar() {                                   // evento: clic en "Confirmar"
        saldo -= monto;
        lblExito.setText("<html><b>¡Transferencia exitosa!</b><br>" + pesos(monto) + " enviados a "
                + cmbDestino.getSelectedItem() + "</html>");
        paso.show(raiz, "3");
    }
    void reiniciar() {                                   // evento: clic en "Cancelar" o "Nueva transferencia"
        txtMonto.setText(""); cmbDestino.setSelectedIndex(0); lblError.setText(" ");
        lblSaldo.setText("Saldo disponible: " + pesos(saldo));
        paso.show(raiz, "1");
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("BancoMóvil - Transferir dinero");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.add(new BancoMovil()); ventana.pack();
            ventana.setLocationRelativeTo(null); ventana.setVisible(true);
        });
    }
}
