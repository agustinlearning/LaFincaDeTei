package visual;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import logica.Becerrito;
import logica.Bovino;
import logica.Embarazo;
import logica.GestionFinca;
import logica.Toro;
import logica.Vaca;

public class ListarBovinos extends JDialog {

	private static final long serialVersionUID = -5479435531564122541L;
	private JPanel contentPane = new JPanel();
	private DefaultTableModel model;
	private JTable table;
	private Object[] row;
	private Bovino selected = null;
	private JButton btnModificar;
	private JButton btnEliminar;
	private JButton btnMedicamentos;
	private JComboBox<String> cbxTipo;
	private JTextPane txtBusqueda;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			@Override
			public void run() {
				try {
					ListarBovinos dialog = new ListarBovinos();
					dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
					dialog.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public ListarBovinos() {
		setTitle("Listado de Bovinos");
		setResizable(false);
		setBounds(100, 100, 630, 319);
		setLocationRelativeTo(null);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		contentPane.add(scrollPane, BorderLayout.CENTER);

		String[] headers = {"Código", "Nombre", "Raza", "Tipo", "Foto", "Embarazada", "Fecha Parto"};
		model = new DefaultTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int column) {
				if (column == 4) {
					return ImageIcon.class;
				}
				return Object.class;
			}

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		model.setColumnIdentifiers(headers);
		table = new JTable(model);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setRowHeight(110);
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting()) {
					return;
				}
				actualizarSeleccion();
			}
		});
		scrollPane.setViewportView(table);

		JPanel panel = new JPanel();
		panel.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panel, BorderLayout.SOUTH);
		panel.setLayout(new FlowLayout(FlowLayout.RIGHT));

		btnModificar = new JButton("Modificar");
		btnModificar.setEnabled(false);
		btnModificar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (selected != null) {
					AgregarBovino updBovino = new AgregarBovino(selected);
					updBovino.setModal(true);
					updBovino.setVisible(true);
					limpiarSeleccion();
					loadBovinos(txtBusqueda.getText());
				}
			}
		});
		btnModificar.setActionCommand("OK");
		panel.add(btnModificar);

		btnMedicamentos = new JButton("Ver Medicamentos");
		btnMedicamentos.setEnabled(false);
		btnMedicamentos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (selected != null) {
					VerMedicamentosBovino ventanaMed = new VerMedicamentosBovino(selected);
					ventanaMed.setModal(true);
					ventanaMed.setVisible(true);
				}
			}
		});
		panel.add(btnMedicamentos);

		btnEliminar = new JButton("Eliminar");
		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (selected != null) {
					int select = JOptionPane.showConfirmDialog(
							ListarBovinos.this,
							"¿Estás seguro que deseas eliminar el bovino: " + selected.getNombre() + "?",
							"Eliminar Bovino",
							JOptionPane.YES_NO_OPTION,
							JOptionPane.WARNING_MESSAGE);
					if (select == JOptionPane.YES_OPTION) {
						if (!GestionFinca.getInstancia().eliminarBovino(selected)) {
							JOptionPane.showMessageDialog(ListarBovinos.this, "No se pudo eliminar el bovino en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
							return;
						}
						limpiarSeleccion();
						loadBovinos(txtBusqueda.getText());
					}
				}
			}
		});
		btnEliminar.setEnabled(false);
		btnEliminar.setActionCommand("OK");
		panel.add(btnEliminar);

		JButton btnCerrar = new JButton("Cancelar");
		btnCerrar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnCerrar.setActionCommand("Cancel");
		panel.add(btnCerrar);

		JPanel panel_1 = new JPanel();
		panel_1.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panel_1, BorderLayout.NORTH);

		cbxTipo = new JComboBox<String>();
		cbxTipo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				limpiarSeleccion();
				loadBovinos(txtBusqueda.getText());
			}
		});
		panel_1.setLayout(new BoxLayout(panel_1, BoxLayout.X_AXIS));

		txtBusqueda = new JTextPane();
		panel_1.add(txtBusqueda);

		JButton btnBuscar = new JButton("Buscar");
		if (ListarBovinos.class.getResource("/recursos/Lupa.png") != null) {
			ImageIcon lupa = new ImageIcon(ListarBovinos.class.getResource("/recursos/Lupa.png"));
			btnBuscar.setSelectedIcon(lupa);
			btnBuscar.setIcon(lupa);
		}
		btnBuscar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				loadBovinos(txtBusqueda.getText());
			}
		});
		panel_1.add(btnBuscar);
		cbxTipo.setModel(new DefaultComboBoxModel<String>(new String[] {"Vacas", "Toros", "Becerritos"}));
		cbxTipo.setSelectedIndex(0);
		panel_1.add(cbxTipo);

		loadBovinos("");
	}

	private void actualizarSeleccion() {
		int index = table.getSelectedRow();
		if (index >= 0) {
			Object valorCelda = table.getValueAt(index, 0);
			if (valorCelda != null) {
				String idSeleccionado = valorCelda.toString();
				selected = GestionFinca.getInstancia().buscarBovinoPorId(idSeleccionado);
				boolean habilitado = (selected != null);
				if (btnEliminar != null) btnEliminar.setEnabled(habilitado);
				if (btnModificar != null) btnModificar.setEnabled(habilitado);
				if (btnMedicamentos != null) btnMedicamentos.setEnabled(habilitado);
				return;
			}
		}
		limpiarSeleccion();
	}

	private void limpiarSeleccion() {
		selected = null;
		if (btnEliminar != null) btnEliminar.setEnabled(false);
		if (btnModificar != null) btnModificar.setEnabled(false);
		if (btnMedicamentos != null) btnMedicamentos.setEnabled(false);
	}

	private boolean coincideBusqueda(Bovino bovino, String busqueda) {
		if (busqueda == null || busqueda.trim().isEmpty()) {
			return true;
		}
		String filtro = busqueda.trim().toLowerCase();
		boolean porNombre = bovino.getNombre() != null && bovino.getNombre().toLowerCase().contains(filtro);
		boolean porId = bovino.getId() != null && bovino.getId().toLowerCase().contains(filtro);
		return porNombre || porId;
	}

	private void loadBovinos(String busqueda) {
		model.setRowCount(0);
		String tipo = (String) cbxTipo.getSelectedItem();
		if (tipo == null) {
			return;
		}

		if (tipo.equalsIgnoreCase("vacas")) {
			for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
				if (!coincideBusqueda(vaca, busqueda)) {
					continue;
				}
				row = new Object[model.getColumnCount()];
				row[0] = vaca.getId();
				row[1] = vaca.getNombre();
				row[2] = vaca.getRaza();
				row[3] = "Vaca";
				row[4] = buscarImagen(vaca);
				if (vaca.getUltimoEmbarazo() != null) {
					Embarazo ultimo = vaca.getUltimoEmbarazo();
					if (Boolean.TRUE.equals(ultimo.getFinalizado())) {
						row[5] = "No (Último Finalizado)";
						row[6] = "N/A";
					} else {
						row[5] = ultimo.obtenerEstadoEmbarazo();
						LocalDate fechaParto = ultimo.getFechaPartoEsperada();
						row[6] = (fechaParto != null) ? fechaParto.toString() : "N/A";
					}
				} else {
					row[5] = "N/A";
					row[6] = "N/A";
				}
				model.addRow(row);
			}
		} else if (tipo.equalsIgnoreCase("toros")) {
			for (Toro toro : GestionFinca.getInstancia().getLosToros()) {
				if (!coincideBusqueda(toro, busqueda)) {
					continue;
				}
				row = new Object[model.getColumnCount()];
				row[0] = toro.getId();
				row[1] = toro.getNombre();
				row[2] = toro.getRaza();
				row[3] = "Toro";
				row[4] = buscarImagen(toro);
				row[5] = "N/A";
				row[6] = "N/A";
				model.addRow(row);
			}
		} else if (tipo.equalsIgnoreCase("Becerritos")) {
			for (Becerrito becerro : GestionFinca.getInstancia().getLosBecerritos()) {
				if (!coincideBusqueda(becerro, busqueda)) {
					continue;
				}
				row = new Object[model.getColumnCount()];
				row[0] = becerro.getId();
				row[1] = becerro.getNombre();
				row[2] = becerro.getRaza();

				if (becerro.getFechaNac() != null) {
					long mesesEdad = ChronoUnit.MONTHS.between(becerro.getFechaNac(), LocalDate.now());
					if (mesesEdad >= 24) {
						row[3] = "Becerrito (¡" + mesesEdad + " meses! Listo para adulto)";
					} else {
						row[3] = "Becerrito (" + mesesEdad + " meses)";
					}
				} else {
					row[3] = "Becerrito";
				}
				row[4] = buscarImagen(becerro);
				row[5] = "N/A";
				row[6] = "N/A";
				model.addRow(row);
			}
		}
	}

	private ImageIcon buscarImagen(Bovino bovino) {
		if (bovino == null) {
			return null;
		}
		// 1. Intentar con la ruta guardada en el bovino (normalizada)
		if (bovino.getUrlImagen() != null && !bovino.getUrlImagen().trim().isEmpty()) {
			Path rutaGuardada = Paths.get(bovino.getUrlImagen().replace("\\", "/"));
			if (Files.isRegularFile(rutaGuardada)) {
				return escalarIcono(rutaGuardada);
			}
		}
		// 2. Fallback directo sin recorrido recursivo del disco
		Path carpeta = Paths.get("src", "images");
		String base = "img_" + bovino.getId();
		String[] extensiones = {".jpg", ".jpeg", ".png"};
		for (String ext : extensiones) {
			Path candidato = carpeta.resolve(base + ext);
			if (Files.isRegularFile(candidato)) {
				return escalarIcono(candidato);
			}
		}
		return null;
	}

	private ImageIcon escalarIcono(Path ruta) {
		ImageIcon imagenIcono = new ImageIcon(ruta.toAbsolutePath().toString());
		java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(100, 100, java.awt.Image.SCALE_SMOOTH);
		return new ImageIcon(imagenEscalada);
	}
}
