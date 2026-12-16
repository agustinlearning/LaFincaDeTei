package visual;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import logica.Embarazo;
import logica.GestionFinca;
import logica.Vaca;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private DefaultTableModel modeloAlertas;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		Path carpetaDestino = Paths.get("src", "images");
		if (!Files.exists(carpetaDestino)) {
			try {
				Files.createDirectories(carpetaDestino);
				System.out.println("Entorno preparado: Carpeta src/images creada automáticamente.");
			} catch (IOException e) {
				System.err.println("Error al crear la carpeta: " + e.getMessage());
			}
		}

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
		setTitle("La Finca de Tei - Gestión de Bovinos");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 834, 529);
		setLocationRelativeTo(null);

		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		JMenu menuBovinos = new JMenu("Bovinos");
		menuBovinos.setHorizontalAlignment(SwingConstants.LEFT);
		menuBar.add(menuBovinos);

		JMenuItem mntmAgregarBovino = new JMenuItem("Agregar");
		mntmAgregarBovino.setHorizontalAlignment(SwingConstants.LEFT);
		mntmAgregarBovino.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				AgregarBovino agregarBovino = new AgregarBovino();
				agregarBovino.setModal(true);
				agregarBovino.setVisible(true);
				cargarAlertas();
			}
		});
		menuBovinos.add(mntmAgregarBovino);

		JMenuItem mntmListarBovinos = new JMenuItem("Listar");
		mntmListarBovinos.setHorizontalAlignment(SwingConstants.LEFT);
		mntmListarBovinos.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ListarBovinos listarVaca = new ListarBovinos();
				listarVaca.setModal(true);
				listarVaca.setVisible(true);
				cargarAlertas();
			}
		});
		menuBovinos.add(mntmListarBovinos);

		JMenu menuEmbarazos = new JMenu("Embarazos");
		menuBar.add(menuEmbarazos);

		JMenuItem mntmAgregarEmbarazo = new JMenuItem("Agregar Embarazo");
		mntmAgregarEmbarazo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegistrarEmbarazo ventanaEmbarazo = new RegistrarEmbarazo();
				ventanaEmbarazo.setModal(true);
				ventanaEmbarazo.setVisible(true);
				cargarAlertas();
			}
		});
		menuEmbarazos.add(mntmAgregarEmbarazo);

		JMenuItem mntmRegistrarParto = new JMenuItem("Registrar Parto");
		mntmRegistrarParto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				FinalizarParto ventanaParto = new FinalizarParto();
				ventanaParto.setModal(true);
				ventanaParto.setVisible(true);
				cargarAlertas();
			}
		});
		menuEmbarazos.add(mntmRegistrarParto);

		JMenu menuMedicamentos = new JMenu("Medicamentos");
		menuBar.add(menuMedicamentos);

		JMenuItem mntmAgregarMed = new JMenuItem("Agregar al Catálogo");
		mntmAgregarMed.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				AgregarMedicamento ventana = new AgregarMedicamento();
				ventana.setModal(true);
				ventana.setVisible(true);
			}
		});
		menuMedicamentos.add(mntmAgregarMed);

		JMenuItem mntmListarMed = new JMenuItem("Listar / Administrar Catálogo");
		mntmListarMed.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListarMedicamentos ventanaCatalogo = new ListarMedicamentos();
				ventanaCatalogo.setModal(true);
				ventanaCatalogo.setVisible(true);
			}
		});
		menuMedicamentos.add(mntmListarMed);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		modeloAlertas = new DefaultTableModel(new String[] {"Código", "Vaca", "Días de Gestación", "Parto Esperado", "Estado / Acción Requerida"}, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		JPanel panelAlertas = new JPanel(new BorderLayout());
		panelAlertas.setBorder(new TitledBorder(null, "Alertas de Gestación (Secado, Pre-Parto y Peligro)", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panelAlertas, BorderLayout.CENTER);

		JTable table = new JTable(modeloAlertas);
		table.setRowHeight(26);
		JScrollPane scrollPane = new JScrollPane(table);
		panelAlertas.add(scrollPane, BorderLayout.CENTER);

		cargarAlertas();
	}

	private void cargarAlertas() {
		if (modeloAlertas == null) {
			return;
		}
		modeloAlertas.setRowCount(0);
		for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
			Embarazo ultimo = vaca.getUltimoEmbarazo();
			if (ultimo != null && ultimo.requiereAlerta()) {
				long dias = ChronoUnit.DAYS.between(ultimo.getFechaEmbarazo(), LocalDate.now());
				LocalDate partoEsperado = ultimo.getFechaPartoEsperada();
				modeloAlertas.addRow(new Object[] {
					vaca.getId(),
					vaca.getNombre(),
					dias,
					(partoEsperado != null) ? partoEsperado.toString() : "N/A",
					ultimo.obtenerEstadoEmbarazo()
				});
			}
		}
	}
}
