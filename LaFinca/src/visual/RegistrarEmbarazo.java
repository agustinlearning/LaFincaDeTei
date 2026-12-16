package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import logica.Embarazo;
import logica.GestionFinca;
import logica.Vaca;

public class RegistrarEmbarazo extends JDialog {

    private static final long serialVersionUID = 1L;
    private final JPanel contentPanel = new JPanel();
    private JComboBox<ItemVaca> cbxVacas;
    private DatePicker dpFechaEmbarazo;

    private static class ItemVaca {
        final Vaca vaca;
        ItemVaca(Vaca vaca) {
            this.vaca = vaca;
        }
        @Override
        public String toString() {
            return vaca.getNombre() + " (" + vaca.getId() + ")";
        }
    }

    public RegistrarEmbarazo() {
        setTitle("Registrar Nuevo Embarazo");
        setBounds(100, 100, 420, 220);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(null);

        JLabel lblVaca = new JLabel("Seleccionar Vaca:");
        lblVaca.setBounds(25, 30, 130, 20);
        contentPanel.add(lblVaca);

        cbxVacas = new JComboBox<ItemVaca>();
        cbxVacas.setBounds(160, 30, 210, 24);
        cargarVacasDisponibles();
        contentPanel.add(cbxVacas);

        JLabel lblFecha = new JLabel("Fecha de Monta:");
        lblFecha.setBounds(25, 75, 130, 20);
        contentPanel.add(lblFecha);

        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaEmbarazo = new DatePicker(dateSettings);
        dpFechaEmbarazo.setDateToToday();
        dpFechaEmbarazo.setBounds(160, 75, 210, 26);
        contentPanel.add(dpFechaEmbarazo);

        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton okButton = new JButton("Guardar");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ItemVaca item = (ItemVaca) cbxVacas.getSelectedItem();
                if (item == null) {
                    JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Debe seleccionar una vaca. Si no hay, todas están preñadas.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                LocalDate fechaEmbarazo = dpFechaEmbarazo.getDate();
                if (fechaEmbarazo == null) {
                    JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Debe seleccionar una fecha de monta válida.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (fechaEmbarazo.isAfter(LocalDate.now())) {
                    JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "La fecha de monta no puede ser futura.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (GestionFinca.getInstancia().registrarEmbarazo(item.vaca, fechaEmbarazo)) {
                    JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Embarazo registrado exitosamente", "Información", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Error al guardar el embarazo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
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
                cbxVacas.addItem(new ItemVaca(vaca));
            }
        }
    }
}