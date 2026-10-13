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
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import logica.GestionFinca;
import logica.Vaca;
import logica.Embarazo;

public class RegistrarEmbarazo extends JDialog {

    private final JPanel contentPanel = new JPanel();
    private JComboBox<String> cbxVacas;
    private DatePicker dpFechaEmbarazo;

    /**
     * Create the dialog.
     */
    public RegistrarEmbarazo() {
        setTitle("Registrar Nuevo Embarazo");
        setBounds(100, 100, 420, 220);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(null);
        
        JLabel lblVaca = new JLabel("Seleccionar Vaca:");
        lblVaca.setBounds(30, 30, 120, 20);
        contentPanel.add(lblVaca);
        
        cbxVacas = new JComboBox<String>();
        cbxVacas.setBounds(160, 30, 200, 22);
        cargarVacasDisponibles(); 
        contentPanel.add(cbxVacas);
        
        JLabel lblFecha = new JLabel("Fecha de Monta:");
        lblFecha.setBounds(30, 75, 120, 20);
        contentPanel.add(lblFecha);
        
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaEmbarazo = new DatePicker(dateSettings);
        dpFechaEmbarazo.setDateToToday();
        dpFechaEmbarazo.setBounds(160, 75, 200, 26);
        contentPanel.add(dpFechaEmbarazo);
        
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);
        
        JButton okButton = new JButton("Guardar");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (cbxVacas.getSelectedIndex() == -1) {
                    JOptionPane.showMessageDialog(null, "Debe seleccionar una vaca. Si no hay, todas están preñadas.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                String nombreVaca = (String) cbxVacas.getSelectedItem();
                Vaca vacaSeleccionada = null;
                
                for (Vaca v : GestionFinca.getInstancia().getLasVacas()) {
                    if (v.getNombre().equals(nombreVaca)) {
                        vacaSeleccionada = v;
                        break;
                    }
                }
                
                if (vacaSeleccionada != null) {
                    Embarazo nuevoEmbarazo = new Embarazo(dpFechaEmbarazo.getDate());
                    
                    vacaSeleccionada.getMisEmbarazos().add(nuevoEmbarazo);
                    logica.GestorBaseDatos.insertarEmbarazo(nuevoEmbarazo, vacaSeleccionada.getId());
                    
                    JOptionPane.showMessageDialog(null, "Embarazo registrado exitosamente", "Información", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                }
            }
        });
        okButton.setActionCommand("OK");
        buttonPane.add(okButton);
        getRootPane().setDefaultButton(okButton);
        
        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        cancelButton.setActionCommand("Cancel");
        buttonPane.add(cancelButton);
    }
    private void cargarVacasDisponibles() {
        cbxVacas.removeAllItems();
        for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
            Embarazo ultimo = vaca.getUltimoEmbarazo();
            if (ultimo == null || Boolean.TRUE.equals(ultimo.getFinalizado())) {
                cbxVacas.addItem(vaca.getNombre());
            }
        }
    }
}