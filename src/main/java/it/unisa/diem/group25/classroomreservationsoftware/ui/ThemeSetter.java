/**
 * @file ThemeSetter.java
 * @brief File della classe ThemeSetter.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware.ui;

import jfxtras.styles.jmetro.JMetro;
import jfxtras.styles.jmetro.Style;
import javafx.scene.Scene;

/**
 * Una classe per impostare un tema alle scene. Questa classe
 * espone metodi statici con lo scopo di impostare il tema a
 * tutte le interfacce, evitando problemi di coerenza tra scene
 * diverse.
 */
public class ThemeSetter {
    private static final Style STYLE = Style.LIGHT;
    private static final JMetro jMetro = new JMetro(STYLE);

    private ThemeSetter() {}

    /**
     * @brief Imposta il tema ad una scena.
     * 
     * Imposta ad una data scena il tema
     * incapsulato nella classe.
     * 
     * @param scene Scena a cui impostare il tema.
     * 
     * @pre  La data scena non dispone del tema incapsulato.
     * @post La data scena presenta il tema incapsulato.
     */
    public static void themeScene(Scene scene) {
        jMetro.setScene(scene);
    }
}
