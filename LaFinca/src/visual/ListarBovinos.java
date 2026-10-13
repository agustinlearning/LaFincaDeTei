package visual;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import logica.Vaca;
import logica.Becerrito;
import logica.Bovino;
import logica.Embarazo;
import logica.GestionFinca;
import logica.Toro;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JTextPane;
import javax.swing.BoxLayout;

public class ListarBovinos extends JDialog {
	
	/**
	 * 
	 */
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
	//private JLabel lblContenedorImagen;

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
		
		String[] headers = {"Código", "Nombre","Raza","Tipo","Foto","Embarazada","Fecha Parto"};
		model = new DefaultTableModel() {
		    @Override
		    public Class<?> getColumnClass(int column) {
		        if (column == 4) {
		            return ImageIcon.class;
		        }
		        return Object.class;
		    }
		};

		model.setColumnIdentifiers(headers);
		table = new JTable(model);

		table.setRowHeight(110);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = table.getSelectedRow();
                if(index >= 0) {
                    Object valorCelda = table.getValueAt(index, 0);
                    
                    if (valorCelda != null) {
                        String idSeleccionado = valorCelda.toString();
                        selected = GestionFinca.getInstancia().buscarBovinoPorId(idSeleccionado);

                        if (selected != null) {
                            if (btnEliminar != null) btnEliminar.setEnabled(true);
                            if (btnModificar != null) btnModificar.setEnabled(true);
                            if (btnMedicamentos != null) btnMedicamentos.setEnabled(true);
                        } else {
                            if (btnEliminar != null) btnEliminar.setEnabled(false);
                            if (btnModificar != null) btnModificar.setEnabled(false);
                            if (btnMedicamentos != null) btnMedicamentos.setEnabled(false);
                        }
                    }
                }
            }
        });
        table.setModel(model);
        scrollPane.setViewportView(table);
		
		JPanel panel = new JPanel();
		panel.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panel, BorderLayout.SOUTH);
		panel.setLayout(new FlowLayout(FlowLayout.RIGHT));
		
		btnModificar = new JButton("Modificar");
        btnModificar.setEnabled(false);
        btnModificar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(selected != null) {
                    AgregarBovino updBovino = new AgregarBovino();
                    updBovino.cargarDatosParaEdicion(selected); 
                    updBovino.setModal(true);
                    updBovino.setVisible(true);
                    btnModificar.setEnabled(false);
                    btnEliminar.setEnabled(false);
                    loadBovinos(""); 
                }
            }
        });
		btnModificar.setActionCommand("OK");
		panel.add(btnModificar);
		
		btnEliminar = new JButton("Eliminar");
		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if(selected!=null)
				{
					int select = JOptionPane.showConfirmDialog(null, "¿Estás seguro que deseas eliminar el bovino: " + selected.getNombre() + "?", "Eliminar Bovino", JOptionPane.WARNING_MESSAGE);
					if(select == JOptionPane.OK_OPTION) {
					    GestionFinca.getInstancia().eliminarBovino(selected);
					    btnEliminar.setEnabled(false);
					    btnModificar.setEnabled(false);
					    btnMedicamentos.setEnabled(false);
					    selected = null;
					    loadBovinos("");
					}
				}
			}
		});
		btnEliminar.setEnabled(false);
		btnEliminar.setActionCommand("OK");
		panel.add(btnEliminar);
		
		JButton button_1 = new JButton("Cancelar");
		button_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		button_1.setActionCommand("Cancel");
		panel.add(button_1);
		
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
            public void actionPerformed(ActionEvent e) {
                if(selected != null) {
                    int select = JOptionPane.showConfirmDialog(null, "¿Estás seguro que deseas eliminar el animal: " + selected.getNombre() + "?", "Eliminar Bovino", JOptionPane.WARNING_MESSAGE);
                    if(select == JOptionPane.OK_OPTION) {

                        GestionFinca.getInstancia().eliminarBovino(selected);
                        
                        btnEliminar.setEnabled(false);
                        btnModificar.setEnabled(false);
                        btnMedicamentos.setEnabled(false);
                        loadBovinos("");
                    }
                }
            }
        });
        btnEliminar.setEnabled(false);
        btnEliminar.setActionCommand("OK");
        panel.add(btnEliminar);
		
		JPanel panel_1 = new JPanel();
		panel_1.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panel_1, BorderLayout.NORTH);
		
		cbxTipo = new JComboBox<String>();
		cbxTipo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				selected = null;
				btnEliminar.setEnabled(false);
				btnModificar.setEnabled(false);
				btnMedicamentos.setEnabled(false);
				loadBovinos("");
			}
		});
		panel_1.setLayout(new BoxLayout(panel_1, BoxLayout.X_AXIS));
		
		txtBusqueda = new JTextPane();
		panel_1.add(txtBusqueda);
		
		JButton btnBuscar = new JButton("Buscar");
		btnBuscar.setSelectedIcon(new ImageIcon(ListarBovinos.class.getResource("/recursos/Lupa.png")));
		btnBuscar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				loadBovinos(txtBusqueda.getText());
			}
		});
		btnBuscar.setIcon(new ImageIcon(ListarBovinos.class.getResource("/recursos/Lupa.png")));
		panel_1.add(btnBuscar);
		cbxTipo.setModel(new DefaultComboBoxModel<String>(new String[] {"Vacas", "Toros", "Becerritos"}));
		cbxTipo.setSelectedIndex(0);
		panel_1.add(cbxTipo);
		
		
		loadBovinos("");
	}

	private void loadBovinos(String busqueda) {
	    model.setRowCount(0);
	    row = new Object[model.getColumnCount()];
	    String tipo = (String) cbxTipo.getSelectedItem();
	    if(tipo.equalsIgnoreCase("vacas")){
	    	for(Vaca vaca : GestionFinca.getInstancia().getLasVacas()) {
	    		row[0] = vaca.getId();
	            row[1] = vaca.getNombre();
	            row[2] = vaca.getRaza();
	            row[3] = "Vaca";
	            row[4] = buscarImagen("img_" + vaca.getId());
	            if(vaca.getUltimoEmbarazo() != null) {
	                Embarazo ultimo = vaca.getUltimoEmbarazo();
	                
	                if (Boolean.TRUE.equals(ultimo.getFinalizado())) {
	                    row[5] = "No (Último Finalizado)";
	                    row[6] = "N/A";
	                } else {
	                    row[5] = ultimo.obtenerEstadoEmbarazo(); 

	                    LocalDate fechaParto = ultimo.getFechaEmbarazo().plusDays(283);
	                    row[6] = fechaParto.toString();
	                }
	            } else {
	                row[5] = "N/A"; 
	                row[6] = "N/A";
	            }
		        if(busqueda.isEmpty())
		        {
		        	model.addRow(row);
		        }else
		        {
		        	if(vaca.getNombre().contains(busqueda))
		        	{
		        		model.addRow(row);
		        	}
		        }
		        
		        
		    }
	    }
	    if(tipo.equalsIgnoreCase("toros")) {
	    	for(Toro toro : GestionFinca.getInstancia().getLosToros()) {
	    		row[0] = toro.getId();
		        row[1] = toro.getNombre();
		        row[2] = toro.getRaza();
		        row[3] = "Toro";
		        row[4] = buscarImagen("img_" + toro.getId());
		        row[5] = "N/A"; 
		        row[6] = "N/A";
		        
		        if(busqueda.isEmpty())
		        {
		        	model.addRow(row);
		        }else
		        {
		        	if(toro.getNombre().contains(busqueda))
		        	{
		        		model.addRow(row);
		        	}
		        }
		    }
	    }
	    
	    if(tipo.equalsIgnoreCase("Becerritos")) {
            for(logica.Becerrito becerro: GestionFinca.getInstancia().getLosBecerritos()) {
                row[0] = becerro.getId();
                row[1] = becerro.getNombre();
                row[2] = becerro.getRaza();
                
                long mesesEdad = java.time.temporal.ChronoUnit.MONTHS.between(becerro.getFechaNac(), java.time.LocalDate.now());
                if (mesesEdad >= 24) {
                    row[3] = "Becerrito (¡" + mesesEdad + " meses! Listo para adulto)";
                } else {
                    row[3] = "Becerrito (" + mesesEdad + " meses)";
                }
                row[4] = buscarImagen("img_" + becerro.getId());
                row[5] = "N/A"; 
                row[6] = "N/A";
                
                if(busqueda.isEmpty()) {
                    model.addRow(row);
                } else {
                    if(becerro.getNombre().contains(busqueda)) {
                        model.addRow(row);
                    }
                }
            }
        }
	}
	
	private ImageIcon buscarImagen(String nombre) {
		Path rutaDirectorio = Paths.get("src/images");
	    Optional<Path> resultado1 = buscarArchivo(rutaDirectorio, nombre + ".jpg");
	    Optional<Path> resultado2 = buscarArchivo(rutaDirectorio, nombre + ".png");
	    
	    if(resultado1.isPresent()) {
	        ImageIcon imagenIcono = new ImageIcon(resultado1.get().toAbsolutePath().toString());
	        java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(100, 100, java.awt.Image.SCALE_SMOOTH);
	        return new ImageIcon(imagenEscalada);
	    }
	    
	    if(resultado2.isPresent()) {
	        ImageIcon imagenIcono = new ImageIcon(resultado2.get().toAbsolutePath().toString());
	        java.awt.Image imagenEscalada = imagenIcono.getImage().getScaledInstance(100, 100, java.awt.Image.SCALE_SMOOTH);
	        return new ImageIcon(imagenEscalada);
	    }
	    return null; 
	}
	
	private static Optional<Path> buscarArchivo(Path directorioBase, String nombreBuscado) {
        try (Stream<Path> paths = Files.find(directorioBase, Integer.MAX_VALUE,
                (path, attrs) -> attrs.isRegularFile() && path.getFileName().toString().equals(nombreBuscado))) {
            return paths.findFirst();
        } catch (IOException e) {
            System.err.println("Error al buscar el archivo: " + e.getMessage());
        }
        return Optional.empty();
    }
	
}
