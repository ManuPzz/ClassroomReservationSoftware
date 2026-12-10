package it.unisa.diem.group25.classroomreservationsoftware.ui;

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
    }

    /**
     * @brief Mostra una finestra di errore esplicativa.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Descrizione dell'errore (es. aula già occupata, campo mancante).
     */
    public static void showError(String title, String message) {
    }

    /**
     * @brief Mostra una finestra di conferma per un'azione distruttiva.
     *
     * @param[in] title Titolo della finestra.
     * @param[in] message Testo della richiesta di conferma.
     * @return true se l'utente conferma, false se annulla.
     */
    public static boolean showConfirm(String title, String message) {
        return false;
    }

    /**
     * @brief Chiede come cancellare una prenotazione ricorrente.
     *
     * @return ONLY_THIS, ALL_FUTURE oppure CANCEL se l'utente annulla.
     */
    public static int showRecurringDeleteChoice() {
        return CANCEL;
    }
}
