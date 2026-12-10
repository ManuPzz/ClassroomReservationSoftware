package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.entities.Classroom;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;

/**
 * @file ClassroomsController.java
 * @brief Controller della scheda Aule (IU 3).
 *
 * Mostra le aule (IU 3.1), le filtra per nome, codice o capienza minima (IU 3.2)
 * e gestisce inserimento, modifica ed eliminazione (CU-06 ... CU-10).
 * @author Clemente Meo
 */
public class ClassroomsController implements TabController {

    private ServiceManager serviceManager; ///< Gestore centrale dei servizi.
    private Classroom selectedClassroom;   ///< Aula selezionata nella tabella (null se nessuna).

    /**
     * @brief Inizializza il controller e carica le aule.
     *
     * @pre serviceManager != null
     * @post La tabella è popolata con le aule in archivio.
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @see refresh()
     */
    public void init(ServiceManager serviceManager) {
    }

    /**
     * @brief Inserisce una nuova aula tramite ClassroomDialogController.
     *
     * Un codice già presente o campi mancanti sono segnalati con DialogHelper::showError.
     *
     * @post Se l'utente conferma e i dati sono validi, l'aula è salvata e la tabella aggiornata.
     * @see ClassroomDialogController::showDialog()
     */
    @Override
    public void onNew() {
    }

    /**
     * @brief Modifica l'aula selezionata tramite ClassroomDialogController.
     *
     * @pre selectedClassroom != null
     * @post Se l'utente conferma e i dati sono validi, l'aula è aggiornata e la tabella ricaricata.
     */
    @Override
    public void onEdit() {
    }

    /**
     * @brief Elimina l'aula selezionata.
     *
     * Chiede conferma; se esistono prenotazioni in quell'aula, chiede una
     * seconda conferma avvisando che saranno eliminate anch'esse (BF 2.2).
     *
     * @pre selectedClassroom != null
     * @post Se l'utente conferma, l'aula e le sue prenotazioni sono eliminate e la tabella è aggiornata.
     * @see DialogHelper::showConfirm(String, String)
     */
    @Override
    public void onDelete() {
    }

    /**
     * @brief Filtra le aule per nome, codice o capienza minima.
     *
     * @post La tabella mostra solo le aule corrispondenti; se non ce ne sono,
     *       l'utente è informato che la ricerca non ha prodotto risultati.
     */
    public void onFilter() {
    }

    /**
     * @brief Ricarica le aule dall'archivio.
     *
     * @post La tabella riflette lo stato corrente dell'archivio.
     */
    @Override
    public void refresh() {
    }
}
