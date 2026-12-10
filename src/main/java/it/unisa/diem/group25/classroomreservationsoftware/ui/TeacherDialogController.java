package it.unisa.diem.group25.classroomreservationsoftware.ui;

import it.unisa.diem.group25.classroomreservationsoftware.entities.Teacher;

/**
 * @file TeacherDialogController.java
 * @brief Controller della finestra di inserimento/modifica di un docente (IU 2.3).
 *
 * Raccoglie nome, cognome ed e-mail istituzionale (con controllo del formato).
 * In modifica i campi sono precompilati.
 * @author Clemente Meo
 */
public class TeacherDialogController {

    private Teacher editingTeacher; ///< Docente da modificare, null in modalità inserimento.

    /**
     * @brief Crea il controller del dialogo.
     *
     * @param[in] teacherToEdit Docente da modificare, oppure null per un nuovo inserimento.
     * @return Istanza configurata di TeacherDialogController.
     */
    public static TeacherDialogController create(Teacher teacherToEdit) {
        return null;
    }

    /**
     * @brief Mostra il dialogo (modale) e attende la scelta dell'utente.
     *
     * Campi mancanti o e-mail non valida sono segnalati con DialogHelper::showError.
     *
     * @return Il Teacher compilato se l'utente conferma, null se annulla.
     */
    public Teacher showDialog() {
        return null;
    }
}
