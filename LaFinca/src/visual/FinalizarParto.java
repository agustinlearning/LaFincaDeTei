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
    private final JPanel contentPanel = new JPanel();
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
        setBounds(100, 100, 450, 320);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        getContentPane().add(contentPanel, BorderLayout.CENTER);
        contentPanel.setLayout(null);

        JLabel lblVaca = new JLabel("Vaca Madre:");
        lblVaca.setBounds(30, 20, 120, 20);
        contentPanel.add(lblVaca);

        cbxVacasEmbarazadas = new JComboBox<ItemVaca>();
        cbxVacasEmbarazadas.setBounds(160, 20, 220, 24);
        cargarVacasEmbarazadas();
        contentPanel.add(cbxVacasEmbarazadas);

        JLabel lblToro = new JLabel("Toro Padre:");
        lblToro.setBounds(30, 60, 120, 20);
        contentPanel.add(lblToro);

        cbxToros = new JComboBox<ItemToro>();
        cbxToros.setBounds(160, 60, 220, 24);
        cargarToros();
        contentPanel.add(cbxToros);

        JLabel lblFecha = new JLabel("Fecha de Parto:");
        lblFecha.setBounds(30, 100, 120, 20);
        contentPanel.add(lblFecha);

        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaParto = new DatePicker(dateSettings);
        dpFechaParto.setDateToToday();
        dpFechaParto.setBounds(160, 100, 220, 26);
        contentPanel.add(dpFechaParto);

        JLabel lblNombreBecerro = new JLabel("Nombre Becerro:");
        lblNombreBecerro.setBounds(30, 140, 120, 20);
        contentPanel.add(lblNombreBecerro);

        txtNombreBecerro = new JTextField();
        txtNombreBecerro.setBounds(160, 140, 220, 26);
        contentPanel.add(txtNombreBecerro);

        JLabel lblRazaBecerro = new JLabel("Raza Becerro:");
        lblRazaBecerro.setBounds(30, 180, 120, 20);
        contentPanel.add(lblRazaBecerro);

        txtRazaBecerro = new JTextField();
        txtRazaBecerro.setBounds(160, 180, 220, 26);
        contentPanel.add(txtRazaBecerro);

        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);

        JButton okButton = new JButton("Registrar Nacimiento");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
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