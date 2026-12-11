package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;

/**
 * @file AvailabilityDialogController.java
 * @brief Controller del modulo "aule disponibili" (IU 4.3, CU-11, FI 3.5).
 *
 * L'utente inserisce data, ora di inizio e ora di fine; il modulo mostra
 * le sole aule libere in quell'intervallo.
 * @author Clemente Meo
 */
public class AvailabilityDialogController {

    private ServiceManager serviceManager; ///< Gestore centrale dei servizi.

    /**
     * @brief Crea il controller del modulo.
     *
     * @pre serviceManager != null
     *
     * @param[in] serviceManager Istanza condivisa di ServiceManager.
     * @return Istanza configurata di AvailabilityDialogController.
     */
    public static AvailabilityDialogController create(ServiceManager serviceManager) {
        return null;
    }

    /**
     * @brief Mostra il modulo (modale).
     */
    public void showDialog() {
    }

    /**
     * @brief Cerca le aule libere nella data e fascia oraria inserite.
     *
     * Una fascia oraria non valida (es. fine prima dell'inizio) è segnalata
     * con DialogHelper::showError e si può correggere l'input. Se nessuna
     * aula è libera, l'utente è informato.
     *
     * @post L'elenco mostrato contiene solo aule senza prenotazioni sovrapposte all'intervallo.
     * @see DialogHelper::showError(String, String)
     */
    public void onSearchAvailable() {
    }
}
