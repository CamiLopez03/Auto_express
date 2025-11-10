/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UTILIDADES;

import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase para gestionar imágenes de vehículos
 *
 * @author CAMILA LOPEZ
 */
public class GestorImagenesFX {

    private static final String CARPETA_IMAGENES = "imagenes_vehiculos";
    private static final int MAX_ANCHO_MINIATURA = 200;
    private static final int MAX_ALTO_MINIATURA = 150;

    public static List<File> seleccionarImagenes(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar imágenes del vehículo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.jpg", "*.jpeg", "*.png", "*.gif"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );

        return fileChooser.showOpenMultipleDialog(stage);
    }

    public static List<String> guardarImagenesParaVehiculo(List<File> archivos, int idVehiculo) {
        List<String> rutasGuardadas = new ArrayList<>();

        if (archivos == null || archivos.isEmpty()) {
            return rutasGuardadas;
        }

        try {
            File directorioVehiculo = new File(CARPETA_IMAGENES + File.separator + "vehiculo_" + idVehiculo);

            if (directorioVehiculo.exists()) {
                eliminarContenidoDirectorio(directorioVehiculo);
            } else {
                directorioVehiculo.mkdirs();
            }

            File archivo = archivos.get(0);
            String nombreArchivo = "imagen_principal_" + System.currentTimeMillis() + "_" + archivo.getName();
            Path destino = Paths.get(directorioVehiculo.getAbsolutePath(), nombreArchivo);

            Files.copy(archivo.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            rutasGuardadas.add(destino.toString());

            crearMiniaturaFX(destino.toFile());

        } catch (IOException e) {
        }

        return rutasGuardadas;
    }

    private static void eliminarContenidoDirectorio(File directorio) {
        try {
            File[] archivos = directorio.listFiles();
            if (archivos != null) {
                for (File archivo : archivos) {
                    if (archivo.isDirectory()) {
                        eliminarContenidoDirectorio(archivo);
                    }
                    archivo.delete();
                }
            }
        } catch (Exception e) {
        }
    }

    private static void crearMiniaturaFX(File imagenOriginal) {
        try {
            BufferedImage imagenOriginalBuff = ImageIO.read(imagenOriginal);

            int ancho = imagenOriginalBuff.getWidth();
            int alto = imagenOriginalBuff.getHeight();

            double escalaAncho = (double) MAX_ANCHO_MINIATURA / ancho;
            double escalaAlto = (double) MAX_ALTO_MINIATURA / alto;
            double escala = Math.min(escalaAncho, escalaAlto);

            int nuevoAncho = (int) (ancho * escala);
            int nuevoAlto = (int) (alto * escala);

            BufferedImage miniatura = new BufferedImage(nuevoAncho, nuevoAlto, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g2d = miniatura.createGraphics();
            g2d.drawImage(imagenOriginalBuff.getScaledInstance(nuevoAncho, nuevoAlto, java.awt.Image.SCALE_SMOOTH), 0, 0, null);
            g2d.dispose();

            String nombreMiniatura = "thumb_" + imagenOriginal.getName();
            File archivoMiniatura = new File(imagenOriginal.getParent(), nombreMiniatura);
            ImageIO.write(miniatura, "jpg", archivoMiniatura);

        } catch (IOException e) {
        }
    }

    public static Image cargarMiniaturaFX(String rutaImagen) {
        try {
            File archivoOriginal = new File(rutaImagen);
            String nombreMiniatura = "thumb_" + archivoOriginal.getName();
            File archivoMiniatura = new File(archivoOriginal.getParent(), nombreMiniatura);

            if (archivoMiniatura.exists()) {
                return new Image(archivoMiniatura.toURI().toString());
            } else {
                return new Image(archivoOriginal.toURI().toString(), MAX_ANCHO_MINIATURA, MAX_ALTO_MINIATURA, true, true);
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static void copiarRutaImagenAlPortapapeles(String rutaImagen) {
        if (rutaImagen != null && !rutaImagen.isEmpty()) {
            java.awt.Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(rutaImagen), null);
        }
    }
}
