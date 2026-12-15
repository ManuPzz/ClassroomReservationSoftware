/**
 * @file App.java
 * @brief Contiene la classe principale dell'applicazione.
 *
 * App è la classe principale dell'applicazione e si occupa
 * di lanciare l'applicazione e di incapsulare i principali
 * servii di gestione.
 *
 * @author Alessandro Scarano
 */

package it.unisa.diem.group25.classroomreservationsoftware;

import it.unisa.diem.group25.classroomreservationsoftware.model.*;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ArchiveStorage;
import it.unisa.diem.group25.classroomreservationsoftware.archive.BackupException;
import it.unisa.diem.group25.classroomreservationsoftware.archive.BackupManager;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TextFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeacherFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.TeachersArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ClassroomsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.archive.FileArchiveStorage;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ReservationFileHandler;
import it.unisa.diem.group25.classroomreservationsoftware.archive.ReservationsArchive;
import it.unisa.diem.group25.classroomreservationsoftware.management.ClassroomOperations;
import it.unisa.diem.group25.classroomreservationsoftware.management.ClassroomsArchiveManager;
import it.unisa.diem.group25.classroomreservationsoftware.management.ReservationOperations;
import it.unisa.diem.group25.classroomreservationsoftware.management.ReservationsArchiveManager;
import it.unisa.diem.group25.classroomreservationsoftware.management.ServiceManager;
import it.unisa.diem.group25.classroomreservationsoftware.management.TeacherOperations;
import it.unisa.diem.group25.classroomreservationsoftware.management.TeachersArchiveManager;
import it.unisa.diem.group25.classroomreservationsoftware.ui.DialogHelper;
import it.unisa.diem.group25.classroomreservationsoftware.ui.MainController;
import it.unisa.diem.group25.classroomreservationsoftware.ui.ThemeSetter;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class App extends Application {
    private ServiceManager serviceManager;
    private BackupManager  backupManager;
    private MainController mainController;
    private Stage stage;

    private static final String ARCHIVE_DIR_NAME       = "archives";           // directory contenente i file degli archivi
    private static final String BACKUP_DIR_NAME        = "backup";             // directory contenente i backup
    private static final String TEACHERS_FILE_NAME     = "teachers.csv";       // file dell'archivio dei docenti
    private static final String CLASSROOMS_FILE_NAME   = "classrooms.csv";     // file dell'archivio delle aule
    private static final String RESERVATIONS_FILE_NAME = "reservations.csv";   // file dell'archivio delle prenotazioni
    private static final String MAINWIN_FXML_RESOURCE  = "ui/mainWindow.fxml"; // percorso del .fxml della main window
    private static final int    MAINWIN_DEFAULT_WIDTH  = 1000;                 // larghezza della finestra
    private static final int    MAINWIN_DEFAULT_HEIGHT = 700;                  // altezza della finestra
    private static final int    MAINWIN_MIN_WIDTH      = 600;                  // larghezza minima della finestra
    private static final int    MAINWIN_MIN_HEIGHT     = 300;                  // altezza minima della finestra

    /**
     * @brief Viene lanciata all'avvio dell'applicazione.
     * 
     * Questa funzione è ereditata dalla superclasse [Application](https://openjfx.io/javadoc/27/javafx.graphics/javafx/application/Application.html)
     * e viene lanciata automaticamente all'avvio dell'applicativo.
     * 
     * @param stage [Stage](https://openjfx.io/javadoc/27/javafx.graphics/javafx/stage/Stage.html) delle finestra principale da mostrare.
     */
    @Override
    public void start(Stage stage) throws IOException {
        Locale.setDefault(Locale.ITALY);
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(MAINWIN_FXML_RESOURCE));
        Parent parent = fxmlLoader.load();
        Scene scene = new Scene(parent, MAINWIN_DEFAULT_WIDTH, MAINWIN_DEFAULT_HEIGHT);

        this.initStorage();

        this.mainController = fxmlLoader.getController();
        this.stage = stage;
        this.mainController.init(this.serviceManager, stage);

        ThemeSetter.themeScene(scene);
        stage.setWidth(MAINWIN_DEFAULT_WIDTH);
        stage.setHeight(MAINWIN_DEFAULT_HEIGHT);
        stage.setMinWidth(MAINWIN_MIN_WIDTH);
        stage.setMinHeight(MAINWIN_MIN_HEIGHT);
        stage.setTitle("Gestione Prenotazione Aule");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @brief Arresta l'applicazione.
     * 
     * Tale funzione ha il semplice scopo di arrestare
     * il processo dell'applicazione JavaFX.
     * 
     * @pre L'applicazione è in esecuzione.
     */
    @Override 
    public void stop() {
        if(this.backupManager != null) {
            try{
                this.backupManager.createBackup();
            } catch (BackupException e ) {
                DialogHelper.showError("Errore Backup", "Impossibile creare il backup alla chiusura: " + e.getMessage(), this.stage);
            }
        }
    }

    /**
     * @brief Inizializza i servizi di gestione dei dati e delle interfacce
     * 
     * Tale ha lo scopo di instanziare gli oggetti necessari alle
     * funzionalità di base dell'applicazione come i gestori degli archivi
     * e i controller delle interfacce.
     * 
     * @pre Gli attributi serviceManager, backupManager e mainController non sono inizializzati.
     * @post Gli attributi serviceManager, backupManager e mainController sono instanziati e pronti all'uso.
     */
    private void initStorage() {
        // Paths
        Path dirPath;
        Path bkPath;
        Path teachersPath;
        Path classroomsPath;
        Path reservationsPath;

        TeachersArchive teachersArchive;
        ClassroomsArchive classroomsArchive;
        ReservationsArchive reservationsArchive;

        try {
            dirPath = Paths.get(ARCHIVE_DIR_NAME);
            bkPath = Paths.get(BACKUP_DIR_NAME);
            Files.createDirectories(dirPath);
            Files.createDirectories(bkPath);
            teachersPath     = dirPath.resolve(TEACHERS_FILE_NAME);
            classroomsPath   = dirPath.resolve(CLASSROOMS_FILE_NAME);
            reservationsPath = dirPath.resolve(RESERVATIONS_FILE_NAME);
        } catch (IOException e) {
            DialogHelper.showError("Errore Critico", "Impossibile creare le cartelle di archivio: " + e.getMessage(), this.stage);
            System.exit(1);
            return;
        }

        // Istanzia subito BackupManager e verifica/ripristina i file prima di leggerli
        this.backupManager = new BackupManager(dirPath, bkPath);
        this.verifyAndRestoreBackup(teachersPath, classroomsPath, reservationsPath);

        // File handlers
        TextFileHandler<Teacher> teacherFileHanler = new TeacherFileHandler(teachersPath);
        TextFileHandler<Classroom> classroomFileHanler = new ClassroomFileHandler(classroomsPath);
        TextFileHandler<Reservation> reservationFileHanler = new ReservationFileHandler(reservationsPath);

        // Archive storage
        ArchiveStorage archiveStorage = new FileArchiveStorage(teacherFileHanler, classroomFileHanler, reservationFileHanler);

        // carica gli archivi in memoria
        try {
            teachersArchive = new TeachersArchive(archiveStorage);
            classroomsArchive = new ClassroomsArchive(archiveStorage);
            reservationsArchive = new ReservationsArchive(archiveStorage);
        } catch (ArchiveException e) {
            DialogHelper.showError("Errore Critico", "Impossibile caricare gli archivi: " + e.getMessage(), this.stage);            
            System.exit(1);
            return;
        }

        // Operations
        ReservationOperations reservationOperations = new ReservationsArchiveManager(reservationsArchive, classroomsArchive, teachersArchive);
        TeacherOperations teacherOperations = new TeachersArchiveManager(teachersArchive, reservationOperations);
        ClassroomOperations classroomOperations = new ClassroomsArchiveManager(classroomsArchive, reservationOperations);

        this.serviceManager = new ServiceManager(teacherOperations, classroomOperations, reservationOperations);
    }

    /**
     * @brief Controlla l'integrità dei file di backup.
     * 
     * Tale funzione ha lo scopo di controllare l'integrità dei
     * file di backup e se questi dovessero dimostrarsi corrotti
     * ne crea una nuova copia dalla situazione attuale.
     * 
     * @pre I file di backup esistono.
     * @post I file di backup sono aggiornati ed integri.
     */
    private void verifyAndRestoreBackup(Path teachersPath, Path classroomsPath, Path reservationsPath) {
        if (this.backupManager.verifyIntegrity()) {
            return;
        }
        try {
            this.backupManager.restore();
            DialogHelper.showInfo("Ripristino Archivio", "L'archivio principale era danneggiato ed è stato ripristinato dal backup.", this.stage);
        } catch (BackupException e) {
            try {
                Files.write(teachersPath, new byte[0]);
                Files.write(classroomsPath, new byte[0]);
                Files.write(reservationsPath, new byte[0]);
                DialogHelper.showInfo("Archivio Inizializzato", "Nessun archivio o backup valido trovato: avviato con archivio vuoto.", this.stage);
            } catch (IOException ioEx) {
                DialogHelper.showError("Errore Critico", "Impossibile creare i file di archivio.", this.stage);
                System.exit(1);
            }
        }
    }

    /**
     * @brief Main function del programma.
     * 
     * Si limita solo ad eseguire il metodo launch() per
     * eseguire l'applicazione JavaFX.
     * 
     * @param args Array dei parametri passati da riga di comando.
     */
    public static void main(String[] args) {
        launch();
    }
}