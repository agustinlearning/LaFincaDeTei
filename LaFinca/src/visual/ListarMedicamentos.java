package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logica.GestionFinca;
import logica.Medicamento;

public class ListarMedicamentos extends JDialog {

    private final JPanel contentPanel = new JPanel();
    private JTable table;
    private DefaultTableModel model;
    private JButton btnEliminar;
    private Medicamento selected = null;

    public ListarMedicamentos() {
        setTitle("Catálogo Global de Medicamentos");
        setBounds(100, 100, 500, 350);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(new BorderLayout(0, 0));
        
        JScrollPane scrollPane = new JScrollPane();
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        String[] headers = {"ID", "Nombre", "Dosis"};
        model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        
        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        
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
        scrollPane.setViewportView(table);
        
        loadMedicamentos(); // Carga la tabla al abrir la ventana
        
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);
        
        btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setEnabled(false);
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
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
                        loadMedicamentos(); // Recarga la tabla para que desaparezca
                    }
                }
            }
        });
        buttonPane.add(btnEliminar);
        
        JButton closeButton = new JButton("Cerrar");
        closeButton.addActionListener(e -> dispose());
        buttonPane.add(closeButton);
    }

    private void loadMedicamentos() {
        model.setRowCount(0); // Limpia la tabla
        for (Medicamento med : GestionFinca.getInstancia().getCatalogoMedicamentos()) {
            Object[] row = new Object[3];
            row[0] = med.getId();
            row[1] = med.getNombre();
            row[2] = med.getDosis();
            model.addRow(row);
        }
    }
}