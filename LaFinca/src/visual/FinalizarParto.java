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

    private final JPanel contentPanel = new JPanel();
    private JComboBox<String> cbxVacasEmbarazadas;
    private JComboBox<String> cbxToros;
    private DatePicker dpFechaParto;
    private JTextField txtNombreBecerro;
    private JTextField txtRazaBecerro;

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
        
        cbxVacasEmbarazadas = new JComboBox<String>();
        cbxVacasEmbarazadas.setBounds(160, 20, 200, 22);
        cargarVacasEmbarazadas();
        contentPanel.add(cbxVacasEmbarazadas);
        
        JLabel lblToro = new JLabel("Toro Padre:");
        lblToro.setBounds(30, 60, 120, 20);
        contentPanel.add(lblToro);
        
        cbxToros = new JComboBox<String>();
        cbxToros.setBounds(160, 60, 200, 22);
        cargarToros();
        contentPanel.add(cbxToros);
        
        JLabel lblFecha = new JLabel("Fecha de Parto:");
        lblFecha.setBounds(30, 100, 120, 20);
        contentPanel.add(lblFecha);
        
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
        dpFechaParto = new DatePicker(dateSettings);
        dpFechaParto.setDateToToday();
        dpFechaParto.setBounds(160, 100, 200, 26);
        contentPanel.add(dpFechaParto);
        
        JLabel lblNombreBecerro = new JLabel("Nombre Becerro:");
        lblNombreBecerro.setBounds(30, 140, 120, 20);
        contentPanel.add(lblNombreBecerro);
        
        txtNombreBecerro = new JTextField();
        txtNombreBecerro.setBounds(160, 140, 200, 26);
        contentPanel.add(txtNombreBecerro);
        
        JLabel lblRazaBecerro = new JLabel("Raza Becerro:");
        lblRazaBecerro.setBounds(30, 180, 120, 20);
        contentPanel.add(lblRazaBecerro);
        
        txtRazaBecerro = new JTextField();
        txtRazaBecerro.setBounds(160, 180, 200, 26);
        contentPanel.add(txtRazaBecerro);
        
        JPanel buttonPane = new JPanel();
        buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        getContentPane().add(buttonPane, BorderLayout.SOUTH);
        
        JButton okButton = new JButton("Registrar Nacimiento");
        okButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (cbxVacasEmbarazadas.getSelectedIndex() == -1) {
                    JOptionPane.showMessageDialog(null, "No hay vacas embarazadas para registrar parto.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String nombreVaca = (String) cbxVacasEmbarazadas.getSelectedItem();
                String nombreToro = (String) cbxToros.getSelectedItem();
                
                Vaca vacaMadre = null;
                for (Vaca v : GestionFinca.getInstancia().getLasVacas()) {
                    if (v.getNombre().equals(nombreVaca)) {
                        vacaMadre = v;
                        break;
                    }
                }
                
                if (vacaMadre != null) {
                    Embarazo embarazo = vacaMadre.getUltimoEmbarazo();
                    LocalDate fechaNacimiento = dpFechaParto.getDate();
                    
                    embarazo.terminarEmbarazo(nombreToro, fechaNacimiento);
                    logica.GestorBaseDatos.actualizarEmbarazoParto(embarazo, nombreToro);
                    Becerrito nuevoBecerro = new Becerrito(null, txtNombreBecerro.getText(), "", fechaNacimiento, txtRazaBecerro.getText(), "Nacido en finca");
                    GestionFinca.getInstancia().agregarBecerrito(nuevoBecerro);
                    vacaMadre.getMisHijos().add(nuevoBecerro);
                    
                    JOptionPane.showMessageDialog(null, "¡Nacimiento registrado con éxito!", "Información", JOptionPane.INFORMATION_MESSAGE);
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

    private void cargarVacasEmbarazadas() {
        cbxVacasEmbarazadas.removeAllItems();
        for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
            Embarazo ultimo = vaca.getUltimoEmbarazo();
            if (ultimo != null && !Boolean.TRUE.equals(ultimo.getFinalizado())) {
                cbxVacasEmbarazadas.addItem(vaca.getNombre());
            }
        }
    }
    
    private void cargarToros() {
        cbxToros.removeAllItems();
        for (Toro toro : GestionFinca.getInstancia().getLosToros()) {
            cbxToros.addItem(toro.getNombre());
        }
        if(cbxToros.getItemCount() == 0) {
            cbxToros.addItem("Sin Toro Registrado");
        }
    }
}