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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logica.Embarazo;
import logica.GestionFinca;
import logica.Vaca;

import javax.swing.SwingConstants;
import javax.swing.JTable;

public class Principal extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 
	 */
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		Path carpetaDestino = Paths.get("src/images");
		if (!Files.exists(carpetaDestino)) {
			try {
				Files.createDirectories(carpetaDestino);
				System.out.println("Entorno preparado: Carpeta src/images creada automáticamente.");
			} catch (IOException e) {
				System.out.println("Error al crear la carpeta: " + e.getMessage());
			}
		}

		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Principal frame = new Principal();
					frame.setVisible(true);
					logica.GestionFinca.getInstancia(); 
					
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
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 834, 529);
		setLocationRelativeTo(null);
		
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);
		
		JMenu MenuBovinos = new JMenu("Bovinos");
		MenuBovinos.setHorizontalAlignment(SwingConstants.LEFT);
		menuBar.add(MenuBovinos);
		
		JMenuItem mntmNewMenuItem = new JMenuItem("Agregar");
		mntmNewMenuItem.setHorizontalAlignment(SwingConstants.LEFT);
		mntmNewMenuItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				AgregarBovino agregarBovino = new AgregarBovino();
				agregarBovino.setModal(true);
				agregarBovino.setVisible(true);
			}
		});
		MenuBovinos.add(mntmNewMenuItem);
		
		DefaultTableModel modeloAlertas = new DefaultTableModel();
		modeloAlertas.addColumn("Vaca");
		modeloAlertas.addColumn("Días de Gestación");
		modeloAlertas.addColumn("Acción Requerida");
		
		JMenuItem mntmNewMenuItem_1 = new JMenuItem("Listar");
		mntmNewMenuItem_1.setHorizontalAlignment(SwingConstants.LEFT);
		mntmNewMenuItem_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ListarBovinos listarVaca = new ListarBovinos();
				listarVaca.setModal(true);
				listarVaca.setVisible(true);
			}
		});
		MenuBovinos.add(mntmNewMenuItem_1);
		
		JMenu MenuEmbarazos = new JMenu("Embarazos");
		menuBar.add(MenuEmbarazos);
		
		JMenuItem mntmNewMenuItem_2 = new JMenuItem("Agregar Embarazo");
		mntmNewMenuItem_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegistrarEmbarazo ventanaEmbarazo = new RegistrarEmbarazo();
		        ventanaEmbarazo.setModal(true);
		        ventanaEmbarazo.setVisible(true);
			}
		});
		MenuEmbarazos.add(mntmNewMenuItem_2);
		
		JMenu menuMedicamentos = new JMenu("Medicamentos");
        menuBar.add(menuMedicamentos);
        
        JMenuItem mntmAgregarMed = new JMenuItem("Agregar al Catalogo");
        mntmAgregarMed.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                AgregarMedicamento ventana = new AgregarMedicamento();
                ventana.setModal(true);
                ventana.setVisible(true);
            }
        });
        menuMedicamentos.add(mntmAgregarMed);
        
        JMenuItem mntmListarMed = new JMenuItem("Listar / Administrar Catalogo");
        mntmListarMed.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ListarMedicamentos ventanaCatalogo = new ListarMedicamentos();
                ventanaCatalogo.setModal(true);
                ventanaCatalogo.setVisible(true);
            }
        });
        menuMedicamentos.add(mntmListarMed);
		
		JMenuItem mntmNewMenuItem_3 = new JMenuItem("Registrar Parto");
		mntmNewMenuItem_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				FinalizarParto ventanaParto = new FinalizarParto();
                ventanaParto.setModal(true);
                ventanaParto.setVisible(true);
			}
		});
		MenuEmbarazos.add(mntmNewMenuItem_3);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);
		
		
		
		JPanel panel = new JPanel();
		contentPane.add(panel, BorderLayout.CENTER);
		
		JTable table = new JTable();
		for (Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
		    
		    Embarazo ultimo = vaca.getUltimoEmbarazo();
		    
		    if (ultimo != null && !Boolean.TRUE.equals(ultimo.getFinalizado())) {
		        
		        String alerta = ultimo.obtenerEstadoEmbarazo();
		        
		        if (alerta.contains("PELIGRO") || alerta.contains("ALERTA") || alerta.contains("AVISO")) {
		            long dias = ChronoUnit.DAYS.between(ultimo.getFechaEmbarazo(), LocalDate.now());
		            modeloAlertas.addRow(new Object[]{vaca.getNombre(), dias, alerta});
		        }
		    }
		}
		table.setModel(modeloAlertas);
		panel.add(table);
		
	}

}
