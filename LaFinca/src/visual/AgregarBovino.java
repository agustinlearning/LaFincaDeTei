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
import java.time.LocalDate;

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
		setTitle("Registrar Bovino");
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
						String nombre = txtNombre.getText().trim();
						String raza = txtRaza.getText().trim();
						LocalDate fechaNac = dpFechaNac.getDate();
						String procedencia = (String) cbxProcedencia.getSelectedItem();

						if (nombre.isEmpty()) {
							JOptionPane.showMessageDialog(AgregarBovino.this, "Debe ingresar el nombre del bovino.", "Validación", JOptionPane.WARNING_MESSAGE);
							return;
						}
						if (fechaNac == null) {
							JOptionPane.showMessageDialog(AgregarBovino.this, "Debe seleccionar una fecha de nacimiento válida.", "Validación", JOptionPane.WARNING_MESSAGE);
							return;
						}
						if (fechaNac.isAfter(LocalDate.now())) {
							JOptionPane.showMessageDialog(AgregarBovino.this, "La fecha de nacimiento no puede ser futura.", "Validación", JOptionPane.WARNING_MESSAGE);
							return;
						}

						if (bovinoAModificar != null) {
							bovinoAModificar.setNombre(nombre);
							bovinoAModificar.setRaza(raza);
							bovinoAModificar.setFechaNac(fechaNac);
							bovinoAModificar.setProcedencia(procedencia);

							if (bovinoAModificar instanceof Becerrito) {
								((Becerrito) bovinoAModificar).setNumero(txtNumero.getText().trim());
							}

							String tipoSeleccionado = (String) cbxTipo.getSelectedItem();

							if (bovinoAModificar instanceof Becerrito) {
								if ("Vaca".equalsIgnoreCase(tipoSeleccionado)) {
									if (!GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "VACA")) {
										JOptionPane.showMessageDialog(AgregarBovino.this, "Error al cambiar el tipo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
										return;
									}
									Vaca nuevaVaca = new Vaca(bovinoAModificar.getId(), bovinoAModificar.getNombre(), bovinoAModificar.getUrlImagen(), bovinoAModificar.getFechaNac(), bovinoAModificar.getRaza(), bovinoAModificar.getProcedencia());
									nuevaVaca.getMisMedicamentos().addAll(bovinoAModificar.getMisMedicamentos());
									GestionFinca.getInstancia().getLasVacas().add(nuevaVaca);
									GestionFinca.getInstancia().getLosBecerritos().remove(bovinoAModificar);
									bovinoAModificar = nuevaVaca;

								} else if ("Toro".equalsIgnoreCase(tipoSeleccionado)) {
									if (!GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "TORO")) {
										JOptionPane.showMessageDialog(AgregarBovino.this, "Error al cambiar el tipo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
										return;
									}
									Toro nuevoToro = new Toro(bovinoAModificar.getId(), bovinoAModificar.getNombre(), bovinoAModificar.getUrlImagen(), bovinoAModificar.getFechaNac(), bovinoAModificar.getRaza(), bovinoAModificar.getProcedencia());
									nuevoToro.getMisMedicamentos().addAll(bovinoAModificar.getMisMedicamentos());
									GestionFinca.getInstancia().getLosToros().add(nuevoToro);
									GestionFinca.getInstancia().getLosBecerritos().remove(bovinoAModificar);
									bovinoAModificar = nuevoToro;
								}
							}

							if (!GestorBaseDatos.actualizarBovino(bovinoAModificar)) {
								JOptionPane.showMessageDialog(AgregarBovino.this, "Error al actualizar los datos en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
								return;
							}

							guardarImagenSiSeleccionada(bovinoAModificar);

							JOptionPane.showMessageDialog(AgregarBovino.this, "Bovino Modificado Exitosamente", "Información", JOptionPane.INFORMATION_MESSAGE);
							dispose();

						} else {
							int tipoIndex = cbxTipo.getSelectedIndex();
							Bovino nuevoBovino = null;
							String mensajeExito = "";
							boolean guardado = false;

							if (tipoIndex == 0) {
								Vaca vaca = Vaca.registrarNueva(nombre, "", fechaNac, raza, procedencia);
								guardado = GestionFinca.getInstancia().agregarVaca(vaca);
								nuevoBovino = vaca;
								mensajeExito = "Vaca Registrada";
							} else if (tipoIndex == 1) {
								Toro toro = new Toro(null, nombre, "", fechaNac, raza, procedencia);
								guardado = GestionFinca.getInstancia().agregarToro(toro);
								nuevoBovino = toro;
								mensajeExito = "Toro Registrado";
							} else if (tipoIndex == 2) {
								Becerrito becerrito = new Becerrito(null, nombre, "", fechaNac, raza, procedencia);
								becerrito.setNumero(txtNumero.getText().trim());
								guardado = GestionFinca.getInstancia().agregarBecerrito(becerrito);
								nuevoBovino = becerrito;
								mensajeExito = "Becerrito Registrado";
							}

							if (!guardado || nuevoBovino == null) {
								JOptionPane.showMessageDialog(AgregarBovino.this, "Error al guardar el bovino en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
								return;
							}

							guardarImagenSiSeleccionada(nuevoBovino);
							JOptionPane.showMessageDialog(AgregarBovino.this, mensajeExito, "Información", JOptionPane.INFORMATION_MESSAGE);
							clear();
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

				int resultado = fileChooser.showOpenDialog(AgregarBovino.this);

				if (resultado == JFileChooser.APPROVE_OPTION) {
					archivoSeleccionado = fileChooser.getSelectedFile();

					ImageIcon imagenIcono = new ImageIcon(archivoSeleccionado.getAbsolutePath());
					java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(172, 173, java.awt.Image.SCALE_SMOOTH);

					lblContenedorImagen.setIcon(new ImageIcon(imagenEscalada));
					lblContenedorImagen.setText("");
				}
			}
		});
		btnSeleccionar.setBounds(532, 35, 226, 23);
		contentPanel.add(btnSeleccionar);

		JLabel lblFechaDeEmbarazo = new JLabel("Fecha de Nacimiento");
		lblFechaDeEmbarazo.setBounds(351, 182, 160, 20);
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
		lblProcedencia.setBounds(51, 255, 105, 20);
		contentPanel.add(lblProcedencia);

		cbxProcedencia = new JComboBox<String>();
		cbxProcedencia.setModel(new DefaultComboBoxModel<String>(new String[] {"Nacido en finca", "Comprado"}));
		cbxProcedencia.setBounds(161, 252, 146, 26);
		contentPanel.add(cbxProcedencia);

		cbxTipo = new JComboBox<String>();
		cbxTipo.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				actualizarVisibilidadNumero();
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
		this();
		cargarDatosParaEdicion(bovino);
	}

	private void actualizarVisibilidadNumero() {
		boolean esBecerrito = cbxTipo.getSelectedIndex() == 2;
		if (lblNumero != null) lblNumero.setVisible(esBecerrito);
		if (txtNumero != null) txtNumero.setVisible(esBecerrito);
	}

	private void guardarImagenSiSeleccionada(Bovino bovino) {
		if (archivoSeleccionado == null || bovino == null || bovino.getId() == null) {
			return;
		}
		try {
			Path carpetaDestino = Paths.get("src", "images");
			if (!Files.exists(carpetaDestino)) {
				Files.createDirectories(carpetaDestino);
			}

			String nombreOriginal = archivoSeleccionado.getName();
			int punto = nombreOriginal.lastIndexOf('.');
			String extension = (punto >= 0) ? nombreOriginal.substring(punto).toLowerCase() : ".jpg";

			// Eliminar fotos anteriores del mismo bovino con otra extensión
			String[] extensiones = {".jpg", ".jpeg", ".png"};
			for (String ext : extensiones) {
				Path previo = carpetaDestino.resolve("img_" + bovino.getId() + ext);
				if (!ext.equals(extension) && Files.exists(previo)) {
					Files.deleteIfExists(previo);
				}
			}

			String nuevoNombre = "img_" + bovino.getId() + extension;
			Path archivoDestino = carpetaDestino.resolve(nuevoNombre);

			Files.copy(archivoSeleccionado.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);

			String rutaNormalizada = "src/images/" + nuevoNombre;
			bovino.setUrlImagen(rutaNormalizada);
			GestorBaseDatos.actualizarUrlImagen(bovino.getId(), rutaNormalizada);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "El bovino se guardó, pero hubo un error al copiar la imagen: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
		}
	}

	public void cargarDatosParaEdicion(Bovino bovino) {
		this.bovinoAModificar = bovino;
		setTitle("Modificar Bovino: " + bovino.getNombre());

		txtNombre.setText(bovino.getNombre());
		txtRaza.setText(bovino.getRaza());
		dpFechaNac.setDate(bovino.getFechaNac());
		cbxProcedencia.setSelectedItem(bovino.getProcedencia());

		if (bovino instanceof Vaca) {
			cbxTipo.setSelectedIndex(0);
			cbxTipo.setEnabled(false);
		} else if (bovino instanceof Toro) {
			cbxTipo.setSelectedIndex(1);
			cbxTipo.setEnabled(false);
		} else if (bovino instanceof Becerrito) {
			cbxTipo.setSelectedIndex(2);
			cbxTipo.setEnabled(true);
			String num = ((Becerrito) bovino).getNumero();
			txtNumero.setText(num != null ? num : "");
		}
		actualizarVisibilidadNumero();

		if (bovino.getUrlImagen() != null && !bovino.getUrlImagen().isEmpty()) {
			try {
				String rutaLimpia = bovino.getUrlImagen().replace("\\", "/");
				Path pathImg = Paths.get(rutaLimpia);
				if (Files.exists(pathImg)) {
					ImageIcon imagenIcono = new ImageIcon(pathImg.toAbsolutePath().toString());
					java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(172, 173, java.awt.Image.SCALE_SMOOTH);
					lblContenedorImagen.setIcon(new ImageIcon(imagenEscalada));
					lblContenedorImagen.setText("");
				}
			} catch (Exception e) {
				System.err.println("No se pudo cargar la imagen previa: " + e.getMessage());
			}
		}
	}

	private void clear() {
		txtNombre.setText("");
		dpFechaNac.setDateToToday();
		txtRaza.setText("");
		txtNumero.setText("");
		lblContenedorImagen.setText("Elija una imagen");
		lblContenedorImagen.setIcon(null);
		archivoSeleccionado = null;
	}
}