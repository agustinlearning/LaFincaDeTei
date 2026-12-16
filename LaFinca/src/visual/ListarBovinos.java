package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import logica.Becerrito;
import logica.Bovino;
import logica.ConfiguracionApp;
import logica.Embarazo;
import logica.GestionFinca;
import logica.Toro;
import logica.Vaca;

public class ListarBovinos extends JDialog {

	private static final long serialVersionUID = -5479435531564122541L;
	private JPanel contentPane;
	private DefaultTableModel model;
	private JTable table;
	private Bovino selected = null;
	private JButton btnModificar;
	private JButton btnEliminar;
	private JButton btnMedicamentos;
	private JComboBox<String> cbxTipo;
	private JTextField txtBusqueda;
	private JLabel lblContador;

	public static void main(String[] args) {
		EstilosUI.aplicarTemaInicial();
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

	public ListarBovinos() {
		setTitle("Listado de Bovinos");
		setResizable(true);
		setMinimumSize(new Dimension(780, 460));
		setSize(940, 560);
		setLocationRelativeTo(null);

		contentPane = new JPanel(new BorderLayout(0, 12));
		contentPane.setBorder(new EmptyBorder(14, 16, 14, 16));
		setContentPane(contentPane);

		// --- BARRA SUPERIOR: Búsqueda y filtro ---
		JPanel panelFiltros = new JPanel(new BorderLayout(10, 0));

		txtBusqueda = new JTextField();
		txtBusqueda.putClientProperty("JTextField.placeholderText", "Buscar por nombre, código o raza...");
		txtBusqueda.putClientProperty("JTextField.showClearButton", true);
		txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
			@Override public void insertUpdate(DocumentEvent e) { loadBovinos(txtBusqueda.getText()); }
			@Override public void removeUpdate(DocumentEvent e) { loadBovinos(txtBusqueda.getText()); }
			@Override public void changedUpdate(DocumentEvent e) { loadBovinos(txtBusqueda.getText()); }
		});
		panelFiltros.add(txtBusqueda, BorderLayout.CENTER);

		JPanel panelDerechaFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		JLabel lblMostrar = new JLabel("Mostrar:");
		cbxTipo = new JComboBox<String>(new DefaultComboBoxModel<String>(new String[] {"Todos", "Vacas", "Toros", "Becerritos"}));
		cbxTipo.setSelectedIndex(0);
		cbxTipo.addActionListener(e -> {
			limpiarSeleccion();
			loadBovinos(txtBusqueda.getText());
		});
		panelDerechaFiltro.add(lblMostrar);
		panelDerechaFiltro.add(cbxTipo);
		panelFiltros.add(panelDerechaFiltro, BorderLayout.EAST);

		contentPane.add(panelFiltros, BorderLayout.NORTH);

		// --- TABLA CENTRAL ---
		String[] headers = {"Código", "Nombre", "Raza", "Tipo / Edad", "Foto", "Estado Embarazo", "Fecha Parto"};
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
		table.setRowHeight(96);
		table.getTableHeader().setReorderingAllowed(false);
		table.getColumnModel().getColumn(0).setPreferredWidth(65);
		table.getColumnModel().getColumn(1).setPreferredWidth(140);
		table.getColumnModel().getColumn(2).setPreferredWidth(100);
		table.getColumnModel().getColumn(3).setPreferredWidth(160);
		table.getColumnModel().getColumn(4).setPreferredWidth(100);
		table.getColumnModel().getColumn(5).setPreferredWidth(175);
		table.getColumnModel().getColumn(6).setPreferredWidth(100);
		EstilosUI.aplicarRenderizadorEstadoEmbarazo(table, 5);

