
package VISTA;

import MODELO.Gestor_vehiculoDAO;  
import MODELO.Vehiculo;             
import javax.swing.JOptionPane;     
import javax.swing.table.DefaultTableModel;  
import java.util.List;             
import java.util.Comparator;        

public class Principal extends javax.swing.JFrame {

   
    private Gestor_vehiculoDAO gestorDAO;
    
   
    private DefaultTableModel modeloTabla;
    
    
    private List<Vehiculo> vehiculosActuales;
    
   
    public Principal() {
        initComponents();  
        gestorDAO = new Gestor_vehiculoDAO();
       
        modeloTabla = (DefaultTableModel) jTable1.getModel();
     
        configurarComboOrdenar();
        
        cargarVehiculos();
 
        configurarTabla();
        
        configurarEventos();
    }
    
   
    private void configurarEventos() {
     
        editarbtn.addActionListener(evt -> editarVehiculo());
        
        eliminarbtn.addActionListener(evt -> eliminarVehiculo());

        marcarvendidobtn.addActionListener(evt -> marcarComoVendido());
        
        detallesbtn.addActionListener(evt -> verDetalles());
        
        pdfbtn.addActionListener(evt -> exportarPDF());
          
        buscarbtn.addActionListener(evt -> buscarVehiculos());
        
        limpiarbuscadorbtn.addActionListener(evt -> limpiarBusqueda());
    }
    
   
    private void configurarComboOrdenar() {
       
        comboOrdenar.addItem("Sin ordenar");                    
        comboOrdenar.addItem("Precio: Mayor a Menor");       
        comboOrdenar.addItem("Precio: Menor a Mayor");         
        comboOrdenar.addItem("Año: Más reciente");             
        comboOrdenar.addItem("Año: Más antiguo");              
        comboOrdenar.addItem("Kilometraje: Menor a Mayor");    
        comboOrdenar.addItem("Kilometraje: Mayor a Menor");   
        comboOrdenar.addItem("Marca (A-Z)");                  
        comboOrdenar.addItem("Estado: Disponibles primero");  
        comboOrdenar.addItem("Estado: Vendidos primero");    
        
        comboOrdenar.addActionListener(evt -> ordenarVehiculos());
    }
    
   
    private void ordenarVehiculos() {

        if (vehiculosActuales == null || vehiculosActuales.isEmpty()) {
            return;
        }
        
       
        String criterio = (String) comboOrdenar.getSelectedItem();
        
        switch (criterio) {
            case "Precio: Mayor a Menor":
               
                vehiculosActuales.sort(Comparator.comparingDouble(Vehiculo::getPrecioVenta).reversed());
                break;
                
            case "Precio: Menor a Mayor":
               
                vehiculosActuales.sort(Comparator.comparingDouble(Vehiculo::getPrecioVenta));
                break;
                
            case "Año: Más reciente":
                
                vehiculosActuales.sort(Comparator.comparingInt(Vehiculo::getAnio).reversed());
                break;
                
            case "Año: Más antiguo":
                vehiculosActuales.sort(Comparator.comparingInt(Vehiculo::getAnio));
                break;
                
            case "Kilometraje: Menor a Mayor":
                vehiculosActuales.sort(Comparator.comparingInt(Vehiculo::getKilometraje));
                break;
                
            case "Kilometraje: Mayor a Menor":
                vehiculosActuales.sort(Comparator.comparingInt(Vehiculo::getKilometraje).reversed());
                break;
                
            case "Marca (A-Z)":
              
                vehiculosActuales.sort(Comparator.comparing(Vehiculo::getMarca));
                break;
                
            case "Estado: Disponibles primero":
            
                vehiculosActuales.sort((v1, v2) -> {
                    boolean v1Disponible = v1.getEstado().equalsIgnoreCase("Disponible");
                    boolean v2Disponible = v2.getEstado().equalsIgnoreCase("Disponible");
                    return Boolean.compare(v2Disponible, v1Disponible);
                });
                break;
                
            case "Estado: Vendidos primero":
               
                vehiculosActuales.sort((v1, v2) -> {
                    boolean v1Vendido = v1.getEstado().equalsIgnoreCase("Vendido");
                    boolean v2Vendido = v2.getEstado().equalsIgnoreCase("Vendido");
                    return Boolean.compare(v2Vendido, v1Vendido);
                });
                break;
                
            default: 
                cargarVehiculos();
                return;
        }
        
        mostrarVehiculos(vehiculosActuales);
    }
   
