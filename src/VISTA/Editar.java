
package VISTA;

import MODELO.Gestor_vehiculoDAO;  
import MODELO.Vehiculo;             
import javax.swing.JOptionPane;     
import java.awt.*;                 
import java.awt.event.*;            
import javax.swing.*;               

public class Editar extends javax.swing.JFrame {

 
    private Gestor_vehiculoDAO gestorDAO;
   
    private Principal ventanaPrincipal;
    
    
    private Vehiculo vehiculoOriginal;
    
   
    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtAnio;
    private JTextField txtColor;
    private JTextField txtPrecioCompra;
    private JTextField txtPrecioVenta;
    private JTextField txtKilometraje;
    private JTextField txtDescripcion;
    private JTextField txtNotas;
    private Choice choiceEstado;  // Choice es un combo de AWT (antiguo pero funcional)
    private JButton btnGuardar;
    private JButton btnCancelar;
    
   
    public Editar(Principal principal, Vehiculo vehiculo) {
        
        this.ventanaPrincipal = principal;
        this.vehiculoOriginal = vehiculo;
        
     
        this.gestorDAO = new Gestor_vehiculoDAO();
        
       
        initComponents();       
        cargarDatosVehiculo();  
        configurarEventos();    
    }
    
    
    private void initComponents() {
        
        setTitle("Editar Vehículo - " + vehiculoOriginal.getPlaca());
        
       
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        setSize(500, 600);           
        setLocationRelativeTo(null);  
        setResizable(false);         
        
       
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout(10, 10));  
        panelPrincipal.setBackground(new Color(0,102,102));  
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));  
        
  
        JLabel titulo = new JLabel("EDITAR VEHÍCULO");
        titulo.setFont(new Font("Arial Black", Font.BOLD, 20));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        panelPrincipal.add(titulo, BorderLayout.NORTH);  
        
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new GridLayout(11, 2, 10, 10));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panelFormulario.add(new JLabel("Placa:"));
        txtPlaca = new JTextField();
        panelFormulario.add(txtPlaca);
        
        panelFormulario.add(new JLabel("Marca:"));
        txtMarca = new JTextField();
        panelFormulario.add(txtMarca);
        
        panelFormulario.add(new JLabel("Modelo:"));
        txtModelo = new JTextField();
        panelFormulario.add(txtModelo);
        
        panelFormulario.add(new JLabel("Año:"));
        txtAnio = new JTextField();
        panelFormulario.add(txtAnio);
        
        panelFormulario.add(new JLabel("Color:"));
        txtColor = new JTextField();
        panelFormulario.add(txtColor);
        
        panelFormulario.add(new JLabel("Precio Compra:"));
        txtPrecioCompra = new JTextField();
        panelFormulario.add(txtPrecioCompra);
        
        panelFormulario.add(new JLabel("Precio Venta:"));
        txtPrecioVenta = new JTextField();
        panelFormulario.add(txtPrecioVenta);
        
        panelFormulario.add(new JLabel("Kilometraje:"));
        txtKilometraje = new JTextField();
        panelFormulario.add(txtKilometraje);
        
        panelFormulario.add(new JLabel("Estado:"));
        choiceEstado = new Choice();
        choiceEstado.add("Disponible");
        choiceEstado.add("Reservado");
        choiceEstado.add("En Reparación");
        choiceEstado.add("Nuevo");
        choiceEstado.add("Usado");
        choiceEstado.add("Vendido");
        panelFormulario.add(choiceEstado);
        
        panelFormulario.add(new JLabel("Descripción:"));
        txtDescripcion = new JTextField();
        panelFormulario.add(txtDescripcion);
        
        panelFormulario.add(new JLabel("Notas:"));
        txtNotas = new JTextField();
        panelFormulario.add(txtNotas);
        
        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);
        
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panelBotones.setBackground(new Color(0,102,102));
        
        btnGuardar = new JButton("GUARDAR CAMBIOS");
        btnGuardar.setBackground(new Color(102,102,102));
        btnGuardar.setPreferredSize(new Dimension(150, 30));
        
        btnCancelar = new JButton("CANCELAR");
        btnCancelar.setBackground(new Color(102,102,102));
        btnCancelar.setPreferredSize(new Dimension(150, 30));
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        
        add(panelPrincipal);
    }
    
   
    private void cargarDatosVehiculo() {
        txtPlaca.setText(vehiculoOriginal.getPlaca());
        txtMarca.setText(vehiculoOriginal.getMarca());
        txtModelo.setText(vehiculoOriginal.getModelo());
        txtAnio.setText(String.valueOf(vehiculoOriginal.getAnio()));
        txtColor.setText(vehiculoOriginal.getColor());
        txtPrecioCompra.setText(String.valueOf(vehiculoOriginal.getPrecioCompra()));
        txtPrecioVenta.setText(String.valueOf(vehiculoOriginal.getPrecioVenta()));
        txtKilometraje.setText(String.valueOf(vehiculoOriginal.getKilometraje()));
        choiceEstado.select(vehiculoOriginal.getEstado());
        txtDescripcion.setText(vehiculoOriginal.getDescripcion());
        txtNotas.setText(vehiculoOriginal.getNotas());
    }
    
  
    private void configurarEventos() {
        btnGuardar.addActionListener(evt -> guardarCambios());
        btnCancelar.addActionListener(evt -> cancelar());
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancelar();
            }
        });
    }
    
  
    private void guardarCambios() {
        try {
            if (!validarCampos()) {
                return;
            }
           
            Vehiculo vehiculoActualizado = new Vehiculo();
            vehiculoActualizado.setId(vehiculoOriginal.getId()); // Mantener ID
            vehiculoActualizado.setPlaca(txtPlaca.getText().trim().toUpperCase());
            vehiculoActualizado.setMarca(txtMarca.getText().trim());
            vehiculoActualizado.setModelo(txtModelo.getText().trim());
            vehiculoActualizado.setAnio(Integer.parseInt(txtAnio.getText().trim()));
            vehiculoActualizado.setColor(txtColor.getText().trim());
            vehiculoActualizado.setPrecioCompra(Double.parseDouble(txtPrecioCompra.getText().trim()));
            vehiculoActualizado.setPrecioVenta(Double.parseDouble(txtPrecioVenta.getText().trim()));
            vehiculoActualizado.setKilometraje(Integer.parseInt(txtKilometraje.getText().trim()));
            vehiculoActualizado.setEstado(choiceEstado.getSelectedItem());
            vehiculoActualizado.setDescripcion(txtDescripcion.getText().trim());
            vehiculoActualizado.setNotas(txtNotas.getText().trim());
           
            vehiculoActualizado.setFechaIngreso(vehiculoOriginal.getFechaIngreso());
            vehiculoActualizado.setFechaVenta(vehiculoOriginal.getFechaVenta());
            vehiculoActualizado.setDestacado(vehiculoOriginal.isDestacado());
            vehiculoActualizado.setPromocion(vehiculoOriginal.isPromocion());
            
            if (gestorDAO.actualizar(vehiculoActualizado)) {
                JOptionPane.showMessageDialog(this, 
                    "✓ Vehículo actualizado exitosamente\n\n" +
                    "Placa: " + vehiculoActualizado.getPlaca() + "\n" +
                    "Marca: " + vehiculoActualizado.getMarca() + " " + vehiculoActualizado.getModelo(), 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                
      
                if (ventanaPrincipal != null) {
                    ventanaPrincipal.recargarTabla();
                    ventanaPrincipal.setEnabled(true);
                }
                
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "✗ Error al actualizar el vehículo\n\nVerifique que la placa no esté duplicada.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "✗ Error en los datos numéricos\n\n" +
                "Verifique que:\n" +
                "- El año sea un número válido\n" +
                "- Los precios sean números válidos\n" +
                "- El kilometraje sea un número válido", 
                "Error de formato", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "✗ Error inesperado: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
   
    private boolean validarCampos() {
        if (txtPlaca.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La placa es obligatoria", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtPlaca.requestFocus();
            return false;
        }
        
        if (txtMarca.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La marca es obligatoria", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtMarca.requestFocus();
            return false;
        }
        
        if (txtModelo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El modelo es obligatorio", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtModelo.requestFocus();
            return false;
        }
        
        if (txtAnio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El año es obligatorio", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtAnio.requestFocus();
            return false;
        }
        
        if (txtPrecioCompra.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El precio de compra es obligatorio", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtPrecioCompra.requestFocus();
            return false;
        }
        
        if (txtPrecioVenta.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El precio de venta es obligatorio", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtPrecioVenta.requestFocus();
            return false;
        }
        
        if (txtKilometraje.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El kilometraje es obligatorio", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtKilometraje.requestFocus();
            return false;
        }
        
        return true;
    }
    
    
    private void cancelar() {
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que desea cancelar?\n\nLos cambios no guardados se perderán.", 
            "Confirmar cancelación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (ventanaPrincipal != null) {
                ventanaPrincipal.setEnabled(true);
            }
            this.dispose();
        }
    }
}
