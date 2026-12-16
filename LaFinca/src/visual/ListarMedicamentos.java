package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logica.GestionFinca;
import logica.Medicamento;

public class ListarMedicamentos extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTable table;
    private DefaultTableModel model;
    private JButton btnEliminar;
    private Medicamento selected = null;

    public ListarMedicamentos() {
        setTitle("Catálogo Global de Medicamentos");
        setMinimumSize(new Dimension(520, 360));
        setSize(580, 400);
        setResizable(true);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(0, 10));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBorder(new EmptyBorder(14, 16, 6, 16));
        getContentPane().add(contentPanel, BorderLayout.CENTER);

        String[] headers = {"ID", "Nombre", "Dosis"};
        model = new DefaultTableModel(headers, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int index = table.getSelectedRow();
            selected = null;
            if (index >= 0) {
                Object valorCelda = table.getValueAt(index, 0);
                if (valorCelda != null) {
                    String idSeleccionado = valorCelda.toString();
                    for (Medicamento m : GestionFinca.getInstancia().getCatalogoMedicamentos()) {
                        if (idSeleccionado.equals(m.getId())) {
                            selected = m;
                            break;
                        }
                    }
                }
            }
            if (btnEliminar != null) {
                btnEliminar.setEnabled(selected != null);
            }
        });
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        loadMedicamentos();

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton btnNuevo = EstilosUI.crearBotonPrimario("+ Agregar");
        btnNuevo.addActionListener(e -> {
            AgregarMedicamento ventana = new AgregarMedicamento();
            ventana.setModal(true);
            ventana.setVisible(true);
            loadMedicamentos();
        });
        buttonPane.add(btnNuevo);

        btnEliminar = EstilosUI.crearBotonPeligro("Eliminar Seleccionado");
        btnEliminar.setEnabled(false);
        btnEliminar.addActionListener(e -> {
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(ListarMedicamentos.this,
                        "¿Seguro que deseas eliminar '" + selected.getNombre() + "' del catálogo global?\nTambién se quitará del historial de los animales que lo tengan asignado.",
                        "Confirmar Eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    if (!GestionFinca.getInstancia().eliminarMedicamentoCatalogo(selected)) {
                        JOptionPane.showMessageDialog(ListarMedicamentos.this, "Error al eliminar el medicamento de la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    btnEliminar.setEnabled(false);
                    selected = null;
                    loadMedicamentos();
                }
            }
        });
        buttonPane.add(btnEliminar);

        JButton closeButton = EstilosUI.crearBotonSecundario("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPane.add(closeButton);
    }

    private void loadMedicamentos() {
        model.setRowCount(0);
        for (Medicamento med : GestionFinca.getInstancia().getCatalogoMedicamentos()) {
            model.addRow(new Object[] { med.getId(), med.getNombre(), med.getDosis() });
        }
    }
}