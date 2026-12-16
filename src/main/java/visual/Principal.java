package visual;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logica.ConfiguracionApp;
import logica.Embarazo;
import logica.GestionFinca;
import logica.GestorBaseDatos;
import logica.Vaca;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private DefaultTableModel modeloAlertas;
	private JTable tablaAlertas;
	private JLabel lblTotalVacas;
	private JLabel lblTotalToros;
	private JLabel lblTotalBecerritos;
	private JLabel lblEmbarazosActivos;
	private JLabel lblEstadoInferior;
	private JButton btnTema;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EstilosUI.aplicarTemaInicial();

		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					GestionFinca.getInstancia();
					Principal frame = new Principal();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Principal() {
		setTitle("La Finca de Tei - Gestión Ganadera");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(880, 560));
		setSize(980, 620);
		setLocationRelativeTo(null);

		construirMenu();

		contentPane = new JPanel(new BorderLayout(0, 14));
		contentPane.setBorder(new EmptyBorder(16, 20, 14, 20));
		setContentPane(contentPane);

		// --- ZONA SUPERIOR: Cabecera + Tarjetas KPI + Acciones Rápidas ---
		JPanel panelSuperior = new JPanel();
		panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));

		// Cabecera
		JPanel panelHeader = new JPanel(new BorderLayout());
		JPanel panelTitulos = new JPanel();
		panelTitulos.setLayout(new BoxLayout(panelTitulos, BoxLayout.Y_AXIS));
		JLabel lblTitulo = new JLabel("La Finca de Tei");
		lblTitulo.setFont(EstilosUI.fuenteTitulo());
		JLabel lblSubtitulo = new JLabel("Panel de control de ganado, gestación y salud");
		lblSubtitulo.setFont(EstilosUI.fuenteSubtitulo());
		panelTitulos.add(lblTitulo);
		panelTitulos.add(Box.createVerticalStrut(2));
		panelTitulos.add(lblSubtitulo);

		btnTema = EstilosUI.crearBotonSecundario(textoBotonTema());
		btnTema.addActionListener(e -> {
			EstilosUI.alternarTema();
			btnTema.setText(textoBotonTema());
			if (tablaAlertas != null) {
				tablaAlertas.repaint();
			}
		});
		JPanel panelDerechaHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
		panelDerechaHeader.add(btnTema);

		panelHeader.add(panelTitulos, BorderLayout.WEST);
		panelHeader.add(panelDerechaHeader, BorderLayout.EAST);
		panelSuperior.add(panelHeader);
		panelSuperior.add(Box.createVerticalStrut(14));

		// Tarjetas KPI
		lblTotalVacas = new JLabel("0");
		lblTotalToros = new JLabel("0");
		lblTotalBecerritos = new JLabel("0");
		lblEmbarazosActivos = new JLabel("0");

		JPanel panelKPIs = new JPanel(new GridLayout(1, 4, 14, 0));
		panelKPIs.add(EstilosUI.crearTarjetaKPI("VACAS", lblTotalVacas, EstilosUI.VERDE_ACENTO));
		panelKPIs.add(EstilosUI.crearTarjetaKPI("TOROS", lblTotalToros, EstilosUI.AZUL_ACENTO));
		panelKPIs.add(EstilosUI.crearTarjetaKPI("BECERRITOS", lblTotalBecerritos, EstilosUI.MORADO_ACENTO));
		panelKPIs.add(EstilosUI.crearTarjetaKPI("EMBARAZOS ACTIVOS", lblEmbarazosActivos, EstilosUI.NARANJA_ACENTO));
		panelSuperior.add(panelKPIs);
		panelSuperior.add(Box.createVerticalStrut(14));

		// Barra de acciones rápidas
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		JButton btnNuevoBovino = EstilosUI.crearBotonPrimario("+ Registrar Bovino");
		btnNuevoBovino.addActionListener(e -> abrirAgregarBovino());

		JButton btnVerBovinos = EstilosUI.crearBotonSecundario("Ver Bovinos");
		btnVerBovinos.addActionListener(e -> abrirListarBovinos());

		JButton btnNuevoEmbarazo = EstilosUI.crearBotonSecundario("Registrar Embarazo");
		btnNuevoEmbarazo.addActionListener(e -> abrirRegistrarEmbarazo());

		JButton btnRegistrarParto = EstilosUI.crearBotonSecundario("Registrar Parto");
		btnRegistrarParto.addActionListener(e -> abrirFinalizarParto());

		JButton btnMedicamentos = EstilosUI.crearBotonSecundario("Medicamentos");
		btnMedicamentos.addActionListener(e -> abrirListarMedicamentos());

		JButton btnBackup = EstilosUI.crearBotonSecundario("Copia de Seguridad");
		btnBackup.addActionListener(e -> ejecutarCopiaSeguridad());

		panelAcciones.add(btnNuevoBovino);
		panelAcciones.add(btnVerBovinos);
		panelAcciones.add(btnNuevoEmbarazo);
		panelAcciones.add(btnRegistrarParto);
		panelAcciones.add(btnMedicamentos);
		panelAcciones.add(btnBackup);

		panelSuperior.add(panelAcciones);
		contentPane.add(panelSuperior, BorderLayout.NORTH);

		// --- ZONA CENTRAL: Tabla de Alertas ---
		JPanel panelAlertas = new JPanel(new BorderLayout(0, 8));
		JLabel lblSeccionAlertas = new JLabel("Alertas de Gestación (Secado, Pre-Parto y Peligro)");
		lblSeccionAlertas.setFont(EstilosUI.fuenteSeccion());
		panelAlertas.add(lblSeccionAlertas, BorderLayout.NORTH);

		modeloAlertas = new DefaultTableModel(
				new String[] {"Código", "Vaca", "Días de Gestación", "Parto Esperado", "Estado / Acción Requerida"}, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tablaAlertas = new JTable(modeloAlertas);
		tablaAlertas.setRowHeight(32);
		tablaAlertas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaAlertas.getTableHeader().setReorderingAllowed(false);
		tablaAlertas.getColumnModel().getColumn(0).setPreferredWidth(80);
		tablaAlertas.getColumnModel().getColumn(1).setPreferredWidth(180);
		tablaAlertas.getColumnModel().getColumn(2).setPreferredWidth(140);
		tablaAlertas.getColumnModel().getColumn(3).setPreferredWidth(140);
		tablaAlertas.getColumnModel().getColumn(4).setPreferredWidth(260);
		EstilosUI.aplicarRenderizadorEstadoEmbarazo(tablaAlertas, 4);

		JScrollPane scrollPane = new JScrollPane(tablaAlertas);
		panelAlertas.add(scrollPane, BorderLayout.CENTER);
		contentPane.add(panelAlertas, BorderLayout.CENTER);

		// --- ZONA INFERIOR: Barra de estado ---
		lblEstadoInferior = new JLabel(" ");
		lblEstadoInferior.setFont(EstilosUI.fuenteSubtitulo());
		lblEstadoInferior.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
		contentPane.add(lblEstadoInferior, BorderLayout.SOUTH);

		refrescarDashboard();
	}

	private void construirMenu() {
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		JMenu menuBovinos = new JMenu("Bovinos");
		menuBovinos.setHorizontalAlignment(SwingConstants.LEFT);
		menuBar.add(menuBovinos);

		JMenuItem mntmAgregarBovino = new JMenuItem("Registrar Bovino");
		mntmAgregarBovino.addActionListener(e -> abrirAgregarBovino());
		menuBovinos.add(mntmAgregarBovino);

		JMenuItem mntmListarBovinos = new JMenuItem("Listar Bovinos");
		mntmListarBovinos.addActionListener(e -> abrirListarBovinos());
		menuBovinos.add(mntmListarBovinos);

		JMenu menuEmbarazos = new JMenu("Embarazos");
		menuBar.add(menuEmbarazos);

		JMenuItem mntmAgregarEmbarazo = new JMenuItem("Registrar Embarazo");
		mntmAgregarEmbarazo.addActionListener(e -> abrirRegistrarEmbarazo());
		menuEmbarazos.add(mntmAgregarEmbarazo);

		JMenuItem mntmRegistrarParto = new JMenuItem("Registrar Parto");
		mntmRegistrarParto.addActionListener(e -> abrirFinalizarParto());
		menuEmbarazos.add(mntmRegistrarParto);

		JMenu menuMedicamentos = new JMenu("Medicamentos");
		menuBar.add(menuMedicamentos);

		JMenuItem mntmAgregarMed = new JMenuItem("Agregar al Catálogo");
		mntmAgregarMed.addActionListener(e -> abrirAgregarMedicamento());
		menuMedicamentos.add(mntmAgregarMed);

		JMenuItem mntmListarMed = new JMenuItem("Administrar Catálogo");
		mntmListarMed.addActionListener(e -> abrirListarMedicamentos());
		menuMedicamentos.add(mntmListarMed);

		JMenu menuHerramientas = new JMenu("Herramientas");
		menuBar.add(menuHerramientas);

		JMenuItem mntmBackup = new JMenuItem("Crear Copia de Seguridad");
		mntmBackup.addActionListener(e -> ejecutarCopiaSeguridad());
		menuHerramientas.add(mntmBackup);

		JMenuItem mntmTema = new JMenuItem("Alternar Modo Claro / Oscuro");
		mntmTema.addActionListener(e -> {
			EstilosUI.alternarTema();
			if (btnTema != null) {
				btnTema.setText(textoBotonTema());
			}
			if (tablaAlertas != null) {
				tablaAlertas.repaint();
			}
		});
		menuHerramientas.add(mntmTema);
	}

	private String textoBotonTema() {
		return EstilosUI.isModoOscuro() ? "Modo Claro" : "Modo Oscuro";
	}

	private void abrirAgregarBovino() {
		AgregarBovino ventana = new AgregarBovino();
		ventana.setModal(true);
		ventana.setVisible(true);
		refrescarDashboard();
	}

	private void abrirListarBovinos() {
		ListarBovinos ventana = new ListarBovinos();
		ventana.setModal(true);
		ventana.setVisible(true);
		refrescarDashboard();
	}

	private void abrirRegistrarEmbarazo() {
		RegistrarEmbarazo ventana = new RegistrarEmbarazo();
		ventana.setModal(true);
		ventana.setVisible(true);
		refrescarDashboard();
	}

	private void abrirFinalizarParto() {
		FinalizarParto ventana = new FinalizarParto();
		ventana.setModal(true);
		ventana.setVisible(true);
		refrescarDashboard();
	}

	private void abrirAgregarMedicamento() {
		AgregarMedicamento ventana = new AgregarMedicamento();
		ventana.setModal(true);
		ventana.setVisible(true);
	}

	private void abrirListarMedicamentos() {
		ListarMedicamentos ventana = new ListarMedicamentos();
		ventana.setModal(true);
		ventana.setVisible(true);
	}

	private void ejecutarCopiaSeguridad() {
		try {
			Path destino = GestorBaseDatos.crearCopiaSeguridad();
			JOptionPane.showMessageDialog(
					this,
					"Copia de seguridad guardada correctamente en:\n" + destino.toAbsolutePath(),
					"Copia de Seguridad",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(
					this,
					"No se pudo crear la copia de seguridad:\n" + ex.getMessage(),
					"Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void refrescarDashboard() {
		GestionFinca finca = GestionFinca.getInstancia();

		int vacas = finca.getLasVacas().size();
		int toros = finca.getLosToros().size();
		int becerritos = finca.getLosBecerritos().size();
		int embarazosActivos = 0;
		int alertas = 0;

		if (modeloAlertas != null) {
			modeloAlertas.setRowCount(0);
		}

		for (Vaca vaca : finca.getLasVacas()) {
			Embarazo ultimo = vaca.getUltimoEmbarazo();
			if (ultimo != null && !Boolean.TRUE.equals(ultimo.getFinalizado())) {
				embarazosActivos++;
				if (ultimo.requiereAlerta()) {
					alertas++;
					long dias = ChronoUnit.DAYS.between(ultimo.getFechaEmbarazo(), LocalDate.now());
					LocalDate partoEsperado = ultimo.getFechaPartoEsperada();
					modeloAlertas.addRow(new Object[] {
						vaca.getId(),
						vaca.getNombre(),
						dias + " días",
						(partoEsperado != null) ? partoEsperado.toString() : "N/A",
						ultimo.obtenerEstadoEmbarazo()
					});
				}
			}
		}

		lblTotalVacas.setText(String.valueOf(vacas));
		lblTotalToros.setText(String.valueOf(toros));
		lblTotalBecerritos.setText(String.valueOf(becerritos));
		lblEmbarazosActivos.setText(String.valueOf(embarazosActivos));

		String resumenAlertas = (alertas == 0)
				? "Sin alertas pendientes hoy."
				: alertas + (alertas == 1 ? " vaca requiere atención." : " vacas requieren atención.");
		lblEstadoInferior.setText(resumenAlertas + "   |   Datos en: " + ConfiguracionApp.getDirectorioBase());
	}
}
