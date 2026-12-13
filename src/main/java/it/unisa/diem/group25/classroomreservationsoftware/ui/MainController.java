package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;

/**
 * @file MainController.java
 * @brief Controller della finestra principale a schede.
 *
 * Gestisce le schede Prenotazioni, Aule e Docenti (IU 1.1), instrada i comandi
 * della toolbar (IU 1.2) alla scheda attiva e permette di passare da una scheda
 * all'altra con un click, conservando filtri e selezioni (IU 1.3).
 * @author Clemente Meo
 */
public class MainController {

    private ServiceManager serviceManager;              ///< Gestore centrale dei servizi.
    private ReservationsController reservationsController; ///< Controller della scheda Prenotazioni.
    private ClassroomsController classroomsController;     ///< Controller della scheda Aule.
    private TeachersController teachersController;         ///< Controller della scheda Docenti.
    private TabController activeTab;                        ///< Controller della scheda attualmente visibile.

    /**
     * @brief Inizializza i controller delle tre schede.
     *
     * @pre serviceManager != null
     * @post Le schede sono inizializzate e activeTab != null.
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     */
    public void init(ServiceManager serviceManager) {
    }

    /**
     * @brief Cambia la scheda attiva.
     *
     * @pre newActiveTab != null
     * @post I comandi della toolbar agiscono su newActiveTab; filtri e selezioni delle altre schede restano invariati.
     *
     * @param[in] newActiveTab Controller della scheda selezionata dall'utente.
     */
    public void onTabChanged(TabController newActiveTab) {
    }

    /**
     * @brief Inoltra il comando "Inserisci" alla scheda attiva.
     * @see TabController::onNew()
     */
    public void onToolbarNew() {
    }

    /**
     * @brief Inoltra il comando "Modifica" alla scheda attiva.
     * @see TabController::onEdit()
     */
    public void onToolbarEdit() {
    }

    /**
     * @brief Inoltra il comando "Elimina" alla scheda attiva.
     * @see TabController::onDelete()
     */
    public void onToolbarDelete() {
    }

    /**
     * @brief Apre il modulo di verifica della disponibilità delle aule (IU 4.3, CU-11).
     * @see AvailabilityDialogController
     */
    public void onCheckAvailability() {
    }
}
