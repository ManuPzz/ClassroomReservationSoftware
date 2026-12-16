# 🏫 Classroom Reservation Software

![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-GUI-blue?logo=java)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)
![JUnit5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5)
![UNISA](https://img.shields.io/badge/UNISA-DIEM%20|%20Group%2025-800000)

Applicazione desktop scritta in **Java** per la gestione delle prenotazioni delle aule universitarie, dei docenti e delle disponibilità orarie, progetto per corso di **Ingegneria del Software** 
(**DIEM** - Università degli Studi di Salerno).

---
## Funzionalità Principali
* **👨‍🏫 Gestione Docenti:**
   Inserimento, modifica ed eliminazione dei docenti (identificati dall'e-mail istituzionale unica appartenente al dominio `@unisa.it`).
  * Ricerca con filtro per cognome o indirizzo e-mail.
  * Eliminazione di tutte le prenotazioni associate a un docente, con richiesta di conferma preventiva.
* **🚪 Gestione Aule:**
  * Registrazione, modifica ed eliminazione delle aule (codice univoco, nome, edificio, piano, capienza).
  * Ricerca per nome, id o capienza minima.
  * Cancellazione di ogni prenotazione legata a un'aula eliminata.
* **📅 Gestione Prenotazioni (Singole e Ricorrenti):**
  * Creazione di prenotazioni singole o con ricorrenza settimanale fino a una data scelta.
  * Controllo dei conflitti: impedisce sovrapposizioni temporali sia sulla stessa aula sia sullo stesso docente.
  * Cancellazione per le prenotazioni ricorrenti: scelta tra "*Elimina singola prenotazione*" o "*tutte le future*"
  * Filtraggio per aula e/o docente.
* **🔍 Verifica Disponibilità Aule:**
  * Funzione dedicata per trovare rapidamente tutte le aule libere in una specifica data e fascia oraria.
* **💾 Persistenza & Backup Automatico:**
  * Salvataggio persistente su file CSV (`archives/`) 
  * Verifica dell'integrità dei dati all'avvio con ripristino automatico da `backup/` in caso di file danneggiati
  * Creazione backup alla chiusura del programma.

---
## 🏗️ Architettura del Software
Il progetto è costituito da quattro ``package`` che operano su strati separati; la UI non interagisce direttamente con l'archivio dati, ma comunica esclusivamente il package intermedio ``management``.

```text
src/main/java/it/unisa/diem/group25/classroomreservationsoftware/
├── App.java                 # Punto d'ingresso di JavaFX, inizializzazione storage e backup
├── model/                   # Entità di dominio (Teacher, Classroom, Reservation)
├── archive/                 # Persistenza su file CSV e salvataggio/ripristino backup
├── management/              # Intermediario tra ui e archive, gestisce i dati, conflitti e logica
└── ui/                      # Controller JavaFX, interfaccia grafica con tema personalizzato
```

---
## 🖼️ Anteprima

| **Scheda Docenti**                  | **Scheda Prenotazioni**                 | **Scheda Aule**                       |
| ----------------------------------- | --------------------------------------- | ------------------------------------- |
| ![Docenti](docs/screenshots/teachers.jpeg) | ![Prenotazioni](docs/screenshots/reservations.jpeg) | ![Aule](docs/screenshots/classrooms.jpeg) |


---
## ⌨️ Esecuzione
Il programma si può eseguire, testare e compilare tramite **Maven**. Dalla radice del repository è possibile eseguire:

```
mvn clean compile # compila
mvn test # esegue gli unit test JUnit 5
mvn clean javafx:run # avvia la UI
```

---
## ## 📖 Doxygen 
Il codice è commentato tramite Doxygen. La documentazione si può generare usando il comando `doxygen` nella radice del progetto utilizzando il file di configurazione `Doxyfile` incluso.

---
## 👥 Autori (Gruppo 25)
- Giancarlo Pardini
- Clemente Meo
- Manuel Pezzullo
- Alessandro Scarano