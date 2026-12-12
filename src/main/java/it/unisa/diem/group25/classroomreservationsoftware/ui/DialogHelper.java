package it.unisa.diem.group25.classroomreservationsoftware.ui;

import javafx.scene.control.Alert; // classe per creare le finestre di avviso, errore e conferma
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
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
     * @brief Mostra una finestra informativa (es. operazione riuscita).
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Messaggio da mostrare.
     */
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); // crea un alert ti dipo INFORMATION
        alert.setTitle(title); // titolo
        alert.setHeaderText(null); // headertext è un riquadro aggiuntivo di testo, inserendo null non lo mostro per rendere il riquadro pulito
        alert.setContentText(message); // contenuto del messaggio
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra di errore esplicativa.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Descrizione dell'errore (es. aula già occupata, campo mancante).
     */
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR); // crea un alert ti dipo ERROR
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra di conferma per un'azione distruttiva.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Testo della richiesta di conferma.
     * @return true se l'utente conferma, false se annulla.
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION); // crea alert di tipo CONFIRMATION
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait(); // Apre la finestra di conferma e aspetta l'utente
        return result.isPresent() && result.get() == ButtonType.OK;
        /* result.isPresent controlla se c'è la risposta (true se è stato premuto un pulsante, false se no)
        *  result.get() == ButtonType.OK estrae il pulsante cliccato con .get() e controlla se è proprio il pulsante OK
        */        
    }

    /**
     * @brief Chiede come cancellare una prenotazione ricorrente.
     *
     * @return ONLY_THIS, ALL_FUTURE oppure CANCEL se l'utente annulla.
     */
    public static int showRecurringDeleteChoice() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Elimina prenotazione ricorrente");
        alert.setHeaderText("Questa prenotazone fa parte di una serie ricorrente.");
        alert.setContentText("Quali occorrenze vuoi eliminare?");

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
