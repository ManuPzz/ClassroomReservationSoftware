package it.unisa.diem.group25.classroomreservationsoftware.ui;

/**
 * @file TabController.java
 * @brief Contratto comune dei controller delle schede (Prenotazioni, Aule, Docenti).
 *
 * Permette a MainController di instradare i comandi della toolbar (IU 1.2)
 * alla scheda attiva con una sola chiamata, senza distinguere la scheda.
 * Ogni controller di scheda deve rispettare questo contratto.
 * @author Clemente Meo
 */
public interface TabController {

    /**
     * @brief Avvia l'inserimento di un nuovo elemento nella scheda.
     *
     * @post Se l'utente conferma, l'elemento è salvato e la vista è aggiornata.
     */
    void onNew();

    /**
     * @brief Avvia la modifica dell'elemento selezionato nella scheda.
     *
     * @pre Un elemento è selezionato (se la scheda prevede la modifica).
     * @post Se l'utente conferma, l'elemento è aggiornato e la vista è ricaricata.
     */
    void onEdit();

    /**
     * @brief Avvia l'eliminazione dell'elemento selezionato, previa conferma.
     *
     * @pre Un elemento è selezionato.
     * @post Se l'utente conferma, l'elemento è eliminato e la vista è aggiornata.
     */
    void onDelete();

    /**
     * @brief Ricarica i dati mostrati nella scheda dall'archivio.
     *
     * @post La vista riflette lo stato corrente dell'archivio.
     */
    void refresh();
}
