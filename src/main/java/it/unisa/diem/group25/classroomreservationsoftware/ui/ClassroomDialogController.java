package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.entities.Classroom;

/**
 * @file ClassroomDialogController.java
 * @brief Controller della finestra di inserimento/modifica di un'aula (IU 3.3).
 *
 * Raccoglie codice identificativo, nome, capienza e, tramite menù a tendina,
 * edificio e piano scelti tra quelli censiti. In modifica i campi sono precompilati.
 * @author Clemente Meo
 */
public class ClassroomDialogController {

    private Classroom editingClassroom; ///< Aula da modificare, null in modalità inserimento.

    /**
     * @brief Crea il controller del dialogo.
     *
     * @param[in] classroomToEdit Aula da modificare, oppure null per un nuovo inserimento.
     * @return Istanza configurata di ClassroomDialogController.
     */
    public static ClassroomDialogController create(Classroom classroomToEdit) {
        return null;
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * Campi mancanti o valori non validi (es. capienza non numerica) sono
     * segnalati con DialogHelper::showError.
     *
     * @return La Classroom compilata se l'utente conferma, null se annulla.
     */
    public Classroom showDialog() {
        return null;
    }
}
