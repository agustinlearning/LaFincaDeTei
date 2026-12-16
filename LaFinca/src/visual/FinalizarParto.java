package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import logica.Becerrito;
import logica.Embarazo;
import logica.GestionFinca;
import logica.Toro;
import logica.Vaca;

public class FinalizarParto extends JDialog {

    private static final long serialVersionUID = 1L;
    private JComboBox<ItemVaca> cbxVacasEmbarazadas;
    private JComboBox<ItemToro> cbxToros;
    private DatePicker dpFechaParto;
    private JTextField txtNombreBecerro;
    private JTextField txtRazaBecerro;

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

    private static class ItemToro {
        final Toro toro;
        ItemToro(Toro toro) {
            this.toro = toro;
        }
        @Override
        public String toString() {
            return (toro == null) ? "Sin Toro Registrado" : toro.getNombre() + " (" + toro.getId() + ")";
        }
    }

    public FinalizarParto() {
        setTitle("Registrar Parto y Nuevo Becerro");
        setMinimumSize(new Dimension(460, 320));
        setSize(490, 340);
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

        int fila = 0;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        contentPanel.add(new JLabel("Vaca Madre:"), gbc);
        cbxVacasEmbarazadas = new JComboBox<ItemVaca>();
        cargarVacasEmbarazadas();
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(cbxVacasEmbarazadas, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        contentPanel.add(new JLabel("Toro Padre:"), gbc);
        cbxToros = new JComboBox<ItemToro>();
        cargarToros();
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(cbxToros, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        contentPanel.add(new JLabel("Fecha de Parto:"), gbc);
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaParto = new DatePicker(dateSettings);
        dpFechaParto.setDateToToday();
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(dpFechaParto, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        contentPanel.add(new JLabel("Nombre Becerro:"), gbc);
        txtNombreBecerro = new JTextField(18);
        txtNombreBecerro.putClientProperty("JTextField.placeholderText", "Nombre del recién nacido");
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(txtNombreBecerro, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        contentPanel.add(new JLabel("Raza Becerro:"), gbc);
        txtRazaBecerro = new JTextField(18);
        txtRazaBecerro.putClientProperty("JTextField.placeholderText", "Ej. Holstein, Cruce...");
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(txtRazaBecerro, gbc);

        JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton okButton = EstilosUI.crearBotonPrimario("Registrar Nacimiento");
        okButton.addActionListener(e -> {
            ItemVaca itemVaca = (ItemVaca) cbxVacasEmbarazadas.getSelectedItem();
            if (itemVaca == null) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "No hay vacas embarazadas para registrar parto.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            LocalDate fechaNacimiento = dpFechaParto.getDate();
            if (fechaNacimiento == null) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "Debe seleccionar una fecha de parto válida.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (fechaNacimiento.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "La fecha de parto no puede ser futura.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vaca vacaMadre = itemVaca.vaca;
            Embarazo embarazo = vacaMadre.getUltimoEmbarazo();
            if (embarazo != null && embarazo.getFechaEmbarazo() != null && fechaNacimiento.isBefore(embarazo.getFechaEmbarazo())) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "La fecha de parto no puede ser anterior a la fecha de monta (" + embarazo.getFechaEmbarazo() + ").", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nombreBecerro = txtNombreBecerro.getText().trim();
            String razaBecerro = txtRazaBecerro.getText().trim();
            if (nombreBecerro.isEmpty()) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "Debe ingresar el nombre del becerro.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ItemToro itemToro = (ItemToro) cbxToros.getSelectedItem();
            Toro toroPadre = (itemToro != null) ? itemToro.toro : null;

            Becerrito nuevoBecerro = GestionFinca.getInstancia().registrarParto(vacaMadre, toroPadre, fechaNacimiento, nombreBecerro, razaBecerro);
            if (nuevoBecerro != null) {
                JOptionPane.showMessageDialog(FinalizarParto.this, "¡Nacimiento registrado con éxito!", "Información", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(FinalizarParto.this, "Error al registrar el parto en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPane.add(okButton);
        getRootPane().setDefaultButton(okButton);

        JButton cancelButton = EstilosUI.crearBotonSecundario("Cancelar");
        cancelButton.addActionListener(e -> dispose());
        buttonPane.add(cancelButton);
    }

    private void cargarVacasEmbarazadas() {
        cbxVacasEmbarazadas.removeAllItems();
        for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
            Embarazo ultimo = vaca.getUltimoEmbarazo();
            if (ultimo != null && !Boolean.TRUE.equals(ultimo.getFinalizado())) {
                cbxVacasEmbarazadas.addItem(new ItemVaca(vaca));
            }
        }
    }

    private void cargarToros() {
        cbxToros.removeAllItems();
        for (Toro toro : GestionFinca.getInstancia().getLosToros()) {
            cbxToros.addItem(new ItemToro(toro));
        }
        cbxToros.addItem(new ItemToro(null));
    }
}