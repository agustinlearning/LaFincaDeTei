package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import logica.Bovino;
import logica.GestionFinca;
import logica.GestorBaseDatos;
import logica.Medicamento;

public class VerMedicamentosBovino extends JDialog {

    private static final long serialVersionUID = 1L;
    private Bovino bovinoSeleccionado;
    private DefaultListModel<String> modeloLista;
    private JComboBox<Medicamento> cbxCatalogo;

    public VerMedicamentosBovino(Bovino bovino) {
        this.bovinoSeleccionado = bovino;
        setTitle("Historial Médico: " + bovino.getNombre() + " (" + bovino.getId() + ")");
        setMinimumSize(new Dimension(460, 360));
        setSize(500, 390);
        setResizable(true);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(0, 10));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 14));
        contentPanel.setBorder(new EmptyBorder(14, 18, 8, 18));
        getContentPane().add(contentPanel, BorderLayout.CENTER);

        // --- PANEL DE LISTADO (HISTORIAL) ---
        JPanel panelHistorial = new JPanel(new BorderLayout(0, 6));
        panelHistorial.setBorder(BorderFactory.createTitledBorder("Medicamentos Administrados"));

        modeloLista = new DefaultListModel<>();
        JList<String> listMedicamentos = new JList<>(modeloLista);
        listMedicamentos.setFixedCellHeight(26);
        panelHistorial.add(new JScrollPane(listMedicamentos), BorderLayout.CENTER);
        contentPanel.add(panelHistorial, BorderLayout.CENTER);

        cargarHistorialAnimal();

        // --- PANEL PARA ASIGNAR NUEVO MEDICAMENTO ---
        JPanel panelAplicar = new JPanel(new BorderLayout(8, 6));
        panelAplicar.add(new JLabel("Aplicar nuevo medicamento:"), BorderLayout.NORTH);

        cbxCatalogo = new JComboBox<>();
        cargarCatalogo();
        panelAplicar.add(cbxCatalogo, BorderLayout.CENTER);

        JButton btnAplicar = EstilosUI.crearBotonPrimario("Aplicar");
        btnAplicar.addActionListener(e -> {
            Medicamento med = (Medicamento) cbxCatalogo.getSelectedItem();
            if (med == null) {
                JOptionPane.showMessageDialog(VerMedicamentosBovino.this, "No hay medicamentos en el catálogo.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!GestorBaseDatos.asignarMedicamentoBovino(bovinoSeleccionado.getId(), med.getId())) {
                JOptionPane.showMessageDialog(VerMedicamentosBovino.this, "Error al guardar el medicamento en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            bovinoSeleccionado.getMisMedicamentos().add(med);
            modeloLista.addElement(med.toString());
            JOptionPane.showMessageDialog(VerMedicamentosBovino.this, "Medicamento aplicado correctamente.");
        });
        panelAplicar.add(btnAplicar, BorderLayout.EAST);

        contentPanel.add(panelAplicar, BorderLayout.SOUTH);

        // --- BOTÓN DE CERRAR ---
        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton closeButton = EstilosUI.crearBotonSecundario("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPane.add(closeButton);
    }

    private void cargarHistorialAnimal() {
        modeloLista.clear();
        for (Medicamento m : bovinoSeleccionado.getMisMedicamentos()) {
            modeloLista.addElement(m.toString());
        }
    }

    private void cargarCatalogo() {
        cbxCatalogo.removeAllItems();
        for (Medicamento m : GestionFinca.getInstancia().getCatalogoMedicamentos()) {
            cbxCatalogo.addItem(m);
        }
    }
}