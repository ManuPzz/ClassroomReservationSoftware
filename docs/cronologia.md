# Cronologia delle modifiche al Design

Questo file riassume cosa è cambiato tra la **prima versione** del documento di design (`Design_old.pdf`) e la **seconda versione** (`Design.pdf`), e perché.

Per ogni modifica sono indicati:

- **Prima**: com'era nella versione 1
- **Dopo**: com'è nella versione 2
- **Perché**: la motivazione progettuale

Le motivazioni non confermate dal team sono dedotte dal confronto tra i due documenti.

---

## Indice

1. [Architettura e package](#1-architettura-e-package)
2. [Package `model`](#2-package-model)
3. [Package `ui`](#3-package-ui)
4. [Package `management`](#4-package-management)
5. [Package `archive`](#5-package-archive)
6. [Gestione degli errori e robustezza](#6-gestione-degli-errori-e-robustezza)
7. [Diagrammi di sequenza](#7-diagrammi-di-sequenza)
8. [Sezioni di discussione (coesione, accoppiamento, pattern)](#8-sezioni-di-discussione)
9. [Riepilogo rapido](#9-riepilogo-rapido)

---

## 1. Architettura e package

### 1.1 `App` in un package radice separato
- **Prima**: `App (Main)` era disegnata nello stesso riquadro del package `model`.
- **Dopo**: `App` sta nel **package radice** (`classroomreservationsoftware`), distinto dai quattro package applicativi, ed estende esplicitamente `javafx.application.Application`.
- **Perché**: `App` non è un'entità di dominio, ma il punto di ingresso che assembla tutto. Metterla in `model` era una scelta incoerente, perché contraddiceva la regola per cui `model` non dipende da nessuno. Separarla rende più chiara la struttura e migliora la coesione del package.

### 1.2 Il documento specifica che l'applicazione è JavaFX
- **Prima**: "applicazione desktop Java".
- **Dopo**: "applicazione desktop Java (JavaFX)", con `App` che estende `Application` e passa il `ServiceManager` al `MainController` tramite `init(serviceManager)`.
- **Perché**: descrizione più precisa della tecnologia e del modo in cui viene assemblato il sistema (dependency injection manuale).

### 1.3 Dipendenza della GUI da `archive` dichiarata onestamente
- **Prima**: "La GUI non conosce mai direttamente gli archivi né i file".
- **Dopo**: la GUI importa dal package `archive` **solo `ArchiveException`**, per segnalare gli errori di persistenza all'utente.
- **Perché**: l'affermazione precedente non era del tutto vera, perché i controller catturano `ArchiveException`. Il documento ora descrive ciò che il codice fa davvero, e la dipendenza è comunque minima.

---

## 2. Package `model`

### 2.1 Le entità implementano `equals` e `Comparable<T>`
- **Prima**: classi immutabili "solo costruttore e getter"; l'ordinamento era delegato a strutture dati ordinate nei manager.
- **Dopo**: `Teacher`, `Classroom` e `Reservation` ridefiniscono `equals(Object)` e implementano `Comparable<T>` con `compareTo`:
  - docenti ordinati per **cognome e nome**
  - aule ordinate per **edificio, piano e nome**
  - prenotazioni ordinate per **data e ora**
- **Perché**: l'ordine naturale è una proprietà dell'entità, quindi ha senso che sia definita lì e non sparsa nei manager. Così `ReservationsArchive` può usare un `TreeSet` e i manager ordinano le liste con un criterio unico e coerente, senza duplicare logica di ordinamento. `equals` serve per confronti e rimozioni corretti. Nel diagramma compare anche `Comparable<T>` (da `java.lang`).

---

## 3. Package `ui`

### 3.1 I controller di scheda ricevono il `ServiceManager`, non più direttamente le `...Operations`
- **Prima**: i controller avevano un costruttore con la propria interfaccia (es. `TeachersController(ops: TeacherOperations)`) e il campo `ops`.
- **Dopo**: i controller hanno un metodo `init(serviceManager)`, tengono il campo `serviceManager` e ottengono l'interfaccia che serve con `getTeacherOperations()`, `getClassroomOperations()` o `getReservationOperations()`.
- **Perché**: i controller JavaFX vengono istanziati dal caricamento dei file FXML, che richiede un costruttore senza argomenti. Per questo si inietta la dipendenza con `init(...)` invece che con il costruttore. È una modifica imposta dal framework.

### 3.2 `onCheckAvailability()` passa a `MainController`
- **Prima**: la ricerca delle aule libere era un metodo di `ReservationsController` (`openAvailabilityDialog`), che creava `AvailabilityDialogController`.
- **Dopo**: la gestisce direttamente `MainController` con `onCheckAvailability()`, che crea `AvailabilityDialogController` (relazione «creates» nel diagramma).
- **Perché**: la ricerca delle aule libere non riguarda una sola scheda, ma è un comando globale della toolbar. Spostarla nel controller principale evita di legarla alla scheda delle prenotazioni.

### 3.3 Filtro semplificato: `onFilter()`
- **Prima**: `ReservationsController` aveva `applyFilter(...)`, mentre gli altri controller non avevano un metodo equivalente nel diagramma.
- **Dopo**: tutti e tre i controller espongono `onFilter()`.
- **Perché**: coerenza tra le schede, che ora hanno lo stesso schema di metodi.

### 3.4 Rinominato `currentTab` in `activeTab`
- **Prima**: `currentTab`.
- **Dopo**: `activeTab`, aggiornato da `onTabChanged(selectedTab)`.
- **Perché**: allineamento del nome al codice effettivo, con un metodo che documenta come viene aggiornata la scheda attiva.

### 3.5 Le finestre di dialogo si creano con un metodo statico `create(...)` e validano i dati
- **Prima**: le finestre venivano istanziate con costruttori e non si descriveva la validazione.
- **Dopo**: `create(...)` statico (es. `create(classrooms, teachers)`), e le finestre controllano il formato dei dati (campi obbligatori, orari `HH:mm`, ora di fine successiva all'inizio, data di fine ricorrenza), mostrando gli errori con `DialogHelper`.
- **Perché**: la validazione di formato viene fatta subito nella finestra, quindi l'utente corregge senza uscire dal modulo. Il diagramma di sequenza CU-12 mostra questo ciclo di correzione. Il metodo statico incapsula il caricamento della vista FXML.

### 3.6 `DialogHelper` documentato in modo completo
- **Prima**: il testo elencava `showError`, `showInfo`, `showConfirm` e le costanti per la scelta di cancellazione.
- **Dopo**: il testo aggiunge anche `showRecurringDeleteChoice()`.
- **Perché**: il documento ora corrisponde al codice.

### 3.7 Nuova classe `ThemeSetter`
- **Prima**: non presente.
- **Dopo**: classe di utilità con `themeScene(scene)` nel package `ui`.
- **Perché**: serve ad applicare un file CSS alle scene. Il codice che gestisce lo stile sta in un solo punto invece di essere ripetuto in ogni finestra.

---

## 4. Package `management`

### 4.1 `ServiceManager` non è più una facciata che inoltra le chiamate
- **Prima**: `ServiceManager` **implementava** le tre interfacce `...Operations` e **delegava** ai tre manager. Nei diagrammi di sequenza ogni chiamata passava due volte (controller → `ServiceManager` → manager).
- **Dopo**: `ServiceManager` riceve nel costruttore le tre interfacce ed espone solo i getter `getTeacherOperations()`, `getClassroomOperations()` e `getReservationOperations()`. **Non implementa le interfacce e non inoltra le chiamate**: i controller invocano le operazioni direttamente sull'interfaccia ottenuta.
- **Perché**: il team ha voluto suddividere le responsabilità in componenti piccoli (atomizzazione), con un numero adeguato di interfacce. Si evitano così sia una classe monolitica che implementa tutto, sia il polo opposto di un sistema senza interfacce.
- **Nota**: nel documento il pattern viene ora chiamato "Facade / punto di accesso unico", perché la classe non è più una facciata in senso stretto.

### 4.2 `getTeachers()` e `getClassrooms()` spostati nelle interfacce giuste
- **Prima**: `ReservationOperations` forniva anche `getTeachers()` e `getClassrooms()` per popolare i menu del modulo di prenotazione.
- **Dopo**: `TeacherOperations` espone `getTeachers()` e `ClassroomOperations` espone `getClassrooms()`.
- **Perché**: Interface Segregation e coesione. Ogni interfaccia parla della propria entità; `ReservationOperations` non deve più esporre dati di altre entità. Nel CU-12 il controller ora chiede esplicitamente le due interfacce.

### 4.3 Ricerca generica per criterio
- **Prima**: metodi di filtro specifici per campo (`filterByName`, `filterByLastName`, `filterByEmail`, `filterByCode`, `filterByCapacity`, ecc.) che restituivano mappe.
- **Dopo**: `findTeachers(criterion, value)` e `findClassrooms(criterion, value)`, che restituiscono liste; per le prenotazioni `findReservations(classroom, teacher)`.
- **Perché**: un'unica operazione parametrica al posto di molti metodi quasi uguali riduce le duplicazioni e rende l'interfaccia più stabile se si aggiungono criteri.

### 4.4 Nuove query sulle prenotazioni e rimozione di metodi superflui
- **Prima**: `getReservationByTeacher`, `getReservationByClassroom`, `countReservationsOfTeacher` e `checkForClassID`.
- **Dopo**: sono sostituiti da `findReservations(classroom, teacher)` e dal conteggio `countReservationsOf(...)` in `TeacherOperations` e `ClassroomOperations`, calcolato sopra `findReservations`. `checkForClassID` non compare più.
- **Perché**: meno metodi, un solo punto di interrogazione. Il conteggio è definito nell'interfaccia dell'entità, perché serve alla GUI per la doppia conferma di cancellazione.

### 4.5 `ReservationsArchiveManager` valida l'esistenza di aula e docente
- **Prima**: il manager dipendeva solo da `ReservationsArchive`.
- **Dopo**: dipende anche da `ClassroomsArchive` e `TeachersArchive`, per verificare che aula e docente di una prenotazione esistano.
- **Perché**: l'integrità referenziale non è garantita dal modello (le associazioni sono per chiave), quindi serve un controllo esplicito in inserimento.

### 4.6 Validazione completa e assegnazione degli `id` nel manager
- **Prima**: si diceva solo che il manager verifica le sovrapposizioni.
- **Dopo**: verifica anche aula/docente registrati, ora di fine successiva all'inizio e data di termine ricorrenza valida, per **ogni occorrenza**. `id = 0` e `groupId` sono impostati da chi crea la `Reservation`, e il manager assegna gli `id` definitivi.
- **Perché**: validazione centralizzata nel livello di logica applicativa, indipendente dalla GUI.

### 4.7 Cancellazione a cascata riorganizzata
- **Prima**: `TeachersArchiveManager` delegava a `ReservationsArchiveManager.deleteByTeacher(email)`, che eliminava le prenotazioni e salvava in un'unica operazione.
- **Dopo**: `TeachersArchiveManager` trova le prenotazioni con `findReservations(null, teacher)` e le elimina **una a una** con `deleteReservation(id)`, poi rimuove il docente e salva. Lo stesso schema vale per le aule.
- **Perché**: il manager delle prenotazioni non ha più metodi dedicati a una singola entità. Si riusa l'operazione già esistente `deleteReservation(id)`, che ha già salvataggio e ripristino in caso di errore.

### 4.8 Ordinamento tramite `Comparable`
- **Prima**: "ordinamento delegato a strutture dati ordinate nei manager" (`TreeSet`/mappe ordinate).
- **Dopo**: i manager di docenti e aule ordinano le liste restituite con l'ordine naturale delle entità; `ReservationsArchive` usa un `TreeSet`.
- **Perché**: vedi 2.1. L'ordine è definito una volta sola nel modello.

---

## 5. Package `archive`

### 5.1 Rimossa `BuildingConfigReader`
- **Prima**: la classe leggeva da file di testo la mappa costante di edifici e piani per il modulo di inserimento aula (BF 2.1).
- **Dopo**: non compare più né nel diagramma né nel testo.
- **Perché**: il team ha deciso di non usare più una lista fissa di edifici, quindi la classe non serviva più ed è stata eliminata.

### 5.2 Gli archivi dichiarano `ArchiveException` nei costruttori e in `save()`
- **Prima**: la firma di `save()` era documentata, i costruttori no.
- **Dopo**: costruttori e `save()` possono lanciare `ArchiveException`; `ReservationsArchive` è esplicitamente realizzato con `TreeSet`.
- **Perché**: il caricamento dal file avviene nel costruttore, quindi può fallire; il contratto deve dirlo.

### 5.3 Errori di formato convertiti in `CorruptedArchiveException`
- **Prima**: non descritto.
- **Dopo**: righe malformate e chiavi duplicate incontrate durante la lettura diventano `CorruptedArchiveException`.
- **Perché**: un file con dati incoerenti è un archivio corrotto, e il comportamento ora è definito.

### 5.4 Avvio e chiusura dell'applicazione
- **Prima**: all'avvio verifica e ripristino; alla chiusura "App salva i dati e crea il backup".
- **Dopo**: se non esiste alcun backup valido, `App` **crea archivi vuoti e lo segnala all'utente**. Alla chiusura crea **solo il backup**, perché i dati sono già salvati a ogni operazione.
- **Perché**: copre il caso limite del primo avvio o della perdita totale dei dati, e allinea il documento al salvataggio ad ogni modifica (che è la scelta più sicura contro crash).

---

## 6. Gestione degli errori e robustezza

### 6.1 Rollback in memoria se `save()` fallisce
- **Prima**: se il salvataggio falliva, non era descritto cosa succedeva allo stato in memoria.
- **Dopo**: i manager ripristinano lo stato precedente (tolgono le occorrenze appena aggiunte, reinseriscono gli elementi eliminati) e rilanciano `ArchiveException`.
- **Perché**: soddisfa RNF 1.4. Senza rollback, memoria e file potrebbero divergere, e l'utente vedrebbe come eseguita un'operazione non persistita.

### 6.2 I controller catturano `ManagementException` e `ArchiveException`
- **Prima**: si parlava solo di eccezioni di logica.
- **Dopo**: entrambe le gerarchie sono gestite dai controller con `DialogHelper.showError`.
- **Perché**: ora le operazioni possono fallire anche per motivi di I/O.

### 6.3 Errore "Nessuna selezione"
- **Prima**: non descritto.
- **Dopo**: `onDelete()` senza riga selezionata mostra l'errore «Nessuna selezione».
- **Perché**: copre il caso d'uso mancante di una cancellazione senza elemento selezionato.

---

## 7. Diagrammi di sequenza

Tutti e tre i diagrammi sono stati ridisegnati (nuovo stile, più dettagliato), non solo ritoccati.

| Aspetto | Prima | Dopo |
|---|---|---|
| Ruolo di `ServiceManager` | Inoltra le chiamate a due livelli | Fornisce solo l'interfaccia (`ops`) |
| Dettaglio | Messaggi sintetici ("aggiunge e salva") | Messaggi numerati, ritorni e auto-chiamate esplicite |
| Frammenti | `opt`/`alt` semplici | `loop`, `opt`, `alt` annidati con guardie |
| Errori | Un solo ramo di eccezione | Eccezioni e rollback del salvataggio |
| Precondizioni | Assenti | Riportate sotto il titolo |

### 7.1 CU-12, inserimento prenotazione
- Compaiono le lifeline `ClassroomsArchiveManager` e `TeachersArchiveManager`, perché le liste per i menu vengono lette da lì.
- Il ciclo di correzione dati non validi in `ReservationDialogController` (IU 5.2) è esplicito.
- Il manager valida aula, docente e dati, poi controlla le sovrapposizioni **per ogni data della serie**.
- Se `save()` fallisce, le occorrenze aggiunte vengono tolte.

### 7.2 CU-13, cancellazione prenotazione
- Aggiunto il ramo `CANCEL` nella scelta per le prenotazioni ricorrenti.
- Aggiunta la gestione di `ManagementException` / `ArchiveException` con ripristino dei dati.
- Aggiunta la precondizione "riga selezionata".

### 7.3 CU-03, cancellazione docente
- Il conteggio passa da `TeachersArchiveManager` a `ReservationsArchiveManager` con `findReservations(null, teacher)`.
- Cascata con `loop` sulle prenotazioni del docente (`deleteReservation` per ciascuna).
- Se `save()` dell'archivio docenti fallisce, il docente viene reinserito.
- La doppia conferma avviene solo se il docente ha prenotazioni (BF 1.2).

**Perché**: i diagrammi precedenti nascondevano parte del comportamento reale. Ora seguono il codice e rendono visibili gestione degli errori e rollback.

---

## 8. Sezioni di discussione

- **Paragrafo 4 (Altri diagrammi)**: da "diagrammi delle classi dei quattro package" a "il diagramma delle classi", perché ora il diagramma è uno solo e completo.
- **Paragrafo 5.2 (Accoppiamento)**: riscritto attorno al `ServiceManager` come punto di accesso e all'unica dipendenza della GUI da `ArchiveException`. Rimosso il riferimento alla "facciata che nasconde i manager".
- **Paragrafo 5.4 (Pattern)**: "Facade" diventa "Facade / punto di accesso unico", coerente con 4.1.
- **Paragrafo 5.5 (Errori)**: aggiunto il ripristino dello stato in memoria quando il salvataggio fallisce.
- **Paragrafo 5.1 (Coesione)**: le entità ora contengono "dati, accessori e confronto"; i controller gestiscono "una sola scheda o finestra".

---

## 9. Riepilogo rapido

| # | Modifica | Motivo principale |
|---|---|---|
| 1 | `App` in package radice | Coesione, `model` indipendente |
| 2 | Dichiarata dipendenza da `ArchiveException` | Documento fedele al codice |
| 3 | `equals` + `Comparable` nelle entità | Ordine naturale in un unico posto |
| 4 | `init(serviceManager)` nei controller | Vincolo di JavaFX/FXML |
| 5 | `onCheckAvailability()` in `MainController` | Comando globale, non di una scheda |
| 6 | `ThemeSetter` aggiunta | Applicare il CSS in un solo punto |
| 7 | `ServiceManager` senza inoltro | Atomizzazione e interfacce mirate |
| 8 | `getTeachers`/`getClassrooms` nelle interfacce proprie | Interface Segregation |
| 9 | `findX(criterion, value)` generico | Meno metodi quasi identici |
| 10 | Rimossi `checkForClassID` e metodi per entità | Semplificazione |
| 11 | Validazione e assegnazione `id` nel manager | Logica centralizzata |
| 12 | Cascata via `deleteReservation(id)` | Riuso di operazione già sicura |
| 13 | Rimossa `BuildingConfigReader` | Edifici non più fissi |
| 14 | Rollback in memoria se `save()` fallisce | RNF 1.4 |
| 15 | Archivi vuoti se manca un backup valido | Gestione primo avvio |
| 16 | Diagrammi di sequenza ridisegnati | Aderenza al comportamento reale |
