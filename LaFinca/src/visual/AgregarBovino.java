package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.*;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import logica.Becerrito;
import logica.Bovino;
import logica.GestionFinca;
import logica.Vaca;
import logica.GestorBaseDatos;
import logica.Toro;

public class AgregarBovino extends JDialog {

	private final JPanel contentPanel = new JPanel();
	private JTextField txtNombre;
	private JButton btnSeleccionar;
	private JLabel lblContenedorImagen;
	private Bovino bovinoAModificar = null;
	
	
	private DatePicker dpFechaNac;
	
	private JTextField txtRaza;
	private JComboBox<String> cbxProcedencia;
	private JComboBox<String> cbxTipo;
	private JLabel lblNumero;
	private JTextField txtNumero;
	
	private File archivoSeleccionado;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			AgregarBovino dialog = new AgregarBovino();
			dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public AgregarBovino() {
		setBounds(100, 100, 810, 387);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);
		setResizable(false);
		setLocationRelativeTo(null);
		
		JLabel lblNewLabel = new JLabel("Nombre: ");
		lblNewLabel.setBounds(51, 36, 69, 20);
		contentPanel.add(lblNewLabel);
		
		txtNombre = new JTextField();
		txtNombre.setBounds(161, 33, 146, 26);
		contentPanel.add(txtNombre);
		txtNombre.setColumns(10);
		
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("Guardar");
				okButton.addActionListener(new ActionListener() {
				    public void actionPerformed(ActionEvent e) {
				    	if (bovinoAModificar != null) {
				            
				            bovinoAModificar.setNombre(txtNombre.getText());
				            bovinoAModificar.setRaza(txtRaza.getText());
				            bovinoAModificar.setFechaNac(dpFechaNac.getDate());
				            bovinoAModificar.setProcedencia((String) cbxProcedencia.getSelectedItem());
				            
				            if (bovinoAModificar instanceof Becerrito) {
				                ((Becerrito) bovinoAModificar).setNumero(txtNumero.getText());
				            }
				            
				            // ---> INICIO NUEVA LÓGICA DE CONVERSIÓN <---
				            String tipoSeleccionado = (String) cbxTipo.getSelectedItem();
				            
				            if (bovinoAModificar instanceof Becerrito) {
				                if (tipoSeleccionado.equalsIgnoreCase("Vaca")) {
				                    Vaca nuevaVaca = new Vaca(bovinoAModificar.getId(), bovinoAModificar.getNombre(), bovinoAModificar.getUrlImagen(), bovinoAModificar.getFechaNac(), bovinoAModificar.getRaza(), bovinoAModificar.getProcedencia());
				                    GestionFinca.getInstancia().getLasVacas().add(nuevaVaca);
				                    GestionFinca.getInstancia().getLosBecerritos().remove(bovinoAModificar);
				                    GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "VACA");
				                    
				                    bovinoAModificar = nuevaVaca; // Reasignamos para que la imagen se guarde en la Vaca si seleccionaste una nueva
				                    
				                } else if (tipoSeleccionado.equalsIgnoreCase("Toro")) {
				                    Toro nuevoToro = new Toro(bovinoAModificar.getId(), bovinoAModificar.getNombre(), bovinoAModificar.getUrlImagen(), bovinoAModificar.getFechaNac(), bovinoAModificar.getRaza(), bovinoAModificar.getProcedencia());
				                    GestionFinca.getInstancia().getLosToros().add(nuevoToro);
				                    GestionFinca.getInstancia().getLosBecerritos().remove(bovinoAModificar);
				                    GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "TORO");
				                    
				                    bovinoAModificar = nuevoToro; // Reasignamos para que la imagen se guarde en el Toro si seleccionaste una nueva
				                }
				            }
				            
				            GestorBaseDatos.actualizarBovino(bovinoAModificar);
				            
				            if (archivoSeleccionado != null) {
				                try {
				                    Path carpetaDestino = Paths.get("src/images");
				                    if (!Files.exists(carpetaDestino)) {
				                        Files.createDirectories(carpetaDestino);
				                    }
				                    
				                    String nombreOriginal = archivoSeleccionado.getName();
				                    String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
				                    
				                    String nuevoNombre = "img_" + bovinoAModificar.getId() + extension;
				                    Path archivoDestino = carpetaDestino.resolve(nuevoNombre);
				                    
				                    Files.copy(archivoSeleccionado.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);
				                    
				                    bovinoAModificar.setUrlImagen(archivoDestino.toString());
				                    GestorBaseDatos.actualizarUrlImagen(bovinoAModificar.getId(), bovinoAModificar.getUrlImagen());
				                    
				                } catch (IOException ex) {
				                    ex.printStackTrace();
				                }
				            }
				            
				            JOptionPane.showMessageDialog(null, "Bovino Modificado Exitosamente", "Información", JOptionPane.INFORMATION_MESSAGE);
				            dispose(); 
				            
				        } 
				        else { 
				            if(cbxTipo.getSelectedIndex() == 0) {
				                Vaca vaca = Vaca.registrarNueva(
				                        txtNombre.getText(),
				                        "", 
				                        dpFechaNac.getDate(),
				                        txtRaza.getText(),
				                        (String) cbxProcedencia.getSelectedItem()
				                );
				                
				                GestionFinca.getInstancia().agregarVaca(vaca);
				                
				                if (archivoSeleccionado != null) {
				                    try {
				                        Path carpetaDestino = Paths.get("src/images");
				                        if (!Files.exists(carpetaDestino)) {
				                            Files.createDirectories(carpetaDestino);
				                        }
				                        String nombreOriginal = archivoSeleccionado.getName();
				                        String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
				                        String nuevoNombre = "img_" + vaca.getId() + extension;
				                        Path archivoDestino = carpetaDestino.resolve(nuevoNombre);
				                        Files.copy(archivoSeleccionado.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);
				                        vaca.setUrlImagen(archivoDestino.toString()); 
				                        GestorBaseDatos.actualizarUrlImagen(vaca.getId(), vaca.getUrlImagen());
				                    } catch (IOException ex) {
				                        ex.printStackTrace();
				                    }
				                }
				                JOptionPane.showMessageDialog(null, "Vaca Registrada", "Información", JOptionPane.INFORMATION_MESSAGE);
				                clear();
				            }
				            
				            if(cbxTipo.getSelectedIndex() == 1) {
				                Toro toro = new Toro(
				                        "", 
				                        txtNombre.getText(),
				                        "",
				                        dpFechaNac.getDate(),
				                        txtRaza.getText(),
				                        (String) cbxProcedencia.getSelectedItem()
				                );
				                
				                GestionFinca.getInstancia().agregarToro(toro);
				                
				                if (archivoSeleccionado != null) {
				                    try {
				                        Path carpetaDestino = Paths.get("src/images");
				                        if (!Files.exists(carpetaDestino)) {
				                            Files.createDirectories(carpetaDestino);
				                        }
				                        String nombreOriginal = archivoSeleccionado.getName();
				                        String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
				                        String nuevoNombre = "img_" + toro.getId() + extension;
				                        Path archivoDestino = carpetaDestino.resolve(nuevoNombre);
				                        Files.copy(archivoSeleccionado.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);
				                        toro.setUrlImagen(archivoDestino.toString());
				                        GestorBaseDatos.actualizarUrlImagen(toro.getId(), toro.getUrlImagen());
				                    } catch (IOException ex) {
				                        ex.printStackTrace();
				                    }
				                }
				                JOptionPane.showMessageDialog(null, "Toro Registrado", "Información", JOptionPane.INFORMATION_MESSAGE);
				                clear();
				            }
				            
				            // --- AÑADIR BECERRITO ---
				            if(cbxTipo.getSelectedIndex() == 2) {
				                Becerrito becerrito = new Becerrito(
				                        "", 
				                        txtNombre.getText(),
				                        "",
				                        dpFechaNac.getDate(),
				                        txtRaza.getText(),
				                        (String) cbxProcedencia.getSelectedItem()
				                );
				                
				                becerrito.setNumero(txtNumero.getText());
				                GestionFinca.getInstancia().agregarBecerrito(becerrito);
				                
				                if (archivoSeleccionado != null) {
				                    try {
				                        Path carpetaDestino = Paths.get("src/images");
				                        if (!Files.exists(carpetaDestino)) {
				                            Files.createDirectories(carpetaDestino);
				                        }
				                        String nombreOriginal = archivoSeleccionado.getName();
				                        String extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
				                        String nuevoNombre = "img_" + becerrito.getId() + extension;
				                        Path archivoDestino = carpetaDestino.resolve(nuevoNombre);
				                        Files.copy(archivoSeleccionado.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);
				                        becerrito.setUrlImagen(archivoDestino.toString());
				                        GestorBaseDatos.actualizarUrlImagen(becerrito.getId(), becerrito.getUrlImagen());
				                    } catch (IOException ex) {
				                        ex.printStackTrace();
				                    }
				                }
				                JOptionPane.showMessageDialog(null, "Becerrito Registrado", "Información", JOptionPane.INFORMATION_MESSAGE);
				                clear();
				            }
				        }
				    }
				});
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cancelar");
				cancelButton.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
		
		lblContenedorImagen = new JLabel("Elija una imagen", SwingConstants.CENTER);
		lblContenedorImagen.setBounds(561, 91, 172, 173);
		contentPanel.add(lblContenedorImagen);
		
		btnSeleccionar = new JButton("Buscar Imagen...");
		btnSeleccionar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JFileChooser fileChooser = new JFileChooser();
				FileNameExtensionFilter filtro = new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png");
				fileChooser.setFileFilter(filtro);

				int resultado = fileChooser.showOpenDialog(null);
				
				if (resultado == JFileChooser.APPROVE_OPTION) {
					archivoSeleccionado = fileChooser.getSelectedFile();
					
					ImageIcon imagenIcono = new ImageIcon(archivoSeleccionado.getAbsolutePath());
					java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(200, 200, java.awt.Image.SCALE_SMOOTH);
					
					lblContenedorImagen.setIcon(new ImageIcon(imagenEscalada));
					lblContenedorImagen.setText(""); 
				}
			}
		});
		btnSeleccionar.setBounds(532, 35, 226, 23);
		contentPanel.add(btnSeleccionar);
		
		JLabel lblFechaDeEmbarazo = new JLabel("Fecha de Nacimiento");
		lblFechaDeEmbarazo.setBounds(351, 182, 146, 20);
		contentPanel.add(lblFechaDeEmbarazo);
		
		DatePickerSettings dateSettings = new DatePickerSettings();
		dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
		
		dpFechaNac = new DatePicker(dateSettings);
		dpFechaNac.setDateToToday(); 
		dpFechaNac.setBounds(351, 252, 180, 26); 
		contentPanel.add(dpFechaNac);
		
		JLabel lblRaza = new JLabel("Raza: ");
		lblRaza.setBounds(51, 182, 69, 20);
		contentPanel.add(lblRaza);
		
		txtRaza = new JTextField();
		txtRaza.setColumns(10);
		txtRaza.setBounds(161, 179, 146, 26);
		contentPanel.add(txtRaza);
		
		JLabel lblProcedencia = new JLabel("Procedencia: ");
		lblProcedencia.setBounds(51, 255, 95, 20);
		contentPanel.add(lblProcedencia);
		
		cbxProcedencia = new JComboBox<String>();
		cbxProcedencia.setModel(new DefaultComboBoxModel<String>(new String[] {"Nacido en finca", "Comprado"}));
		cbxProcedencia.setBounds(161, 252, 146, 26);
		contentPanel.add(cbxProcedencia);
		
		cbxTipo = new JComboBox<String>();
		cbxTipo.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				if(cbxTipo.getSelectedIndex() != 2)
				{
					lblNumero.setVisible(false);
					txtNumero.setVisible(false);
				}
				else
				{
					lblNumero.setVisible(true);
					txtNumero.setVisible(true);
				}
			}
		});
		cbxTipo.setModel(new DefaultComboBoxModel<String>(new String[] {"Vaca", "Toro", "Becerrito"}));
		cbxTipo.setSelectedIndex(0);
		cbxTipo.setBounds(161, 102, 146, 26);
		contentPanel.add(cbxTipo);
		
		JLabel lblTipo = new JLabel("Tipo");
		lblTipo.setBounds(51, 105, 69, 20);
		contentPanel.add(lblTipo);
		
		lblNumero = new JLabel("Numero");
		lblNumero.setVisible(false);
		lblNumero.setBounds(351, 33, 146, 23);
		contentPanel.add(lblNumero);
		
		txtNumero = new JTextField();
		txtNumero.setBounds(351, 102, 146, 26);
		txtNumero.setVisible(false);
		contentPanel.add(txtNumero);
		txtNumero.setColumns(10);
	}

	public AgregarBovino(Bovino bovino) {
	    this(); // 
	    this.bovinoAModificar = bovino;
	    setTitle("Modificar Bovino");
	    
	    txtNombre.setText(bovino.getNombre());
	    txtRaza.setText(bovino.getRaza());
	    dpFechaNac.setDate(bovino.getFechaNac());
	    cbxProcedencia.setSelectedItem(bovino.getProcedencia());
	    if (bovino.getUrlImagen() != null && !bovino.getUrlImagen().isEmpty()) {
	        ImageIcon imagenIcono = new ImageIcon(bovino.getUrlImagen());
	        java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(200, 200, java.awt.Image.SCALE_SMOOTH);
	        lblContenedorImagen.setIcon(new ImageIcon(imagenEscalada));
	        lblContenedorImagen.setText("");
	    }
	    cbxTipo.setEnabled(false);
	    if (bovino instanceof Vaca) cbxTipo.setSelectedIndex(0);
	    else if (bovino instanceof Toro) cbxTipo.setSelectedIndex(1);
	    else if (bovino instanceof Becerrito) {
	        cbxTipo.setSelectedIndex(2);
	        txtNumero.setText(((Becerrito)bovino).getNumero());
	    }
	}
	
	public void cargarDatosParaEdicion(logica.Bovino bovino) {
        this.bovinoAModificar = bovino;
        setTitle("Modificar Bovino: " + bovino.getNombre());
        
        txtNombre.setText(bovino.getNombre());
        txtRaza.setText(bovino.getRaza());
        dpFechaNac.setDate(bovino.getFechaNac());
        cbxProcedencia.setSelectedItem(bovino.getProcedencia());
        
        if (bovino instanceof logica.Vaca) {
            cbxTipo.setSelectedIndex(0);
        } else if (bovino instanceof logica.Toro) {
            cbxTipo.setSelectedIndex(1);
        } else if (bovino instanceof logica.Becerrito) {
            cbxTipo.setSelectedIndex(2);
        }
        
        // Cargar imagen si existe
        if (bovino.getUrlImagen() != null && !bovino.getUrlImagen().isEmpty()) {
            try {
                ImageIcon imagenIcono = new ImageIcon(bovino.getUrlImagen());
                java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(200, 200, java.awt.Image.SCALE_SMOOTH);
                lblContenedorImagen.setIcon(new ImageIcon(imagenEscalada));
                lblContenedorImagen.setText("");
            } catch (Exception e) {
                System.out.println("No se pudo cargar la imagen previa");
            }
        }
    }
	
	private void clear() {
		txtNombre.setText("");
		dpFechaNac.setDateToToday();
		txtRaza.setText("");
		lblContenedorImagen.setText("Imagen no seleccionada");
		lblContenedorImagen.setIcon(null);
		archivoSeleccionado = null;
	}
}