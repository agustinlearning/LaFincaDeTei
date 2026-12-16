package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.DefaultListModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.JOptionPane;

import logica.Bovino;
import logica.GestionFinca;
import logica.GestorBaseDatos;
import logica.Medicamento;

public class VerMedicamentosBovino extends JDialog {

    private final JPanel contentPanel = new JPanel();
    private Bovino bovinoSeleccionado;
    private DefaultListModel<String> modeloLista;
    private JComboBox<Medicamento> cbxCatalogo;

    public VerMedicamentosBovino(Bovino bovino) {
        this.bovinoSeleccionado = bovino;
        setTitle("Historial Médico de: " + bovino.getNombre() + " (" + bovino.getId() + ")");
        setBounds(100, 100, 450, 350);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(null);
        
        // --- PANEL DE LISTADO (HISTORIAL) ---
        JPanel panelHistorial = new JPanel();
        panelHistorial.setBorder(new TitledBorder(null, "Medicamentos Administrados", TitledBorder.LEADING, TitledBorder.TOP, null, null));
        panelHistorial.setBounds(10, 11, 414, 180);
        contentPanel.add(panelHistorial);
        panelHistorial.setLayout(new BorderLayout(0, 0));
        
        modeloLista = new DefaultListModel<>();
        JList<String> listMedicamentos = new JList<>(modeloLista);
        JScrollPane scrollPane = new JScrollPane(listMedicamentos);
        panelHistorial.add(scrollPane, BorderLayout.CENTER);
        
        cargarHistorialAnimal();
        
        // --- PANEL PARA ASIGNAR NUEVO MEDICAMENTO ---
        JLabel lblAsignar = new JLabel("Aplicar nuevo medicamento:");
        lblAsignar.setBounds(20, 210, 200, 20);
        contentPanel.add(lblAsignar);
        
        cbxCatalogo = new JComboBox<>();
        cbxCatalogo.setBounds(20, 240, 250, 26);
        cargarCatalogo();
        contentPanel.add(cbxCatalogo);
        
        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.setBounds(280, 240, 100, 26);
        btnAplicar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Medicamento med = (Medicamento) cbxCatalogo.getSelectedItem();
                if (med == null) {
                    JOptionPane.showMessageDialog(null, "No hay medicamentos en el catálogo.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // 1. Guardar en Base de Datos
                if (!GestorBaseDatos.asignarMedicamentoBovino(bovinoSeleccionado.getId(), med.getId())) {
                    JOptionPane.showMessageDialog(VerMedicamentosBovino.this, "Error al guardar el medicamento en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // 2. Guardar en memoria RAM del animal
                bovinoSeleccionado.getMisMedicamentos().add(med);
                
                // 3. Actualizar la lista visual
                modeloLista.addElement(med.toString());
                JOptionPane.showMessageDialog(VerMedicamentosBovino.this, "Medicamento aplicado correctamente.");
            }
        });
        contentPanel.add(btnAplicar);
        
        // --- BOTÓN DE CERRAR ---
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);
        
        JButton closeButton = new JButton("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPane.add(closeButton);
    }
    
    private void cargarHistorialAnimal() {
        modeloLista.clear();
        for (Medicamento m : bovinoSeleccionado.getMisMedicamentos()) {
            modeloLista.addElement(m.toString()); // Utiliza el toString() que creamos antes
        }
    }
    
    private void cargarCatalogo() {
        cbxCatalogo.removeAllItems();
        for (Medicamento m : GestionFinca.getInstancia().getCatalogoMedicamentos()) {
            cbxCatalogo.addItem(m); // Al pasar el objeto entero, Java usa toString() para mostrarlo
        }
    }
}