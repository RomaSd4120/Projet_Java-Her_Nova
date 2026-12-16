package com.agriflex.projet;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import javax.imageio.ImageIO;

import com.agriflex.projet.util.Singleton;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        if (Singleton.getConnection() != null) {
            System.out.println("Connexion MySQL validée avec succès !");
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/accueil.fxml"));
        Parent root = loader.load();

        Image logo = chargerLogoAgriFlex();
        if (logo != null) {
            stage.getIcons().add(logo);
        }

        stage.setTitle("AgriFlex — Accueil");
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Charge /images/logo.png s'il existe dans resources, sinon génère automatiquement
     * le logo AgriFlex (branche à feuilles blanches sur fond vert foncé).
     */
    private Image chargerLogoAgriFlex() {
        try (InputStream is = getClass().getResourceAsStream("/images/logo.png")) {
            if (is != null) {
                return new Image(is);
            }
        } catch (Exception ignored) {}

        try {
            int size = 128;
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Fond vert foncé arrondi (#0B3B2E)
            g.setColor(new Color(0x0B, 0x3B, 0x2E));
            g.fillRoundRect(0, 0, size, size, 28, 28);

            // Tige centrale courbée en blanc
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D tige = new Path2D.Double();
            tige.moveTo(52, 98);
            tige.quadTo(56, 68, 82, 46);
            g.draw(tige);

            // Feuilles blanches autour de la tige
            dessinerFeuille(g, 84, 32, 11, 18, 0.15);   // sommet
            dessinerFeuille(g, 66, 40, 10, 16, -0.65);  // haut gauche
            dessinerFeuille(g, 97, 45, 10, 16, 0.95);   // haut droite
            dessinerFeuille(g, 55, 58, 11, 17, -0.75);  // milieu gauche
            dessinerFeuille(g, 92, 65, 11, 17, 1.15);   // milieu droite
            dessinerFeuille(g, 42, 78, 12, 18, -0.85);  // bas gauche
            dessinerFeuille(g, 80, 86, 12, 18, 1.25);   // bas droite

            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            return new Image(new ByteArrayInputStream(baos.toByteArray()));
        } catch (Exception e) {
            return null;
        }
    }

    private void dessinerFeuille(Graphics2D g, double cx, double cy, double rx, double ry, double angleRad) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(cx, cy);
        g2.rotate(angleRad);
        Path2D feuille = new Path2D.Double();
        feuille.moveTo(0, -ry);
        feuille.quadTo(rx * 1.35, 0, 0, ry);
        feuille.quadTo(-rx * 1.35, 0, 0, -ry);
        feuille.closePath();
        g2.fill(feuille);
        g2.dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}