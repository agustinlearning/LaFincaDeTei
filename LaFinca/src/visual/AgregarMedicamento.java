package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

import logica.GestionFinca;
import logica.Medicamento;
import logica.GestorBaseDatos;

public class AgregarMedicamento extends JDialog {

    private final JPanel contentPanel = new JPanel();
    private JTextField txtNombre;
    private JTextField txtDosis;

    public AgregarMedicamento() {
        setTitle("Registrar Nuevo Medicamento");
        setBounds(100, 100, 350, 200);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(null);
        
        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(30, 30, 80, 20);
        contentPanel.add(lblNombre);
        
        txtNombre = new JTextField();
        txtNombre.setBounds(120, 30, 180, 26);
        contentPanel.add(txtNombre);
        
        JLabel lblDosis = new JLabel("Dosis:");
        lblDosis.setBounds(30, 70, 80, 20);
        contentPanel.add(lblDosis);
        
        txtDosis = new JTextField();
        txtDosis.setBounds(120, 70, 180, 26);
        contentPanel.add(txtDosis);
        
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);
        
        JButton okButton = new JButton("Guardar");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(txtNombre.getText().trim().isEmpty() || txtDosis.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Debe llenar todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Medicamento nuevoMed = new Medicamento(null, txtNombre.getText().trim(), txtDosis.getText().trim());
                
                if (GestionFinca.getInstancia().agregarMedicamentoCatalogo(nuevoMed)) {
                    JOptionPane.showMessageDialog(AgregarMedicamento.this, "Medicamento registrado en el catálogo", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    txtNombre.setText("");
                    txtDosis.setText("");
                } else {
                    JOptionPane.showMessageDialog(AgregarMedicamento.this, "Error al guardar el medicamento en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        buttonPane.add(okButton);
        getRootPane().setDefaultButton(okButton);
        
        JButton cancelButton = new JButton("Cerrar");
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPane.add(cancelButton);
    }
}