		table.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				actualizarSeleccion();
			}
		});

		JScrollPane scrollPane = new JScrollPane(table);
		contentPane.add(scrollPane, BorderLayout.CENTER);

		// --- BARRA INFERIOR ---
		JPanel panelInferior = new JPanel(new BorderLayout());
		lblContador = new JLabel(" ");
		lblContador.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
		panelInferior.add(lblContador, BorderLayout.WEST);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

		JButton btnNuevo = EstilosUI.crearBotonPrimario("+ Nuevo");
		btnNuevo.addActionListener(e -> {
			AgregarBovino nuevo = new AgregarBovino();
			nuevo.setModal(true);
			nuevo.setVisible(true);
			limpiarSeleccion();
			loadBovinos(txtBusqueda.getText());
		});
		panelBotones.add(btnNuevo);

		btnModificar = EstilosUI.crearBotonSecundario("Modificar");
		btnModificar.setEnabled(false);
		btnModificar.addActionListener(e -> {
			if (selected != null) {
				AgregarBovino updBovino = new AgregarBovino(selected);
				updBovino.setModal(true);
				updBovino.setVisible(true);
				limpiarSeleccion();
				loadBovinos(txtBusqueda.getText());
			}
		});
		panelBotones.add(btnModificar);

		btnMedicamentos = EstilosUI.crearBotonSecundario("Ver Medicamentos");
		btnMedicamentos.setEnabled(false);
		btnMedicamentos.addActionListener(e -> {
			if (selected != null) {
				VerMedicamentosBovino ventanaMed = new VerMedicamentosBovino(selected);
				ventanaMed.setModal(true);
				ventanaMed.setVisible(true);
			}
		});
		panelBotones.add(btnMedicamentos);

		btnEliminar = EstilosUI.crearBotonPeligro("Eliminar");
		btnEliminar.setEnabled(false);
		btnEliminar.addActionListener(e -> {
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
		});
		panelBotones.add(btnEliminar);

		JButton btnCerrar = EstilosUI.crearBotonSecundario("Cerrar");
		btnCerrar.addActionListener(e -> dispose());
		panelBotones.add(btnCerrar);

		panelInferior.add(panelBotones, BorderLayout.EAST);
		contentPane.add(panelInferior, BorderLayout.SOUTH);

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
				btnEliminar.setEnabled(habilitado);
				btnModificar.setEnabled(habilitado);
				btnMedicamentos.setEnabled(habilitado);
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
		boolean porRaza = bovino.getRaza() != null && bovino.getRaza().toLowerCase().contains(filtro);
		return porNombre || porId || porRaza;
	}

	private void loadBovinos(String busqueda) {
		model.setRowCount(0);
		String tipo = (String) cbxTipo.getSelectedItem();
		if (tipo == null) {
			return;
		}
		boolean todos = tipo.equalsIgnoreCase("Todos");

		if (todos || tipo.equalsIgnoreCase("Vacas")) {
			for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
				if (!coincideBusqueda(vaca, busqueda)) continue;
				Object[] row = new Object[model.getColumnCount()];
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
					row[5] = "No embarazada";
					row[6] = "N/A";
				}
				model.addRow(row);
			}
		}

		if (todos || tipo.equalsIgnoreCase("Toros")) {
			for (Toro toro : GestionFinca.getInstancia().getLosToros()) {
				if (!coincideBusqueda(toro, busqueda)) continue;
				Object[] row = new Object[model.getColumnCount()];
				row[0] = toro.getId();
				row[1] = toro.getNombre();
				row[2] = toro.getRaza();
				row[3] = "Toro";
				row[4] = buscarImagen(toro);
				row[5] = "N/A";
				row[6] = "N/A";
				model.addRow(row);
			}
		}

		if (todos || tipo.equalsIgnoreCase("Becerritos")) {
			for (Becerrito becerro : GestionFinca.getInstancia().getLosBecerritos()) {
				if (!coincideBusqueda(becerro, busqueda)) continue;
				Object[] row = new Object[model.getColumnCount()];
				row[0] = becerro.getId();
				row[1] = becerro.getNombre();
				row[2] = becerro.getRaza();

				if (becerro.getFechaNac() != null) {
					long mesesEdad = ChronoUnit.MONTHS.between(becerro.getFechaNac(), LocalDate.now());
					if (mesesEdad >= 24) {
						row[3] = "Becerrito (" + mesesEdad + " m - Adulto)";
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

		int total = model.getRowCount();
		if (lblContador != null) {
			lblContador.setText(total + (total == 1 ? " animal encontrado" : " animales encontrados"));
		}
	}

	private ImageIcon buscarImagen(Bovino bovino) {
		Path ruta = ConfiguracionApp.resolverRutaImagen(bovino);
		return EstilosUI.escalarImagenProporcional(ruta, 88, 88);
	}
}
