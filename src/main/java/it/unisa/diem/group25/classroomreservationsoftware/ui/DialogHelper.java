package it.unisa.diem.group25.classroomreservationsoftware.ui;

import javafx.scene.control.Alert; // classe per creare le finestre di avviso, errore e conferma
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import java.util.Optional;

/**@file DialogHelper.java
 * @brief Classe di utilità per mostrare finestre di dialogo e notifiche.
 *
 * Centralizza la creazione dei dialoghi informativi (IU 5.3), di errore (IU 5.2),
 * di conferma per azioni distruttive (IU 5.1) e di scelta per la cancellazione
 * di prenotazioni ricorrenti (IU 4.5). Evita di duplicare questo codice nei controller.
 * @author Clemente Meo
 */
public class DialogHelper {

    public static final int CANCEL = 0;     ///< Valore restituito se l'utente annulla la scelta.
    public static final int ONLY_THIS = 1;  ///< Elimina solo l'occorrenza selezionata.
    public static final int ALL_FUTURE = 2; ///< Elimina tutte le occorrenze future della serie.

    /**
     * @brief Crea un Alert con titolo e messaggio, senza intestazione.
     *
     * @param[in] type Tipo di finestra (INFORMATION, ERROR, CONFIRMATION).
     * @param[in] title Titolo della finestra.
     * @param[in] message Messaggio da mostrare.
     * @return L'Alert pronto da mostrare con showAndWait().
     */
    private static Alert buildAlert(Alert.AlertType type, String title, String message, Stage mainStage) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null); // null: niente riquadro di testo aggiuntivo, la finestra resta pulita
        alert.setContentText(message);
        alert.initOwner(mainStage);
        return alert;
    }
    
    /**
     * @brief Mostra una finestra informativa (es. operazione riuscita).
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Messaggio da mostrare.
     */
    public static void showInfo(String title, String message, Stage mainStage) {
        buildAlert(Alert.AlertType.INFORMATION, title, message, mainStage).showAndWait();
    }

    /**
     * @brief Mostra una finestra di errore esplicativa.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Descrizione dell'errore (es. aula già occupata, campo mancante).
     */
    public static void showError(String title, String message, Stage mainStage) {
        buildAlert(Alert.AlertType.ERROR, title, message, mainStage).showAndWait();
    }

    /**
     * @brief Mostra una finestra di conferma per un'azione distruttiva.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Testo della richiesta di conferma.
     * @return true se l'utente conferma, false se annulla.
     */
    public static boolean showConfirm(String title, String message, Stage mainStage) {
        Optional<ButtonType> result = buildAlert(Alert.AlertType.CONFIRMATION, title, message, mainStage).showAndWait(); // Apre la finestra di conferma e aspetta l'utente
        /* result.isPresent controlla se c'è la risposta (true se è stato premuto un pulsante, false se no)
        *  result.get() == ButtonType.OK estrae il pulsante cliccato con .get() 
        *  e controlla se è proprio il pulsante OK
        */   
        return result.isPresent() && result.get() == ButtonType.OK;     
    }

    /**
     * @brief Chiede come cancellare una prenotazione ricorrente.
     *
     * @return ONLY_THIS, ALL_FUTURE oppure CANCEL se l'utente annulla o chiude la finestra con la X.
     */
    public static int showRecurringDeleteChoice(Stage mainStage) {
            Alert alert = buildAlert(
            Alert.AlertType.CONFIRMATION,
            "Elimina prenotazione ricorrente",
            "Quali occorrenze vuoi eliminare?",
            mainStage
        );
        alert.setHeaderText("Questa prenotazione fa parte di una serie ricorrente.");
        
        // Tre bottoni, per ogni scelta
        ButtonType onlythis = new ButtonType("Solo questa");
        ButtonType allfuture = new ButtonType("Tutte le future");
        ButtonType cancel = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        /*
            Gli alert di tipo CONFIRMATION hanno due pulsanti di default, 'OK' e 'CANCEL'.
            Questa riga sostituisce i due pulsanti standard con i tre pulsanti creati prima
        */
        alert.getButtonTypes().setAll(onlythis, allfuture, cancel);

        // Mostra una finestra e aspetta che l'utente prema un pulsante o chiuda la finestra
        Optional<ButtonType> result = alert.showAndWait();
        if(result.isPresent()) { // Controlla che l'utente abbia premuto qualcosa
            if(result.get() == onlythis){  
                return ONLY_THIS;
            } else if (result.get() == allfuture){
                return ALL_FUTURE;
            }
        }
        return CANCEL;
    }
}
