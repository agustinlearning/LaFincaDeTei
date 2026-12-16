package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import logica.GestionFinca;
import logica.Medicamento;

public class AgregarMedicamento extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtNombre;
    private JTextField txtDosis;

    public AgregarMedicamento() {
        setTitle("Registrar Nuevo Medicamento");
        setMinimumSize(new Dimension(400, 210));
        setSize(420, 220);
        setResizable(true);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(0, 10));

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(new EmptyBorder(18, 22, 10, 22));
        getContentPane().add(contentPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        contentPanel.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField(18);
        txtNombre.putClientProperty("JTextField.placeholderText", "Ej. Ivermectina");
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        contentPanel.add(new JLabel("Dosis:"), gbc);
        txtDosis = new JTextField(18);
        txtDosis.putClientProperty("JTextField.placeholderText", "Ej. 5 ml por cada 100 kg");
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(txtDosis, gbc);

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton okButton = EstilosUI.crearBotonPrimario("Guardar");
        okButton.addActionListener(e -> {
            if (txtNombre.getText().trim().isEmpty() || txtDosis.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(AgregarMedicamento.this, "Debe llenar todos los campos.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Medicamento nuevoMed = new Medicamento(null, txtNombre.getText().trim(), txtDosis.getText().trim());

            if (GestionFinca.getInstancia().agregarMedicamentoCatalogo(nuevoMed)) {
                JOptionPane.showMessageDialog(AgregarMedicamento.this, "Medicamento registrado en el catálogo.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                txtNombre.setText("");
                txtDosis.setText("");
            } else {
                JOptionPane.showMessageDialog(AgregarMedicamento.this, "Error al guardar el medicamento en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPane.add(okButton);
        getRootPane().setDefaultButton(okButton);

        JButton cancelButton = EstilosUI.crearBotonSecundario("Cerrar");
        cancelButton.addActionListener(e -> dispose());
        buttonPane.add(cancelButton);
    }
}