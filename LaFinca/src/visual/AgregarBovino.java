package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import logica.Becerrito;
import logica.Bovino;
import logica.ConfiguracionApp;
import logica.GestionFinca;
import logica.GestorBaseDatos;
import logica.Toro;
import logica.Vaca;

public class AgregarBovino extends JDialog {

	private static final long serialVersionUID = 1L;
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
	private JLabel lblGenero;
	private JComboBox<String> cbxGenero;

	private File archivoSeleccionado;

	public static void main(String[] args) {
		EstilosUI.aplicarTemaInicial();
		try {
			AgregarBovino dialog = new AgregarBovino();
			dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public AgregarBovino() {
		setTitle("Registrar Bovino");
		setMinimumSize(new Dimension(680, 400));
		setSize(740, 420);
		setResizable(true);
		setLocationRelativeTo(null);
		getContentPane().setLayout(new BorderLayout(0, 10));

		JPanel contentPanel = new JPanel(new BorderLayout(20, 0));
		contentPanel.setBorder(new EmptyBorder(18, 20, 10, 20));
		getContentPane().add(contentPanel, BorderLayout.CENTER);

		// --- COLUMNA IZQUIERDA: Formulario con GridBagLayout ---
		JPanel formPanel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(7, 4, 7, 10);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		int fila = 0;

		// Nombre
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(new JLabel("Nombre:"), gbc);
		txtNombre = new JTextField(18);
		txtNombre.putClientProperty("JTextField.placeholderText", "Ej. Lola");
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(txtNombre, gbc);
		fila++;

		// Tipo
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(new JLabel("Tipo:"), gbc);
		cbxTipo = new JComboBox<String>(new DefaultComboBoxModel<String>(new String[] {"Vaca", "Toro", "Becerrito"}));
		cbxTipo.setSelectedIndex(0);
		cbxTipo.addItemListener(e -> actualizarCamposBecerrito());
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(cbxTipo, gbc);
		fila++;

		// Raza
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(new JLabel("Raza:"), gbc);
		txtRaza = new JTextField(18);
		txtRaza.putClientProperty("JTextField.placeholderText", "Ej. Holstein, Brahman...");
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(txtRaza, gbc);
		fila++;

		// Procedencia
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(new JLabel("Procedencia:"), gbc);
		cbxProcedencia = new JComboBox<String>(new DefaultComboBoxModel<String>(new String[] {"Nacido en finca", "Comprado"}));
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(cbxProcedencia, gbc);
		fila++;

		// Fecha de Nacimiento
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(new JLabel("Fecha de Nacimiento:"), gbc);
		DatePickerSettings dateSettings = new DatePickerSettings();
		dateSettings.setFormatForDatesCommonEra("dd/MM/yyyy");
		dpFechaNac = new DatePicker(dateSettings);
		dpFechaNac.setDateToToday();
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(dpFechaNac, gbc);
		fila++;

		// Número (solo Becerrito)
		lblNumero = new JLabel("Número / Arete:");
		lblNumero.setVisible(false);
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(lblNumero, gbc);
		txtNumero = new JTextField(18);
		txtNumero.putClientProperty("JTextField.placeholderText", "Opcional");
		txtNumero.setVisible(false);
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(txtNumero, gbc);
		fila++;

		// Género (solo Becerrito)
		lblGenero = new JLabel("Género:");
		lblGenero.setVisible(false);
		gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
		formPanel.add(lblGenero, gbc);
		cbxGenero = new JComboBox<String>(new DefaultComboBoxModel<String>(new String[] {"Hembra", "Macho"}));
		cbxGenero.setVisible(false);
		gbc.gridx = 1; gbc.weightx = 1.0;
		formPanel.add(cbxGenero, gbc);

		contentPanel.add(formPanel, BorderLayout.CENTER);

		// --- COLUMNA DERECHA: Vista previa de imagen ---
		JPanel panelFoto = new JPanel(new BorderLayout(0, 10));
		panelFoto.setPreferredSize(new Dimension(230, 260));
		panelFoto.setBorder(BorderFactory.createTitledBorder("Fotografía"));

		lblContenedorImagen = new JLabel("Sin imagen seleccionada", SwingConstants.CENTER);
		lblContenedorImagen.setPreferredSize(new Dimension(200, 200));
		panelFoto.add(lblContenedorImagen, BorderLayout.CENTER);

		btnSeleccionar = EstilosUI.crearBotonSecundario("Buscar Imagen...");
		btnSeleccionar.addActionListener(e -> seleccionarImagen());
		JPanel panelBtnFoto = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		panelBtnFoto.add(btnSeleccionar);
		panelFoto.add(panelBtnFoto, BorderLayout.SOUTH);

		contentPanel.add(panelFoto, BorderLayout.EAST);

		// --- BARRA INFERIOR: Botones ---
		JPanel buttonPane = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPane.setBorder(new EmptyBorder(0, 16, 8, 16));
		getContentPane().add(buttonPane, BorderLayout.SOUTH);

		JButton okButton = EstilosUI.crearBotonPrimario("Guardar");
		okButton.addActionListener(e -> guardarBovino());
		buttonPane.add(okButton);
		getRootPane().setDefaultButton(okButton);

		JButton cancelButton = EstilosUI.crearBotonSecundario("Cancelar");
		cancelButton.addActionListener(e -> dispose());
		buttonPane.add(cancelButton);
	}

	public AgregarBovino(Bovino bovino) {
		this();
		cargarDatosParaEdicion(bovino);
	}

	private void seleccionarImagen() {
		JFileChooser fileChooser = new JFileChooser();
		FileNameExtensionFilter filtro = new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png");
		fileChooser.setFileFilter(filtro);

		int resultado = fileChooser.showOpenDialog(this);
		if (resultado == JFileChooser.APPROVE_OPTION) {
			archivoSeleccionado = fileChooser.getSelectedFile();
			ImageIcon icono = EstilosUI.escalarImagenProporcional(archivoSeleccionado.toPath(), 196, 196);
			if (icono != null) {
				lblContenedorImagen.setIcon(icono);
				lblContenedorImagen.setText("");
			}
		}
	}

	private void guardarBovino() {
		String nombre = txtNombre.getText().trim();
		String raza = txtRaza.getText().trim();
		LocalDate fechaNac = dpFechaNac.getDate();
		String procedencia = (String) cbxProcedencia.getSelectedItem();

		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Debe ingresar el nombre del bovino.", "Validación", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (fechaNac == null) {
			JOptionPane.showMessageDialog(this, "Debe seleccionar una fecha de nacimiento válida.", "Validación", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (fechaNac.isAfter(LocalDate.now())) {
			JOptionPane.showMessageDialog(this, "La fecha de nacimiento no puede ser futura.", "Validación", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (bovinoAModificar != null) {
			bovinoAModificar.setNombre(nombre);
			bovinoAModificar.setRaza(raza);
			bovinoAModificar.setFechaNac(fechaNac);
			bovinoAModificar.setProcedencia(procedencia);

			if (bovinoAModificar instanceof Becerrito) {
				Becerrito bec = (Becerrito) bovinoAModificar;
				bec.setNumero(txtNumero.getText().trim());
				bec.setGenero((String) cbxGenero.getSelectedItem());
			}

			String tipoSeleccionado = (String) cbxTipo.getSelectedItem();

			if (bovinoAModificar instanceof Becerrito) {
				if ("Vaca".equalsIgnoreCase(tipoSeleccionado)) {
					if (!GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "VACA")) {
						JOptionPane.showMessageDialog(this, "Error al cambiar el tipo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
						return;
					}
					Vaca nuevaVaca = new Vaca(bovinoAModificar.getId(), bovinoAModificar.getNombre(), bovinoAModificar.getUrlImagen(), bovinoAModificar.getFechaNac(), bovinoAModificar.getRaza(), bovinoAModificar.getProcedencia());
					nuevaVaca.getMisMedicamentos().addAll(bovinoAModificar.getMisMedicamentos());
					GestionFinca.getInstancia().getLasVacas().add(nuevaVaca);
					GestionFinca.getInstancia().getLosBecerritos().remove(bovinoAModificar);
					bovinoAModificar = nuevaVaca;

				} else if ("Toro".equalsIgnoreCase(tipoSeleccionado)) {
					if (!GestorBaseDatos.actualizarTipoBovino(bovinoAModificar.getId(), "TORO")) {
						JOptionPane.showMessageDialog(this, "Error al cambiar el tipo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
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
				JOptionPane.showMessageDialog(this, "Error al actualizar los datos en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}

			guardarImagenSiSeleccionada(bovinoAModificar);

			JOptionPane.showMessageDialog(this, "Bovino modificado exitosamente.", "Información", JOptionPane.INFORMATION_MESSAGE);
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
				mensajeExito = "Vaca registrada correctamente.";
			} else if (tipoIndex == 1) {
				Toro toro = new Toro(null, nombre, "", fechaNac, raza, procedencia);
				guardado = GestionFinca.getInstancia().agregarToro(toro);
				nuevoBovino = toro;
				mensajeExito = "Toro registrado correctamente.";
			} else if (tipoIndex == 2) {
				Becerrito becerrito = new Becerrito(null, nombre, "", fechaNac, raza, procedencia);
				becerrito.setNumero(txtNumero.getText().trim());
				becerrito.setGenero((String) cbxGenero.getSelectedItem());
				guardado = GestionFinca.getInstancia().agregarBecerrito(becerrito);
				nuevoBovino = becerrito;
				mensajeExito = "Becerrito registrado correctamente.";
			}

			if (!guardado || nuevoBovino == null) {
				JOptionPane.showMessageDialog(this, "Error al guardar el bovino en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}

			guardarImagenSiSeleccionada(nuevoBovino);
			JOptionPane.showMessageDialog(this, mensajeExito, "Información", JOptionPane.INFORMATION_MESSAGE);
			clear();
		}
	}

	private void actualizarCamposBecerrito() {
		boolean esBecerrito = cbxTipo.getSelectedIndex() == 2;
		if (lblNumero != null) lblNumero.setVisible(esBecerrito);
		if (txtNumero != null) txtNumero.setVisible(esBecerrito);
		if (lblGenero != null) lblGenero.setVisible(esBecerrito);
		if (cbxGenero != null) cbxGenero.setVisible(esBecerrito);
		revalidate();
		repaint();
	}

	private void guardarImagenSiSeleccionada(Bovino bovino) {
		if (archivoSeleccionado == null || bovino == null || bovino.getId() == null) {
			return;
		}
		try {
			Path carpetaDestino = ConfiguracionApp.getDirectorioImagenes();
			Files.createDirectories(carpetaDestino);

			String nombreOriginal = archivoSeleccionado.getName();
			int punto = nombreOriginal.lastIndexOf('.');
			String extension = (punto >= 0) ? nombreOriginal.substring(punto).toLowerCase() : ".jpg";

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

			bovino.setUrlImagen(nuevoNombre);
			GestorBaseDatos.actualizarUrlImagen(bovino.getId(), nuevoNombre);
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
			Becerrito bec = (Becerrito) bovino;
			txtNumero.setText(bec.getNumero() != null ? bec.getNumero() : "");
			if (bec.getGenero() != null) {
				cbxGenero.setSelectedItem(bec.getGenero());
			}
		}
		actualizarCamposBecerrito();

		Path rutaImg = ConfiguracionApp.resolverRutaImagen(bovino);
		ImageIcon icono = EstilosUI.escalarImagenProporcional(rutaImg, 196, 196);
		if (icono != null) {
			lblContenedorImagen.setIcon(icono);
			lblContenedorImagen.setText("");
		}
	}

	private void clear() {
		txtNombre.setText("");
		dpFechaNac.setDateToToday();
		txtRaza.setText("");
		txtNumero.setText("");
		lblContenedorImagen.setText("Sin imagen seleccionada");
		lblContenedorImagen.setIcon(null);
		archivoSeleccionado = null;
	}
}