package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private JComboBox<ItemVaca> cbxVacas;
    private DatePicker dpFechaEmbarazo;
    private JLabel lblFechaEstimada;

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
        setMinimumSize(new Dimension(440, 240));
        setSize(460, 250);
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
        contentPanel.add(new JLabel("Seleccionar Vaca:"), gbc);
        cbxVacas = new JComboBox<ItemVaca>();
        cargarVacasDisponibles();
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(cbxVacas, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        contentPanel.add(new JLabel("Fecha de Monta:"), gbc);
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaEmbarazo = new DatePicker(dateSettings);
        dpFechaEmbarazo.setDateToToday();
        dpFechaEmbarazo.addDateChangeListener(e -> actualizarFechaEstimada());
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(dpFechaEmbarazo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        contentPanel.add(new JLabel("Parto Estimado:"), gbc);
        lblFechaEstimada = new JLabel();
        lblFechaEstimada.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblFechaEstimada.setForeground(EstilosUI.VERDE_PRIMARIO);
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(lblFechaEstimada, gbc);

        actualizarFechaEstimada();

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton okButton = EstilosUI.crearBotonPrimario("Guardar");
        okButton.addActionListener(e -> {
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
                JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Embarazo registrado exitosamente.", "Información", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(RegistrarEmbarazo.this, "Error al guardar el embarazo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPane.add(okButton);
        getRootPane().setDefaultButton(okButton);

        JButton cancelButton = EstilosUI.crearBotonSecundario("Cancelar");
        cancelButton.addActionListener(e -> dispose());
        buttonPane.add(cancelButton);
    }

    private void actualizarFechaEstimada() {
        LocalDate fecha = dpFechaEmbarazo.getDate();
        if (fecha != null) {
            LocalDate estimada = fecha.plusDays(283);
            lblFechaEstimada.setText(estimada.format(FMT) + " (283 días)");
        } else {
            lblFechaEstimada.setText("—");
        }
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