    private void editarVehiculo() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) return;  
        Editar ventanaEditar = new Editar(this, vehiculo);
      
        ventanaEditar.setVisible(true);
        
       
        this.setEnabled(false);
    }
    
    
    private void eliminarVehiculo() {
       
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) return;  
        
      
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que desea eliminar el vehículo?\n\n" +
            "Marca: " + vehiculo.getMarca() + "\n" +
            "Modelo: " + vehiculo.getModelo() + "\n" +
            "Placa: " + vehiculo.getPlaca() + "\n\n" +
            "Esta acción no se puede deshacer.", 
            "Confirmar eliminación",          
            JOptionPane.YES_NO_OPTION,        
            JOptionPane.WARNING_MESSAGE);     
        
       
        if (confirmacion == JOptionPane.YES_OPTION) {
           
            if (gestorDAO.eliminar(vehiculo.getId())) {
              
                JOptionPane.showMessageDialog(this, 
                    "Vehículo eliminado exitosamente", 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                cargarVehiculos();  
            } else {
   
                JOptionPane.showMessageDialog(this, 
                    "Error al eliminar el vehículo", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    
    private void marcarComoVendido() {
        // Obtener el vehículo seleccionado
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) return;
        
   
        if (vehiculo.isVendido()) {
            JOptionPane.showMessageDialog(this, 
                "Este vehículo ya está marcado como vendido", 
                "Ya vendido", 
                JOptionPane.WARNING_MESSAGE);
            return;  // No hacer nada si ya está vendido
        }
        
     
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Marcar como vendido?\n\n" +
            vehiculo.getMarca() + " " + vehiculo.getModelo() + " - " + vehiculo.getPlaca(), 
            "Confirmar venta", 
            JOptionPane.YES_NO_OPTION);
        
       
        if (confirmacion == JOptionPane.YES_OPTION) {
           
            if (gestorDAO.marcarComoVendido(vehiculo.getId(), java.time.LocalDateTime.now())) {
         
                JOptionPane.showMessageDialog(this, 
                    "Vehículo marcado como vendido exitosamente", 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                cargarVehiculos();  
            } else {
                
                JOptionPane.showMessageDialog(this, 
                    "Error al marcar como vendido", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
   
    private void verDetalles() {
       
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) return;
        

        StringBuilder detalles = new StringBuilder();
        
  
        detalles.append("═══════════════════════════════════\n");
        detalles.append("       DETALLES DEL VEHÍCULO\n");
        detalles.append("═══════════════════════════════════\n\n");

        detalles.append("ID: ").append(vehiculo.getId()).append("\n");
        detalles.append("Placa: ").append(vehiculo.getPlaca()).append("\n\n");
        
        detalles.append("Marca: ").append(vehiculo.getMarca()).append("\n");
        detalles.append("Modelo: ").append(vehiculo.getModelo()).append("\n");
        detalles.append("Año: ").append(vehiculo.getAnio()).append("\n");
        detalles.append("Color: ").append(vehiculo.getColor()).append("\n\n");
        
      
        if (vehiculo.getTipoVehiculo() != null) {
            detalles.append("Tipo: ").append(vehiculo.getTipoVehiculo()).append("\n");
        }
        if (vehiculo.getCombustible() != null) {
            detalles.append("Combustible: ").append(vehiculo.getCombustible()).append("\n");
        }
        if (vehiculo.getTransmision() != null) {
            detalles.append("Transmisión: ").append(vehiculo.getTransmision()).append("\n\n");
        }
      
        detalles.append("Kilometraje: ").append(String.format("%,d", vehiculo.getKilometraje())).append(" km\n");
        detalles.append("Estado: ").append(vehiculo.getEstado()).append("\n\n");
    
        detalles.append("Precio Compra: $").append(String.format("%,.0f", vehiculo.getPrecioCompra())).append("\n");
        detalles.append("Precio Venta: $").append(String.format("%,.0f", vehiculo.getPrecioVenta())).append("\n");
        detalles.append("Ganancia Potencial: $").append(String.format("%,.0f", vehiculo.calcularGanancia())).append("\n\n");
        
        if (vehiculo.isDestacado()) {
            detalles.append("⭐ VEHÍCULO DESTACADO\n");
        }
        if (vehiculo.isPromocion()) {
            detalles.append("🔥 EN PROMOCIÓN\n");
        }
        if (vehiculo.isVendido()) {
            detalles.append("✓ VENDIDO\n");
        }

        if (vehiculo.getDescripcion() != null && !vehiculo.getDescripcion().isEmpty()) {
            detalles.append("\nDescripción:\n").append(vehiculo.getDescripcion()).append("\n");
        }
        
        if (vehiculo.getNotas() != null && !vehiculo.getNotas().isEmpty()) {
            detalles.append("\nNotas:\n").append(vehiculo.getNotas()).append("\n");
        }
        
 
        detalles.append("\n═══════════════════════════════════");
        
        
        JOptionPane.showMessageDialog(this, 
            detalles.toString(),  
            "Detalles del Vehículo", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    private void exportarPDF() {
      
        List<Vehiculo> vehiculos = gestorDAO.obtenerTodos();
        
        if (vehiculos.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No hay vehículos para exportar", 
                "Lista vacía", 
                JOptionPane.WARNING_MESSAGE);
            return;  
        }
        
       
        String nombreArchivo = "inventario_" + java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";
      
       
    }
    
    
    private void buscarVehiculos() {
        
        String textoBusqueda = buscador.getText().trim();
        
     
        if (textoBusqueda.isEmpty()) {
            cargarVehiculos();  
            return;
        }
        
       
        List<Vehiculo> resultados = gestorDAO.buscar(textoBusqueda);
        
       
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No se encontraron vehículos con: " + textoBusqueda, 
                "Sin resultados", 
                JOptionPane.INFORMATION_MESSAGE);
            return;  
        }
        
       
        mostrarVehiculos(resultados);
    }
    
    
    private void limpiarBusqueda() {
        buscador.setText("");  
        cargarVehiculos();     
    }
    
    
    private void configurarTabla() {
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable1.getTableHeader().setReorderingAllowed(false);
    }
    
   
    private void cargarVehiculos() {
        vehiculosActuales = gestorDAO.obtenerTodos();
        mostrarVehiculos(vehiculosActuales);
    }
    
    private void mostrarVehiculos(List<Vehiculo> vehiculos) {
        limpiarTabla();  
        
        
        for (Vehiculo v : vehiculos) {
         
            Object[] fila = {
                v.getId(),
                v.getPlaca(),
                v.getMarca(),
                v.getModelo(),
                v.getAnio(),
                String.format("$%,.0f", v.getPrecioCompra()), 
                String.format("$%,.0f", v.getPrecioVenta()),
                String.format("%,d", v.getKilometraje()),       
                v.getEstado(),
                v.getColor()
            };
            modeloTabla.addRow(fila);  
        }
        
        actualizarTitulo();  
    }
    
   
    private void limpiarTabla() {
        while (modeloTabla.getRowCount() > 0) {
            modeloTabla.removeRow(0);  
        }
    }
   
    private void actualizarTitulo() {
        int total = gestorDAO.contarTotal();          
        int disponibles = gestorDAO.contarDisponibles(); 
        
       
        jLabel1.setText(String.format("INVENTARIO DE VEHÍCULOS - Total: %d | Disponibles: %d", total, disponibles));
    }
    
    
    private Vehiculo obtenerVehiculoSeleccionado() {
       
        int filaSeleccionada = jTable1.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, seleccione un vehículo de la tabla.", 
                "Ningún vehículo seleccionado", 
                JOptionPane.WARNING_MESSAGE);
            return null;  
        }
        
        
        int idVehiculo = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
        
        
        return gestorDAO.buscarPorId(idVehiculo);
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        agregarbtn = new javax.swing.JButton();
        editarbtn = new javax.swing.JButton();
        eliminarbtn = new javax.swing.JButton();
        marcarvendidobtn = new javax.swing.JButton();
        detallesbtn = new javax.swing.JButton();
        pdfbtn = new javax.swing.JButton();
        buscarbtn = new javax.swing.JButton();
        limpiarbuscadorbtn = new javax.swing.JButton();
        buscador = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        comboOrdenar = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 51, 51));

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));

        jLabel1.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        jLabel1.setText("INVENTARIO DE VEHICULOS");

        jTable1.setBorder(new javax.swing.border.MatteBorder(null));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "       ID", "    PLACA", "    MARCA", "   MODELO", "     AÑO", "PRECIO COMPRA", "PRECIO VENTA", "    KILOMETRAJE", "     ESTADO", "    COLOR"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        agregarbtn.setBackground(new java.awt.Color(102, 102, 102));
        agregarbtn.setText("AGREGAR");
        agregarbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarbtnActionPerformed(evt);
            }
        });

        editarbtn.setBackground(new java.awt.Color(102, 102, 102));
        editarbtn.setText("EDITAR");

        eliminarbtn.setBackground(new java.awt.Color(102, 102, 102));
        eliminarbtn.setText("ELIMINAR");

        marcarvendidobtn.setBackground(new java.awt.Color(102, 102, 102));
        marcarvendidobtn.setText("MARCAR COMO VENDIDO");

        detallesbtn.setBackground(new java.awt.Color(102, 102, 102));
        detallesbtn.setText("VER DETALLES");

        pdfbtn.setBackground(new java.awt.Color(102, 102, 102));
        pdfbtn.setText("EXPORTAR PDF");

        buscarbtn.setText("Buscar");

        limpiarbuscadorbtn.setText("Limpiar");

        buscador.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buscadorActionPerformed(evt);
            }
        });

        jLabel2.setText("Buscar:");

        comboOrdenar.setToolTipText("");
        comboOrdenar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboOrdenarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(comboOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(buscador, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(buscarbtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(limpiarbuscadorbtn)
                        .addGap(25, 25, 25))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(agregarbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(editarbtn)
                        .addGap(60, 60, 60)
                        .addComponent(eliminarbtn)
                        .addGap(55, 55, 55)
                        .addComponent(marcarvendidobtn)
                        .addGap(40, 40, 40)
                        .addComponent(detallesbtn)
                        .addGap(34, 34, 34)
                        .addComponent(pdfbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buscarbtn)
                    .addComponent(limpiarbuscadorbtn)
                    .addComponent(buscador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1)
                    .addComponent(comboOrdenar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 505, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(detallesbtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(marcarvendidobtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(eliminarbtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(editarbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(agregarbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(pdfbtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void agregarbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_agregarbtnActionPerformed
       
        Agregar ventanaAgregar = new Agregar(this);
        ventanaAgregar.setVisible(true);
        this.setEnabled(false);
    }//GEN-LAST:event_agregarbtnActionPerformed

    private void buscadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buscadorActionPerformed
       
        buscarVehiculos();
    }//GEN-LAST:event_buscadorActionPerformed

    private void comboOrdenarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboOrdenarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboOrdenarActionPerformed

 
    public void recargarTabla() {
        cargarVehiculos();
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Principal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Principal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton agregarbtn;
    private javax.swing.JTextField buscador;
    private javax.swing.JButton buscarbtn;
    private javax.swing.JComboBox<String> comboOrdenar;
    private javax.swing.JButton detallesbtn;
    private javax.swing.JButton editarbtn;
    private javax.swing.JButton eliminarbtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JButton limpiarbuscadorbtn;
    private javax.swing.JButton marcarvendidobtn;
    private javax.swing.JButton pdfbtn;
    // End of variables declaration//GEN-END:variables
}
