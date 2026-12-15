# Specifica dei Requisiti Software
### Applicazione per la prenotazione delle aule di ateneo

---

## Indice

- **1. [Prefazione](#1-prefazione)**
   * 1.1 [Introduzione e Scopo del Documento](#11-introduzione-e-scopo-del-documento)
   * 1.2 [Attori del Sistema](#12-attori-del-sistema)
   * 1.3 [Obiettivi del Sistema](#13-obiettivi-del-sistema)
- **2. [Glossario](#2-glossario)**
   * 2.1 [Definizione dei termini d'uso comune](#21-definizione-dei-termini-duso-comune)
   * 2.2 [Sigle utilizzate nel file](#22-sigle-utilizzate-nel-file)
- **3. [Requisiti dell'utente](#3-requisiti-dellutente)**
   * 3.1 [Descrizione generale dei requisiti](#31-descrizione-generale-dei-requisiti)
   * 3.2 [Funzionalità di alto livello](#32-funzionalità-di-alto-livello)
   * 3.3 [Vincoli generali dell'utente](#33-vincoli-generali-dellutente)
- **4. [Requisiti funzionali](#4-requisiti-funzionali)**
   * 4.1 [Funzionalità individuali](#41-funzionalità-individuali)
   * 4.2 [Business flow](#42-business-flow)
   * 4.3 [Esigenza dei dati](#43-esigenza-dei-dati)
   * 4.4 [Caratteristiche della IU](#44-caratteristiche-della-iu)
   * 4.5 [Tabella dei requisiti funzionali](#45-tabella-dei-requisiti-funzionali)
- **5. [Requisiti non funzionali](#5-requisiti-non-funzionali)**
   * 5.1 [Tabella dei Requisiti non Funzionali](#51-tabella-dei-requisiti-non-funzionali)
- **6. [Casi d'uso](#6-casi-duso)**
   * 6.1 [Descrizione dei casi d'uso](#61-descrizione-dei-casi-duso)
- **7. [Diagramma dei casi d'uso](#7-diagramma-dei-casi-duso)**
   * 7.1 [Diagramma UML](#71-diagramma-uml)
- **8. [Matrice di tracciabilità](#8-matrice-di-tracciabilità)**
   * 8.1 [Matrice di tracciabilità](#81-matrice-di-tracciabilità)

---

## 1. Prefazione

### 1.1 Introduzione e Scopo del Documento

Il seguente documento costituisce la Specifica dei Requisiti Software (SRS) per lo sviluppo di un'applicazione desktop Java che implementa un sistema dotato di GUI (Interfaccia Grafica), finalizzata alla gestione logistica e alla prenotazione delle aule universitarie di un dipartimento di ateneo.

Lo scopo è quello di fornire al personale amministrativo uno strumento affidabile e di facile utilizzo per:

- Mantenere aggiornato l'elenco dei docenti di dipartimento.
- Configurare l'archivio delle aule disponibili.
- Gestire il ciclo di vita delle prenotazioni (inserimento, visualizzazione ed eliminazione), sia per singoli eventi che per prenotazioni ricorrenti.
- Garantire la persistenza locale permanente di tutti i dati su file, preservando le informazioni tra sessioni d'uso successive e prevenendo la perdita accidentale di dati.

Il documento mira a formalizzare i requisiti funzionali, i requisiti non funzionali, i casi d'uso e le esigenze sui dati che guideranno le successive fasi di sviluppo del software.

### 1.2 Attori del Sistema

In accordo con i vincoli del progetto, l'applicazione è intesa come sistema a singolo utente che opera su una postazione desktop locale. È quindi previsto un unico attore primario:

**Utente:** Rappresenta l'amministratore incaricato di gestire l'allocazione delle aule. Interagisce direttamente con la GUI per censire risorse, pianificare attività e ricercare aule libere in determinate fasce orarie.

### 1.3 Obiettivi del Sistema

L'obiettivo dell'applicazione è automatizzare il processo di gestione delle aule, eliminando i margini di errore tipici di una gestione manuale o cartacea. In particolare, il sistema si pone tre obiettivi primari:

1. **Prevenzione dei conflitti di allocazione (Non-Sovrapposizione):** Il software deve verificare e garantire l'assenza di sovrapposizioni orarie:
   - a. *Vincolo sull'aula:* una stessa aula non può essere assegnata a due o più attività differenti nella stessa fascia oraria.
   - b. *Vincolo sul docente:* uno stesso docente non può risultare impegnato in aule diverse nella stessa fascia oraria.

2. **Efficienza nel consultare e pianificare:** Rapidità nell'interrogare l'archivio locale per individuare aule disponibili secondo diversi criteri temporali e/o di capienza e registrazione agevole di prenotazioni ricorrenti.

3. **Integrità, robustezza e persistenza dei dati:** Assicurare che lo stato del sistema sia salvaguardato con salvataggi e caricamenti da file locale, gestendo in sicurezza le eccezioni di I/O e garantendo all'utente un riscontro visivo sul successo o fallimento delle operazioni eseguite.

---

## 2. Glossario

### 2.1 Definizione dei termini d'uso comune

- **Sovrapposizione temporale:** Condizione in cui si verifica almeno una delle seguenti situazioni:
  - Due o più prenotazioni assegnate alla stessa aula hanno orari che si sovrappongono.
  - Uno stesso docente risulta assegnato contemporaneamente a più aule distinte nella medesima fascia oraria.

- **Aula disponibile:** Aula per la quale non è presente alcuna prenotazione sovrapposta all'intervallo temporale desiderato.

- **Docente responsabile:** Il docente associato a una prenotazione.

- **Docente registrato:** Docente i cui dati (nome, cognome ed e-mail istituzionale) sono stati inseriti nell'archivio e che risulta quindi selezionabile come docente responsabile di una prenotazione.

- **Capienza minima:** Numero minimo di posti che un'aula deve avere per soddisfare il criterio di capienza specificato dall'utente durante la ricerca tramite filtro.

- **Intervallo temporale:** Periodo delimitato da una data e/o un'ora iniziale e una finale selezionati dall'utente.

- **Archivio:** Insieme dei dati relativi ad aule, docenti e prenotazioni gestiti e conservati dal sistema.

- **Elenco:** Dati relativi a docenti, aule e prenotazioni visualizzati a schermo.

- **Occorrenza:** Singola realizzazione di una prenotazione ricorrente in una specifica data e fascia oraria.

- **Prenotazione ricorrente:** Prenotazione che si ripete settimanalmente fino alla data di termine stabilita.

- **Prenotazione singola:** Prenotazione riferita a una sola data, senza ripetizione settimanale.

- **Dati non validi:** Dati inseriti dall'utente che non rispettano i criteri di coerenza richiesti dal sistema.

- **Filtro:** Criterio utilizzato per restringere l'insieme delle prenotazioni visualizzate, ad esempio in base all'aula o al docente.

- **Attività:** Evento didattico o altra attività per la quale viene effettuata una prenotazione di un'aula.

- **Tipo di attività:** Categoria a cui appartiene l'attività prenotata, secondo le tipologie previste dal sistema.

- **Data di termine:** Data entro la quale si ripetono le occorrenze di una prenotazione ricorrente.

- **Identificativo dell'aula:** Codice univoco utilizzato per identificare un'aula all'interno del sistema.

- **E-mail istituzionale:** Indirizzo e-mail associato a un docente e utilizzato per identificarlo univocamente nel sistema.

### 2.2 Sigle utilizzate nel file

| Sigla | Significato |
|-------|-------------|
| BF | Business Flow |
| ED | Esigenze Dati |
| FI | Funzionalità Individuali |
| IU | Interfaccia Utente |
| RNF | Requisiti Non Funzionali |
| CU | Caso d'Uso |

---

## 3. Requisiti dell'utente

### 3.1 Descrizione generale dei requisiti

Il programma deve poter gestire i docenti, le aule e le relative prenotazioni per un dipartimento universitario. I dati che il programma deve poter gestire sono i seguenti:

- Per ogni docente deve essere registrato il nome, il cognome e l'e-mail istituzionale.
- Per ogni aula deve essere registrato un codice identificativo, il nome, l'edificio, il piano e la capienza.
- Per ogni prenotazione deve essere registrata l'aula prenotata, il docente responsabile, il tipo di attività che sarà svolta, la denominazione dell'attività, data e ora di inizio e di fine e un'eventuale ricorrenza settimanale con la relativa data di termine.

### 3.2 Funzionalità di alto livello

L'applicazione deve avere le seguenti funzionalità:

- Poter inserire, modificare e cancellare i dati delle aule.
- Poter inserire, modificare e cancellare i dati dei docenti.
- Poter visualizzare un elenco con tutte le aule registrate.
- Poter visualizzare un elenco dei docenti registrati ordinato per cognome e nome.
- Deve essere possibile cercare un'aula filtrando l'elenco per nome, codice o capienza minima.
- Deve essere possibile cercare un docente per cognome o e-mail.
- Deve essere possibile la ricerca delle aule disponibili per una determinata data e fascia oraria.
- Deve essere possibile inserire una prenotazione a prescindere dal fatto che sia una prenotazione singola o a ricorrenza settimanale.
- Deve essere possibile visualizzare le prenotazioni in ordine di data e ora.
- Deve essere possibile filtrare l'elenco delle prenotazioni per aula o docente.
- Deve essere possibile la cancellazione di una singola prenotazione o di tutte le prenotazioni future di una serie ricorrente.

### 3.3 Vincoli generali dell'utente

L'applicazione è soggetta ai seguenti vincoli:

- **Interfaccia grafica:** La gestione dei dati, la visualizzazione e la ricerca delle aule, dei docenti e delle prenotazioni è effettuata mediante un'interfaccia grafica intuitiva.
- **Sovrapposizione delle prenotazioni:** Non deve essere possibile avere un'aula prenotata contemporaneamente da più docenti, così come non deve essere possibile avere un docente contemporaneamente in più aule.
- **Persistenza dei dati:** I dati raccolti relativi ai docenti, alle aule e alle prenotazioni devono essere salvati su file.

---

## 4. Requisiti funzionali

### 4.1 Funzionalità individuali

**FI 1:** L'utente deve poter visualizzare e gestire le informazioni relative ai docenti registrati.

- **FI 1.1:** L'utente deve poter registrare un nuovo docente specificando le informazioni nei campi obbligatori.
- **FI 1.2:** L'utente deve poter modificare un docente già inserito, modificando le informazioni specificate nei campi obbligatori.
- **FI 1.3:** L'utente deve poter eliminare un docente registrato tra i presenti. Se il docente è presente in una prenotazione, anch'essa verrà eliminata di conseguenza.
- **FI 1.4:** L'utente deve poter visualizzare un elenco dei docenti registrati.
- **FI 1.5:** L'utente deve poter filtrare i docenti registrati per cognome o e-mail istituzionale.

**FI 2:** L'utente deve poter visualizzare e gestire le informazioni relative alle aule registrate.

- **FI 2.1:** L'utente deve poter registrare una nuova aula specificando le informazioni dei campi obbligatori.
- **FI 2.2:** L'utente deve poter modificare un'aula già inserita, modificando le informazioni specificate nei campi obbligatori.
- **FI 2.3:** L'utente deve poter eliminare un'aula presente nell'archivio. Se l'aula è presente in una prenotazione, anch'essa verrà eliminata di conseguenza.
- **FI 2.4:** L'utente deve poter visualizzare un elenco delle aule.
- **FI 2.5:** L'utente deve poter filtrare le aule per nome, codice o capienza minima.

**FI 3:** L'utente deve poter visualizzare e gestire le prenotazioni effettuate.

- **FI 3.1:** L'utente deve poter registrare nuove prenotazioni con il vincolo di non poter sovrapporre altre prenotazioni già registrate e di non coinvolgere docenti già occupati in altre aule, specificando la fascia oraria insieme alle altre informazioni obbligatorie.
  - **FI 3.1.1:** L'utente può specificare un campo non obbligatorio di ricorrenza settimanale allo scopo di specificare che tale prenotazione va replicata per ogni giorno settimanale corrispondente fino a una data obbligatoriamente specificata.
- **FI 3.2:** L'utente deve poter eliminare eventuali prenotazioni indesiderate o non più necessarie.
- **FI 3.3:** L'utente deve poter visualizzare le prenotazioni effettuate ordinate per data e ora (dalla più prossima alla più lontana).
- **FI 3.4:** L'utente deve poter filtrare le prenotazioni effettuate per aula o docente.
- **FI 3.5:** Consente all'utente di individuare le aule disponibili per un determinato giorno a una specifica fascia oraria.

### 4.2 Business flow

**BF 1 – Gestione docente:** La gestione dei docenti rimane salvata su file testuale e influenza i dati inseribili nei campi obbligatori delle prenotazioni.

- **BF 1.1 – Inserimento docente:** L'utente provvede a inserire un nuovo docente nell'archivio specificando i dati obbligatori. Una volta inserito un nuovo docente, questo viene salvato localmente su file testuale in modo che tale inserimento permanga nell'archivio dei docenti indipendentemente dalla sessione aperta. I docenti inseriti sono poi successivamente selezionabili come dati nei campi obbligatori per le prenotazioni.
- **BF 1.2 – Rimozione docente:** L'utente provvede alla rimozione di un docente. Una volta rimosso, questo viene definitivamente eliminato sia dal file testuale che dalla sessione corrente; di conseguenza non è più selezionabile nel campo obbligatorio per le prenotazioni. Se ci sono prenotazioni che hanno come docente responsabile proprio quello che sta per essere rimosso, allora anche la prenotazione in questione viene eliminata (dopo aver chiesto una conferma aggiuntiva all'utente).

**BF 2 – Gestione aule:** La gestione delle aule rimane salvata su file testuale e influenza i dati inseribili nei campi obbligatori delle prenotazioni.

- **BF 2.1 – Inserimento aula:** L'utente provvede all'inserimento di una nuova aula specificando l'edificio, il piano e gli altri campi obbligatori. Gli edifici (con i loro piani corrispondenti) disponibili inseribili sono memorizzati in un file di testo e rimangono come parametro costante che non può essere modificato tramite le funzionalità offerte dall'applicazione. Le aule inserite vengono poi salvate su file di testo e rimangono preservate indipendentemente dalla sessione aperta, e sono poi selezionabili come dati nei campi obbligatori per le prenotazioni.
- **BF 2.2 – Rimozione aula:** L'utente provvede alla rimozione di un'aula. Una volta rimossa un'aula, questa viene definitivamente eliminata sia dal file testuale che dalla sessione corrente; di conseguenza non è più selezionabile nel campo obbligatorio per le prenotazioni. Se ci sono prenotazioni che hanno come aula proprio quella che sta per essere rimossa, allora anche la prenotazione in questione viene eliminata (dopo aver chiesto una conferma aggiuntiva all'utente).

**BF 3 – Gestione prenotazioni:** La gestione delle prenotazioni è vincolata dalla condizione che non vi siano sovrapposizioni temporali tra prenotazioni relative alla stessa aula, né tra prenotazioni assegnate allo stesso docente. Le prenotazioni vengono salvate su file testuale.

- **BF 3.1 – Inserimento prenotazione:** L'utente provvede a inserire una nuova prenotazione specificando i campi obbligatori e con il vincolo di evitare le sovrapposizioni con altre prenotazioni già inserite ed evitare di coinvolgere docenti già occupati nella fascia oraria specificata. Le prenotazioni inserite vincolano future altre prenotazioni in modo da evitare che si sovrappongano e/o prevedano la presenza di un docente contemporaneamente in più aule. Le prenotazioni vengono salvate su file testuale e rimangono preservate indipendentemente dalla sessione aperta.
- **BF 3.2 – Rimozione prenotazione:** L'utente provvede alla rimozione di una prenotazione. Una volta rimossa, questa viene definitivamente eliminata sia dal file testuale che dalla sessione corrente; pertanto non vincola più l'inserimento di altre prenotazioni sulla sovrapposizione della fascia oraria e la presenza duplice di un docente.

### 4.3 Esigenza dei dati

**ED 1 – Docenti registrati (struttura):**

- ED 1.1: Nome (testuale).
- ED 1.2: Cognome (testuale).
- ED 1.3: Indirizzo e-mail (testuale, univoco).

**ED 2 – Aule registrate (struttura):**

- ED 2.1: Codice identificativo (numerico, univoco).
- ED 2.2: Nome (testuale).
- ED 2.3: Edificio (testuale).
- ED 2.4: Piano dell'edificio (numerico).
- ED 2.5: Capienza (numerico).

**ED 3 – Prenotazioni registrate (struttura):**

- ED 3.1: Codice identificativo aula prenotata (numerico).
- ED 3.2: E-mail docente responsabile (testuale).
- ED 3.3: Denominazione dell'attività svolta (testuale).
- ED 3.4: Tipo di attività svolta (testuale).
- ED 3.5: Data della prenotazione (data).
- ED 3.6: Ora di inizio (ora).
- ED 3.7: Ora di fine (ora).
- ED 3.8: Ricorrenza settimanale (booleano, facoltativa).
  - ED 3.8.1: Data di termine (data).

### 4.4 Caratteristiche della IU

L'applicazione fornisce un'interfaccia grafica per consentire all'utente di gestire i dati con semplicità ed efficienza e una visualizzazione chiara dei dati inseriti.

**IU 1 – Layout della finestra:**

- **IU 1.1 – Struttura a schede:** L'interfaccia è divisa in schede, ognuna contenente un elenco di Aule, Docenti e Prenotazioni.
- **IU 1.2 – Toolbar:** L'interfaccia deve mostrare costantemente a schermo una barra dei comandi con pulsanti per effettuare rapidamente le operazioni sugli elementi contestuali della scheda attiva, cioè:
  - Inserimento.
  - Eliminazione.
  - Modifica.
  - Consultazione delle informazioni.
- **IU 1.3 – Navigazione diretta:** Il passaggio da una scheda all'altra deve avvenire con un singolo click del mouse, preservando lo stato corrente dei filtri impostati e la selezione attiva all'interno di ciascuna vista.

**IU 2 – Interfaccia di gestione docenti:**

- **IU 2.1 – Tabella:** La scheda docenti contiene una tabella che elenca tutti i docenti registrati, ordinati per cognome e nome, con colonne che contengono: Cognome, Nome ed E-mail istituzionale.
- **IU 2.2 – Ricerca e Filtro:** Sopra la tabella è presente una barra di ricerca con un pulsante "Filtro" a menù a tendina, che permette di scegliere il criterio di ricerca (Cognome oppure E-mail istituzionale), e un campo di testo in cui inserire il valore da cercare. L'elenco dei docenti viene filtrato mostrando solo i docenti che corrispondono al criterio selezionato. Se nessun docente corrisponde, viene mostrato un messaggio che informa che la ricerca non ha prodotto risultati.
- **IU 2.3 – Form acquisizione dati docente:** Il sistema fornisce una finestra di dialogo per l'inserimento o la modifica dei docenti con caselle per inserire Nome, Cognome ed e-mail (con validazione del formato e suffisso corretto) e pulsanti espliciti per confermare e annullare l'azione.
- **IU 2.4 – Controlli di riga:** Per ogni docente nella tabella deve essere possibile (tramite menu o pulsanti dedicati) la modifica o l'eliminazione del record.

**IU 3 – Interfaccia di gestione aule:**

- **IU 3.1 – Tabella Elenco Aule:** Nella scheda "Aule" va mostrato un elenco di tutte le aule registrate. Per ogni riga vanno mostrate: Codice Identificativo, Nome, Edificio, Piano e Capienza.
- **IU 3.2 – Filtri e ricerca:** La zona superiore della vista aule comprende i controlli per filtrare l'elenco.
- **IU 3.3 – Acquisizione dati aula:** Form di inserimento con caselle di testo libero per: Identificativo univoco, Nome dell'aula, Capienza; menù a tendina per Edificio e Piano, con valori scelti tra quelli censiti; e tasti per Confermare o Annullare l'azione.
- **IU 3.4 – Controlli di riga per Aule:** Quando si seleziona un'aula dall'elenco, l'interfaccia abilita i comandi di modifica ed eliminazione di quella risorsa.

**IU 4 – Interfaccia di gestione prenotazioni:**

- **IU 4.1 – Vista prenotazioni:** Nella scheda "Prenotazioni" viene mostrato l'elenco delle prenotazioni registrate, ordinate dalla data più prossima a quella più lontana, mostrando: Data, Fascia Oraria (Inizio – Fine), Aula, Docente Responsabile, Tipo di Attività, Denominazione.
- **IU 4.2 – Filtro prenotazioni:** Sono a disposizione una serie di controlli per restringere l'elenco delle prenotazioni con:
  - Filtro per Aula.
  - Filtro per Docente.
- **IU 4.3 – Verifica di aule libere:** Una sezione o un pulsante dedicato che apre un modulo in cui l'utente inserisce una data, un'ora di inizio e di fine, restituendo a video l'elenco delle sole aule libere in quell'intervallo.
- **IU 4.4 – Registrazione prenotazione:** Il modulo per registrare una generica prenotazione è guidato nel seguente modo:
  - Menù a tendina per selezionare l'Aula.
  - Menù a tendina per il Docente responsabile.
  - Menù a tendina per il tipo di attività.
  - Casella di testo per il Nome.
  - Controlli per inserire Data e Ora di inizio e fine.
  - Spunta per la ricorrenza settimanale che, se spuntata, abilita un campo obbligatorio per inserire la data di termine della ricorrenza.
  - Pulsanti di conferma e annullamento.
- **IU 4.5 – Cancellazione prenotazioni:** L'interfaccia deve gestire il caso in cui la prenotazione sia ricorrente, proponendo la scelta di eliminare la singola prenotazione oppure tutte le occorrenze future.

**IU 5 – Notifiche e finestre di dialogo:**

- **IU 5.1 – Conferma per azioni distruttive:** Qualsiasi richiesta di cancellazione deve far comparire una finestra di dialogo di conferma, evitando eliminazioni accidentali.
- **IU 5.2 – Notifica di errore:** In caso di violazioni (es. aula già occupata in quella fascia oraria o campi obbligatori mancanti), l'interfaccia deve mostrare una finestra di errore esplicativa senza provocare blocchi anomali del software.
- **IU 5.3 – Messaggi di successo:** Al completamento di inserimenti, modifiche o cancellazioni, l'interfaccia mostra una finestra informativa di conferma dell'aggiornamento dell'archivio.

### 4.5 Tabella dei requisiti funzionali

| ID | Descrizione | Priorità | Verifica |
|----|-------------|---|----------------|
| **FI 1** | **Gestione dei docenti** | | |
| FI 1.1 | Registrazione docenti | ALTA | I docenti vengono correttamente registrati. |
| FI 1.2 | Modifica docenti | BASSA | I docenti vengono correttamente modificati nell'archivio. |
| FI 1.3 | Eliminazione docenti | ALTA | I docenti vengono definitivamente eliminati dall'archivio. |
| FI 1.4 | Visualizzazione docenti | ALTA | I docenti registrati vengono correttamente visualizzati. |
| FI 1.5 | Filtraggio docenti | MEDIA | I docenti visualizzati possono essere filtrati per i campi specificati. |
| **FI 2** | **Gestione delle aule** | | |
| FI 2.1 | Registrazione aule | ALTA | Le aule vengono correttamente registrate. |
| FI 2.2 | Modifica aule | BASSA | Le aule nell'archivio vengono correttamente modificate. |
| FI 2.3 | Eliminazione aule | ALTA | Le aule nell'archivio vengono definitivamente eliminate. |
| FI 2.4 | Visualizzazione aule | ALTA | Le aule registrate vengono correttamente visualizzate. |
| FI 2.5 | Filtraggio aule | MEDIA | Le aule registrate vengono correttamente filtrate per i campi specificati. |
| **FI 3** | **Gestione prenotazioni** | | |
| FI 3.1 | Registrazione prenotazioni | ALTA | Le prenotazioni vengono correttamente registrate. |
| FI 3.1.1 | Ricorrenza settimanale | MEDIA | Le prenotazioni vengono replicate nelle settimane e nel giorno settimanale corrispondente fino alla data specificata. |
| FI 3.2 | Eliminazione prenotazioni | ALTA | Le prenotazioni nell'archivio vengono definitivamente eliminate. |
| FI 3.3 | Visualizzazione prenotazioni | ALTA | Le prenotazioni registrate vengono correttamente visualizzate. |
| FI 3.4 | Filtraggio prenotazioni | MEDIA | Le prenotazioni registrate vengono correttamente filtrate per i campi specificati. |
| FI 3.5 | Ricerca aule libere | MEDIA | Le aule che non risultano prenotate vengono correttamente visualizzate. |
| **BF 1** | **Gestione docente** | | |
| BF 1.1 | Inserimento docente | ALTA | Il docente è disponibile a essere inserito in una prenotazione e rimane preservato nelle sessioni successive. |
| BF 1.2 | Rimozione docente | ALTA | Il docente non è più disponibile nelle prenotazioni dalla sessione corrente. |
| **BF 2** | **Gestione aula** | | |
| BF 2.1 | Inserimento aula | ALTA | L'aula è disponibile a essere prenotata e rimane preservata nelle sessioni successive. |
| BF 2.2 | Rimozione aula | ALTA | L'aula non è più disponibile a essere prenotata dalla sessione corrente. |
| **BF 3** | **Gestione prenotazione** | | |
| BF 3.1 | Inserimento prenotazione | ALTA | La prenotazione inserita viene correttamente visualizzata e impedisce sovrapposizioni. |
| BF 3.2 | Rimozione prenotazione | ALTA | La prenotazione non è più visualizzabile dalla sessione corrente. |
| **ED 1** | **Docente registrato** | | |
| ED 1.1 | Nome docente | MEDIA | Non verificabile. |
| ED 1.2 | Cognome docente | MEDIA | Non verificabile. |
| ED 1.3 | Indirizzo e-mail docente | ALTA | Non verificabile. |
| **ED 2** | **Aula registrata** | | |
| ED 2.1 | Codice identificativo aula | ALTA | Non verificabile. |
| ED 2.2 | Nome dell'aula | MEDIA | Non verificabile. |
| ED 2.3 | Edificio dell'aula | MEDIA | Non verificabile. |
| ED 2.4 | Piano dell'aula | MEDIA | Non verificabile. |
| ED 2.5 | Capienza dell'aula | MEDIA | Non verificabile. |
| **ED 3** | **Prenotazione registrata** | | |
| ED 3.1 | Codice identificativo aula prenotata | ALTA | Non verificabile. |
| ED 3.2 | E-mail docente responsabile | ALTA | Non verificabile. |
| ED 3.3 | Nome dell'attività da svolgere | MEDIA | Non verificabile. |
| ED 3.4 | Tipo di attività da svolgere | MEDIA | Non verificabile. |
| ED 3.5 | Giorno dell'attività | ALTA | Non verificabile. |
| ED 3.6 | Ora di inizio dell'attività | ALTA | Non verificabile. |
| ED 3.7 | Ora di fine dell'attività | ALTA | Non verificabile. |
| ED 3.8 | Ricorrenza settimanale | MEDIA | Non verificabile. |
| ED 3.8.1 | Data di termine | ALTA | Non verificabile. |
| **IU 1** | **Layout interfaccia** | | |
| IU 1.1 | Struttura a schede | ALTA | La finestra presenta una vista a schede dei diversi record. |
| IU 1.2 | Toolbar | ALTA | La finestra dispone di una toolbar. |
| IU 1.3 | Navigazione | ALTA | La finestra consente una navigazione tra le schede. |
| **IU 2** | **Interfaccia docenti** | | |
| IU 2.1 | Tabella docenti | ALTA | La finestra dispone di una vista dei docenti nell'ordinamento richiesto. |
| IU 2.2 | Filtraggio docenti | MEDIA | La vista dei docenti dispone di una funzione per filtrare i docenti secondo i dati richiesti. |
| IU 2.3 | Aggiunta docente | ALTA | L'applicazione dispone di una finestra di dialogo per l'aggiunta di nuovi docenti. |
| IU 2.4 | Controlli docenti | MEDIA | Le entità della vista dei docenti dispongono di pulsanti contestuali per i controlli richiesti. |
| **IU 3** | **Interfaccia aule** | | |
| IU 3.1 | Tabella aule | ALTA | La finestra dispone di una vista delle aule nell'ordine richiesto dall'utente. |
| IU 3.2 | Filtraggio aule | MEDIA | La vista delle aule dispone di una funzione per filtrare le aule secondo i dati richiesti. |
| IU 3.3 | Aggiunta aula | ALTA | L'applicazione dispone di una finestra di dialogo per l'aggiunta di nuove aule. |
| IU 3.4 | Controlli aule | MEDIA | Le entità della vista delle aule dispongono di pulsanti contestuali per i controlli richiesti. |
| **IU 4** | **Interfaccia prenotazioni** | | |
| IU 4.1 | Tabella prenotazioni | ALTA | La finestra dispone di una vista delle prenotazioni nell'ordinamento richiesto. |
| IU 4.2 | Filtraggio prenotazioni | MEDIA | La vista delle prenotazioni dispone di una funzione per filtrare le prenotazioni secondo i dati richiesti. |
| IU 4.3 | Verifica disponibilità aule | MEDIA | L'applicazione dispone di una finestra che permette di visualizzare le aule disponibili in una fascia oraria indicata. |
| IU 4.4 | Aggiunta prenotazione | ALTA | L'applicazione dispone di una finestra di dialogo per l'aggiunta di nuove prenotazioni. |
| IU 4.5 | Cancellazione prenotazione | ALTA | Le entità della vista delle prenotazioni dispongono di pulsanti contestuali per l'eliminazione di una prenotazione. |
| **IU 5** | **Finestre di dialogo** | | |
| IU 5.1 | Conferma azioni distruttive | MEDIA | L'applicazione mostra una finestra di dialogo prima di compiere qualsiasi azione distruttiva. |
| IU 5.2 | Notifica di errore | BASSA | L'applicazione mostra una finestra di dialogo contenente un messaggio che descrive l'errore verificatosi. |
| IU 5.3 | Messaggi di successo | BASSA | L'interfaccia mostra correttamente la finestra informativa sull'aggiornamento dell'archivio. |

---

## 5. Requisiti non funzionali

**RNF 1 – Affidabilità ed integrità dei dati**

- **RNF 1.1 – Persistenza dei dati:** L'applicazione deve salvare su file locale i dati relativi ad aule, docenti e prenotazioni, rendendoli disponibili anche dopo la chiusura e la successiva riapertura del programma.
- **RNF 1.2 – Integrità dei dati:** L'applicazione deve garantire che le operazioni di inserimento, modifica e cancellazione non producano dati incoerenti e che le modifiche siano riportate correttamente nell'archivio.
- **RNF 1.3 – Backup e ripristino dei dati:** L'applicazione deve creare automaticamente una copia di backup dell'archivio alla chiusura del programma.
- **RNF 1.4 – Ripristino dei dati:** In caso di corruzione dell'archivio principale o di un errore che ne impedisca la lettura, l'applicazione deve verificare la disponibilità e l'integrità del backup e, se valido, tentare di ripristinare l'archivio a partire da esso, informando l'utente dell'esito dell'operazione. Qualora il ripristino non sia possibile, l'applicazione deve informare l'utente senza dichiarare il recupero dei dati come completato.

**RNF 2 – Usabilità**

- **RNF 2.1 – Usabilità dell'interfaccia grafica (GUI):** L'applicazione deve fornire un'interfaccia grafica (GUI) lineare e intuitiva, che consenta all'utente, anche senza esperienza precedente nell'utilizzo del sistema, di individuare facilmente le funzionalità disponibili.

**RNF 3 – Vincoli tecnologici**

- **RNF 3.1 – Linguaggio di programmazione e sistema di build:** Il sistema deve essere sviluppato in linguaggio Java e il progetto deve essere configurato tramite Apache Maven, in modo da consentire la compilazione e l'esecuzione dell'applicazione attraverso gli strumenti di build forniti.

### 5.1 Tabella dei Requisiti non Funzionali

| ID | Descrizione | Priorità | Verifica |
|----|----------|---|----------------|
| **RNF 1** | **Affidabilità e integrità dati** | | |
| RNF 1.1 | Persistenza dati | ALTA | I dati inseriti in una sessione devono permanere nella sessione successiva. |
| RNF 1.2 | Integrità dati | ALTA | L'applicazione deve garantire che le operazioni di inserimento, modifica e cancellazione non producano dati incoerenti e che le modifiche siano riportate correttamente nell'archivio. |
| RNF 1.3 | Backup dati | BASSA | L'applicazione crea una copia di backup dei dati alla sua chiusura. |
| RNF 1.4 | Ripristino dei dati | BASSA | In caso di archivio principale corrotto o illeggibile, l'applicazione ripristina i dati da un backup valido e informa l'utente dell'esito dell'operazione. |
| **RNF 2** | **Usabilità** | | |
| RNF 2.1 | Usabilità IU | MEDIA | L'applicazione dispone di un'interfaccia grafica sufficientemente intuitiva. |
| **RNF 3** | **Vincoli tecnologici** | | |
| RNF 3.1 | Tecnologie utilizzate | ALTA | L'applicazione è scritta nel linguaggio di programmazione richiesto e dispone di uno strumento di build automation. |

---

## 6. Casi d'uso

### 6.1 Descrizione dei casi d'uso

---

### CU-01 – Inserimento nuovo docente

**Attore principale:** Utente

**Descrizione:**
Permette di aggiungere un nuovo docente a quelli presenti nell'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'archivio dei docenti.

**Postcondizioni:**
Il nuovo docente è stato aggiunto all'archivio.

**Flusso previsto:**

1. L'utente clicca il pulsante di inserimento nella toolbar per far comparire la schermata di inserimento.
2. L'utente completa i campi fornendo l'e-mail istituzionale (univoca) del docente, il nome e il cognome, infine clicca sul tasto di conferma.
3. Il sistema aggiorna l'archivio aggiungendo il nuovo docente, quindi viene chiusa la schermata di inserimento e viene mostrato un messaggio che informa che l'inserimento è avvenuto con successo.

**Estensioni:**

- **2a.** L'e-mail inserita è già presente: viene mostrato un messaggio di errore e si riparte dal passo 2.
- **2b.** Se alcuni campi non sono stati riempiti, il sistema mostra un messaggio che specifica quali campi vanno ancora riempiti e si riparte dal passo 2.
- **2c.** L'utente cambia idea e annulla l'inserimento chiudendo manualmente la finestra di inserimento.

---

### CU-02 – Modifica docente

**Attore principale:** Utente

**Descrizione:**
Permette di modificare i parametri relativi a un docente già presente nell'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'archivio dei docenti.

**Postcondizioni:**
I campi del docente selezionato risultano modificati con successo.

**Flusso previsto:**

1. L'utente seleziona uno dei docenti dall'archivio, il quale viene evidenziato.
2. L'utente clicca il pulsante di modifica nella toolbar per far comparire la schermata di modifica.
3. L'utente modifica i campi contenenti l'e-mail (univoca), il nome o il cognome, infine clicca sul pulsante di conferma.
4. Il sistema aggiorna l'archivio cambiando i campi che sono stati modificati del docente in questione e viene mostrato un messaggio che informa che la modifica è avvenuta con successo.

**Estensioni:**

- **3a.** L'e-mail è stata modificata ed è in conflitto con quella di un altro docente: viene visualizzato un messaggio di errore e si riparte dal passo 3.

---

### CU-03 – Cancellazione docente

**Attore principale:** Utente

**Descrizione:**
Permette di eliminare un docente dall'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco dei docenti.

**Postcondizioni:**
Il docente selezionato viene eliminato dall'archivio.

**Flusso previsto:**

1. L'utente seleziona uno dei docenti dall'elenco, il quale viene evidenziato.
2. L'utente clicca il pulsante di cancellazione nella toolbar per far comparire la schermata di cancellazione.
3. Viene chiesto all'utente la conferma che il docente sta per essere rimosso definitivamente dall'archivio.
4. L'utente clicca sul tasto di conferma dell'eliminazione.
5. Il sistema rimuove definitivamente il docente dall'archivio e viene mostrato un messaggio che informa che la cancellazione è avvenuta con successo.

**Estensioni:**

- **3a.** Se esiste almeno una prenotazione che ha come docente responsabile proprio il docente che sta per essere eliminato, compare un'ulteriore schermata di conferma, informando che la/le prenotazione/i con quel docente verranno eliminate.
  - **3a.1.** Se l'utente dà la conferma, il docente viene eliminato e con lui anche tutte le prenotazioni correlate.
  - **3a.2.** Se l'utente non dà la conferma, allora la cancellazione del docente (e quindi anche della/e prenotazione/i) non sarà effettuata (si riparte dal passo 1).
- **4a.** L'utente decide di annullare l'operazione cliccando sul tasto annulla.
  - **4a.1.** La schermata viene chiusa e si torna sulla schermata dell'elenco senza rimuovere il docente (passo 1).

---

### CU-04 – Visualizzazione elenco docenti

**Attore principale:** Utente

**Descrizione:**
Permette di visualizzare l'elenco dei docenti.

**Precondizioni:**
L'utente si trova nella schermata principale dell'applicazione.

**Postcondizioni:**
L'elenco dei docenti risulta visibile e ordinato.

**Flusso previsto:**

1. L'utente clicca sulla tab relativa ai docenti.
2. Il sistema acquisisce i dati relativi ai docenti.
3. Viene mostrato l'elenco dei docenti ordinato alfabeticamente rispetto al cognome e al nome.

**Estensioni:**

- **2a.** Se nessun docente è presente, viene visualizzato un messaggio che informa l'utente che non è stato ancora inserito alcun docente.

---

### CU-05 – Ricerca docente

**Attore principale:** Utente

**Descrizione:**
Permette di filtrare l'elenco dei docenti secondo vari criteri.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco dei docenti.

**Postcondizioni:**
Al posto dell'elenco completo vengono invece visualizzati solo i docenti che corrispondono ai criteri scelti dall'utente.

**Flusso previsto:**

1. L'utente sceglie da un menù a tendina il tipo di filtro da utilizzare per la ricerca: per cognome o per e-mail.
2. L'utente riempie un campo inserendo il valore del filtro scelto.
3. Il sistema filtra l'elenco mostrando solo i docenti che corrispondono alla ricerca secondo il criterio scelto dall'utente (cognome o e-mail).

**Estensioni:**

- **3a.** Se nessuno dei docenti corrisponde ai criteri di ricerca, viene visualizzato un messaggio che informa l'utente che la ricerca non ha prodotto risultati.

---

### CU-06 – Inserimento nuova aula

**Attore principale:** Utente

**Descrizione:**
Permette di aggiungere una nuova aula a quelle presenti nell'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco delle aule.

**Postcondizioni:**
La nuova aula è stata aggiunta con successo all'archivio.

**Flusso previsto:**

1. L'utente clicca il pulsante di inserimento nella toolbar per far comparire la schermata di inserimento.
2. L'utente completa i campi fornendo il codice (univoco) dell'aula, il nome, l'edificio in cui si trova, il piano e la capienza dell'aula, infine clicca sul tasto di conferma.
3. Il sistema aggiorna l'archivio aggiungendo la nuova aula, quindi viene chiusa la schermata di inserimento e viene mostrato un messaggio che informa che l'inserimento è avvenuto con successo.

**Estensioni:**

- **2a.** Il codice univoco è già presente: viene mostrato un messaggio di errore e si riparte dal passo 2.
- **2b.** Se alcuni campi non sono stati riempiti, il sistema mostra un messaggio che specifica quali campi vanno ancora riempiti e si riparte dal passo 2.
- **2c.** L'utente cambia idea e annulla l'inserimento chiudendo manualmente la finestra di inserimento.

---

### CU-07 – Modifica aula

**Attore principale:** Utente

**Descrizione:**
Permette di modificare i parametri relativi a un'aula già presente nell'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco delle aule.

**Postcondizioni:**
I campi dell'aula selezionata risultano modificati con successo.

**Flusso previsto:**

1. L'utente seleziona una delle aule dall'elenco, la quale viene evidenziata.
2. L'utente clicca il pulsante di modifica nella toolbar per far comparire la schermata di modifica.
3. L'utente modifica i campi contenenti il codice (univoco) dell'aula, il nome, l'edificio in cui si trova, il piano o la capienza dell'aula, infine clicca sul pulsante di conferma.
4. Il sistema aggiorna l'archivio cambiando i campi che sono stati modificati dell'aula in questione e viene mostrato un messaggio che informa che la modifica è avvenuta con successo.

**Estensioni:**

- **3a.** Il codice univoco è stato modificato ed è in conflitto con quello di un'altra aula: viene visualizzato un messaggio di errore e si riparte dal passo 3.

---

### CU-08 – Cancellazione aula

**Attore principale:** Utente

**Descrizione:**
Permette di eliminare un'aula dall'archivio.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco delle aule.

**Postcondizioni:**
L'aula selezionata viene eliminata dall'archivio.

**Flusso previsto:**

1. L'utente seleziona una delle aule dall'elenco, la quale viene evidenziata.
2. L'utente clicca il pulsante di cancellazione nella toolbar per far comparire la schermata di cancellazione.
3. Viene chiesto all'utente la conferma che l'aula sta per essere rimossa definitivamente dall'archivio.
4. L'utente clicca sul tasto di conferma dell'eliminazione.
5. Il sistema rimuove definitivamente l'aula dall'archivio e viene mostrato un messaggio che informa che la cancellazione è avvenuta con successo.

**Estensioni:**

- **3a.** Se esiste almeno una prenotazione che ha come luogo proprio l'aula che sta per essere eliminata, compare un'ulteriore schermata di conferma, informando che la/le prenotazione/i che sarebbero dovute avvenire in quell'aula verranno eliminate.
  - **3a.1.** Se l'utente dà la conferma, l'aula viene eliminata e con essa anche tutte le prenotazioni correlate.
  - **3a.2.** Se l'utente non dà la conferma, allora la cancellazione dell'aula (e quindi anche della/e prenotazione/i) non sarà effettuata (si riparte dal passo 1).
- **4a.** L'utente decide di annullare l'operazione cliccando sul tasto annulla.
  - **4a.1.** La schermata viene chiusa e si torna sulla schermata dell'elenco senza rimuovere l'aula (passo 1).

---

### CU-09 – Visualizzazione elenco aule

**Attore principale:** Utente

**Descrizione:**
Permette di visualizzare l'elenco delle aule.

**Precondizioni:**
L'utente si trova nella schermata principale dell'applicazione.

**Postcondizioni:**
L'elenco delle aule risulta visibile.

**Flusso previsto:**

1. L'utente clicca sulla tab relativa alle aule.
2. Il sistema acquisisce i dati relativi alle aule.
3. Viene mostrato l'elenco completo delle aule.

**Estensioni:**

- **2a.** Se nessuna aula è presente, viene visualizzato un messaggio che informa l'utente che non è stata ancora inserita alcuna aula.

---

### CU-10 – Ricerca di un'aula

**Attore principale:** Utente

**Descrizione:**
Permette di filtrare l'elenco delle aule secondo vari criteri.

**Precondizioni:**
L'utente si trova nella schermata con l'elenco delle aule.

**Postcondizioni:**
Al posto dell'elenco completo vengono invece visualizzate solo le aule che corrispondono ai criteri scelti dall'utente.

**Flusso previsto:**

1. L'utente sceglie da un menù a tendina il tipo di filtro da utilizzare per la ricerca: per nome, per codice o per capienza minima.
2. L'utente riempie un campo inserendo il valore del filtro scelto.
3. Il sistema filtra l'elenco mostrando solo le aule che corrispondono alla ricerca secondo il criterio scelto dall'utente (nome, codice o capienza minima).

**Estensioni:**

- **3a.** Se nessuna delle aule corrisponde ai criteri di ricerca, viene visualizzato un messaggio che informa l'utente che la ricerca non ha prodotto risultati.

---

### CU-11 – Verifica disponibilità aule

**Attore principale:** Utente

**Descrizione:**
Consente all'utente di individuare le aule disponibili per un determinato giorno a una specifica fascia oraria.

**Precondizioni:**
L'utente si trova nella schermata relativa alle prenotazioni e l'archivio è disponibile.

**Postcondizioni:**
Viene presentato all'utente l'elenco delle aule libere nel giorno e nella fascia oraria indicati (oppure un elenco vuoto se nessuna aula è disponibile).

**Flusso previsto:**

1. L'utente avvia la funzione di ricerca delle aule disponibili.
2. L'utente, tramite form apposito, specifica il giorno e la fascia oraria (ora di inizio e ora di fine) di interesse.
3. Il sistema verifica la validità della data e della fascia oraria.
4. Il sistema esamina l'archivio delle prenotazioni registrate.
5. Il sistema individua le aule presenti nell'archivio non prenotate nell'intervallo richiesto.
6. Il sistema restituisce all'utente l'elenco delle aule disponibili.

**Estensioni:**

- **3a.** Fascia oraria non valida.
  - **3a.1.** Il sistema rileva l'errore.
  - **3a.2.** Il sistema comunica all'utente l'errore e richiede un nuovo inserimento.
  - **3a.3.** Il flusso riprende dal passo 2.
- **6a.** Il sistema rileva che nessuna aula è disponibile nella fascia oraria richiesta.
  - **6a.1.** Il sistema informa l'utente che non risultano aule disponibili.
  - **6a.2.** L'utente può modificare i parametri e riprendere dal passo 2 per ripetere la ricerca, oppure terminare il caso d'uso.

---

### CU-12 – Inserimento nuova prenotazione

**Attore principale:** Utente

**Descrizione:**
Consente all'utente di inserire una nuova prenotazione singola o ricorrente.

**Precondizioni:**

- L'utente si trova nella schermata relativa alle prenotazioni.
- L'archivio delle prenotazioni è accessibile in scrittura.

**Postcondizioni:**
La prenotazione richiesta è stata aggiunta con successo all'archivio, nel rispetto dei vincoli di validità dei dati e di assenza di sovrapposizioni.

**Flusso previsto:**

1. L'utente avvia la funzione d'inserimento cliccando sul pulsante "+" nella schermata delle prenotazioni.
2. Il sistema mostra il modulo d'inserimento con tutti i campi necessari.
3. L'utente compila il modulo e conferma l'inserimento.
4. Il sistema verifica la validità dei dati inseriti.
5. Il sistema verifica che l'aula sia disponibile e che il docente non abbia altre prenotazioni temporalmente sovrapposte. In caso di prenotazione ricorrente, i controlli sono effettuati per tutte le occorrenze previste.
6. Se tutti i controlli hanno esito positivo, il sistema salva la prenotazione nell'archivio.
7. Il sistema comunica all'utente il completamento dell'operazione.

**Estensioni:**

- **4a.** Dati non validi.
  - **4a.1.** Il sistema rileva l'errore.
  - **4a.2.** Il sistema comunica all'utente quali dati devono essere corretti.
  - **4a.3.** Il flusso riprende dal passo 3.
- **5a.** Aula non disponibile.
  - **5a.1.** Il sistema rileva una sovrapposizione con una prenotazione dell'aula.
  - **5a.2.** Il sistema informa l'utente del conflitto.
  - **5a.3.** L'utente può modificare i parametri e riprendere dal passo 3 oppure terminare l'utilizzo.
- **5b.** Docente già impegnato.
  - **5b.1.** Il sistema rileva una sovrapposizione con un'altra prenotazione del docente.
  - **5b.2.** Il sistema informa l'utente del conflitto.
  - **5b.3.** L'utente può modificare i parametri e riprendere dal passo 3 oppure terminare l'utilizzo.

---

### CU-13 – Cancella prenotazione

**Attore principale:** Utente

**Descrizione:**
Consente all'utente di eliminare una prenotazione singola oppure tutte le prenotazioni future di una serie ricorrente.

**Precondizioni:**

- L'utente si trova nella schermata relativa alle prenotazioni.
- L'archivio delle prenotazioni è accessibile in scrittura e lettura.
- Esiste la prenotazione che l'utente intende eliminare.

**Postcondizioni:**
La prenotazione selezionata, oppure le prenotazioni future della serie ricorrente interessata, sono state eliminate correttamente dall'archivio, secondo la scelta confermata dall'utente.

**Flusso previsto:**

1. L'utente seleziona la prenotazione da eliminare tramite l'apposito pulsante.
2. Il sistema presenta le opzioni di cancellazione disponibili:
   - Se si tratta di una prenotazione singola, chiede conferma dell'eliminazione.
   - Se si tratta di una prenotazione ricorrente, consente di scegliere tra l'eliminazione della sola occorrenza selezionata oppure di tutte le occorrenze future.
3. L'utente seleziona la modalità di cancellazione desiderata e conferma l'operazione.
4. Il sistema elimina la prenotazione o le occorrenze corrispondenti alla scelta effettuata.
5. Il sistema comunica all'utente il completamento dell'operazione.

**Estensioni:**

- **2a.** L'utente annulla l'operazione.
  - **2a.1.** L'utente annulla la cancellazione.
  - **2a.2.** Il sistema non modifica l'archivio e termina il processo.

---

### CU-14 – Visualizzazione elenco prenotazioni

**Attore principale:** Utente

**Descrizione:**
Consente all'utente di visualizzare le prenotazioni ordinate per data e ora, filtrando per aula oppure per docente.

**Precondizioni:**

- L'utente si trova nella schermata relativa alle prenotazioni.
- L'archivio delle prenotazioni è accessibile in lettura.

**Postcondizioni:**
Il sistema presenta l'elenco delle prenotazioni corrispondenti ai criteri selezionati, ordinato per data e ora, oppure comunica che non sono stati trovati risultati.

**Flusso previsto:**

1. L'utente seleziona la funzione di filtro nella schermata delle prenotazioni.
2. Il sistema mostra un modulo che consente di scegliere se filtrare per aula oppure per docente e di specificare il criterio desiderato.
3. L'utente seleziona il criterio di filtraggio e conferma la richiesta.
4. Il sistema individua le prenotazioni corrispondenti al criterio selezionato e ordina i risultati per data e ora.
5. Il sistema presenta all'utente l'elenco delle prenotazioni risultanti.

**Estensioni:**

- **4a.** Nessuna prenotazione corrispondente.
  - **4a.1.** Il sistema rileva che non esistono prenotazioni corrispondenti al criterio selezionato.
  - **4a.2.** Il sistema informa l'utente che la ricerca non ha prodotto risultati.
  - **4a.3.** L'utente può modificare i parametri e riprendere dal passo 3 oppure terminare il caso d'uso.

---

### CU-15 – Backup dati

**Attore principale:** Utente

**Descrizione:**
Permette al sistema di creare automaticamente una copia di backup dell'archivio alla chiusura del programma e di ripristinare l'archivio dal backup quando quello principale è corrotto o illeggibile.

**Precondizioni:**

- L'applicazione è in esecuzione e l'archivio (docenti, aule e prenotazioni) è accessibile.
- Per il ripristino: l'utente avvia l'applicazione.

**Postcondizioni:**

- Alla chiusura, una copia aggiornata dell'archivio è salvata nel file di backup.
- All'avvio, se l'archivio principale non è leggibile, viene ripristinato dal backup oppure l'utente viene informato che il ripristino non è stato possibile.

**Flusso previsto:**

1. L'utente chiude l'applicazione.
2. Il sistema salva i dati correnti nell'archivio principale.
3. Il sistema crea una copia di backup dell'archivio.
4. Il sistema verifica che la copia sia stata scritta correttamente.
5. Il sistema termina l'esecuzione.
6. All'avvio, l'archivio principale risulta corrotto o non leggibile.
7. Il sistema verifica la disponibilità e l'integrità del backup.
8. Se il backup è valido, il sistema ripristina l'archivio a partire da esso.
9. Il sistema informa l'utente dell'esito positivo del ripristino.

**Estensioni:**

- **3a.** La scrittura del backup non riesce.
  - **3a.1.** Il sistema rileva l'errore.
  - **3a.2.** Il sistema informa l'utente che il backup non è stato creato.
  - **3a.3.** L'utente può terminare la chiusura del programma.
- **4a.** La verifica della copia di backup fallisce.
  - **4a.1.** Il sistema informa l'utente che il backup non risulta integro.
  - **4a.2.** Il flusso riprende dal passo 5.
- **7a.** Il backup non è disponibile o non è integro.
  - **7a.1.** Il sistema informa l'utente che il ripristino non è possibile, senza dichiarare il recupero dei dati come completato.
  - **7a.2.** L'utente può proseguire con un archivio vuoto oppure chiudere l'applicazione.

---

## 7. Diagramma dei casi d’uso
### 7.1 Diagramma UML
![](casiuso.png "Diagramma dei casi d'uso")

---

## 8. Matrice di tracciabilità

### 8.1 Matrice di tracciabilità

---

#### FI 1.1 – Registrazione docenti

- **Caso d'uso:** CU-01
- **Interfaccia utente:** IU 2.3, IU 5.2, IU 5.3
- **Classe/Modulo Java:** `management.TeachersArchiveManager`
- **Caso di test:** --
- **Requisiti/Dati correlati:** BF 1.1, ED 1.1, ED 1.2, ED 1.3, RNF 1.1

---

#### FI 1.2 – Modifica docenti

- **Caso d'uso:** CU-02
- **Interfaccia utente:** IU 2.3, IU 2.4, IU 5.3
- **Classe/Modulo Java:** `management.TeachersArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 1.1, ED 1.2, ED 1.3, RNF 1.2

---

#### FI 1.3 – Eliminazione docenti

- **Caso d'uso:** CU-03
- **Interfaccia utente:** IU 2.4, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `management.TeachersArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** BF 1.2, FI 3.2

---

#### FI 1.4 – Visualizzazione docenti

- **Caso d'uso:** CU-04
- **Interfaccia utente:** IU 2.1, IU 1.1
- **Classe/Modulo Java:** `management.TeachersArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 1.1, ED 1.2, ED 1.3

---

#### FI 1.5 – Filtraggio docenti

- **Caso d'uso:** CU-05
- **Interfaccia utente:** IU 2.2
- **Classe/Modulo Java:** `management.TeachersArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 1.2, ED 1.3

---

#### FI 2.1 – Registrazione aule

- **Caso d'uso:** CU-06
- **Interfaccia utente:** IU 3.3, IU 5.2, IU 5.3
- **Classe/Modulo Java:** `management.ClassroomsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** BF 2.1, ED 2.1, ED 2.2, ED 2.3, ED 2.4, ED 2.5, RNF 1.1

---

#### FI 2.2 – Modifica aule

- **Caso d'uso:** CU-07
- **Interfaccia utente:** IU 3.3, IU 3.4, IU 5.3
- **Classe/Modulo Java:** `management.ClassroomsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 2.1, ED 2.2, ED 2.3, ED 2.4, ED 2.5, RNF 1.2

---

#### FI 2.3 – Eliminazione aule

- **Caso d'uso:** CU-08
- **Interfaccia utente:** IU 3.4, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `management.ClassroomsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** BF 2.2, FI 3.2

---

#### FI 2.4 – Visualizzazione aule

- **Caso d'uso:** CU-09
- **Interfaccia utente:** IU 3.1, IU 1.1
- **Classe/Modulo Java:** `management.ClassroomsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 2.1, ED 2.2, ED 2.3, ED 2.4, ED 2.5

---

#### FI 2.5 – Filtraggio aule

- **Caso d'uso:** CU-10
- **Interfaccia utente:** IU 3.2
- **Classe/Modulo Java:** `management.ClassroomsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 2.1, ED 2.2, ED 2.5

---

#### FI 3.1 – Registrazione prenotazioni

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.4, IU 5.2, IU 5.3
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1.1, BF 3.1, ED 3.1, ED 3.2, ED 3.3, ED 3.4, ED 3.5, ED 3.6, ED 3.7, RNF 1.2

---

#### FI 3.1.1 – Ricorrenza settimanale

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.4
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, ED 3.8, ED 3.8.1

---

#### FI 3.2 – Eliminazione prenotazioni

- **Caso d'uso:** CU-13
- **Interfaccia utente:** IU 4.5, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** BF 3.2, ED 3.8, FI 1.3, FI 2.3

---

#### FI 3.3 – Visualizzazione prenotazioni

- **Caso d'uso:** CU-14
- **Interfaccia utente:** IU 4.1
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 3.1, ED 3.2, ED 3.3, ED 3.4, ED 3.5, ED 3.6, ED 3.7

---

#### FI 3.4 – Filtraggio prenotazioni

- **Caso d'uso:** CU-14
- **Interfaccia utente:** IU 4.2
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 3.1, ED 3.2

---

#### FI 3.5 – Ricerca aule libere

- **Caso d'uso:** CU-11
- **Interfaccia utente:** IU 4.3, IU 5.2
- **Classe/Modulo Java:** `management.ReservationsArchiveManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** ED 3.5, ED 3.6, ED 3.7, ED 2.1

---

#### BF 1.1 – Inserimento docente

- **Caso d'uso:** CU-01
- **Interfaccia utente:** IU 2.3, IU 5.3
- **Classe/Modulo Java:** `archive.TeacherFileHandler`
- **Caso di test:** `archive.TeacherFileHandlerTests`
- **Requisiti/Dati correlati:** FI 1.1, RNF 1.1

---

#### BF 1.2 – Rimozione docente

- **Caso d'uso:** CU-03
- **Interfaccia utente:** IU 2.4, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `archive.TeacherFileHandler`
- **Caso di test:** `archive.TeacherFileHandlerTests`
- **Requisiti/Dati correlati:** FI 1.3, FI 3.2, RNF 1.1, RNF 1.2

---

#### BF 2.1 – Inserimento aula

- **Caso d'uso:** CU-06
- **Interfaccia utente:** IU 3.3, IU 5.3
- **Classe/Modulo Java:** `archive.ClassroomFileHandler`
- **Caso di test:** `archive.ClassroomFileHandlerTests`
- **Requisiti/Dati correlati:** FI 2.1, RNF 1.1

---

#### BF 2.2 – Rimozione aula

- **Caso d'uso:** CU-08
- **Interfaccia utente:** IU 3.4, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `archive.ClassroomFileHandler`
- **Caso di test:** `archive.ClassroomFileHandlerTests`
- **Requisiti/Dati correlati:** FI 2.3, FI 3.2, RNF 1.1, RNF 1.2

---

#### BF 3.1 – Inserimento prenotazione

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.4, IU 5.2, IU 5.3
- **Classe/Modulo Java:** `archive.ReservationFileHandler`
- **Caso di test:** `archive.ReservationFileHandlerTests`
- **Requisiti/Dati correlati:** FI 3.1, FI 3.1.1, RNF 1.1, RNF 1.2

---

#### BF 3.2 – Rimozione prenotazione

- **Caso d'uso:** CU-13
- **Interfaccia utente:** IU 4.5, IU 5.1, IU 5.3
- **Classe/Modulo Java:** `archive.ReservationFileHandler`
- **Caso di test:** `archive.ReservationFileHandlerTests`
- **Requisiti/Dati correlati:** FI 3.2, RNF 1.1

---

#### ED 1.1 – Nome docente

- **Caso d'uso:** CU-01, CU-02
- **Interfaccia utente:** IU 2.1, IU 2.3
- **Classe/Modulo Java:** `model.Teacher`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 1.1, FI 1.2, FI 1.4

---

#### ED 1.2 – Cognome docente

- **Caso d'uso:** CU-01, CU-02, CU-05
- **Interfaccia utente:** IU 2.1, IU 2.2, IU 2.3
- **Classe/Modulo Java:** `model.Teacher`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 1.1, FI 1.2, FI 1.4, FI 1.5

---

#### ED 1.3 – Indirizzo e-mail docente

- **Caso d'uso:** CU-01, CU-02, CU-05
- **Interfaccia utente:** IU 2.1, IU 2.2, IU 2.3
- **Classe/Modulo Java:** `model.Teacher`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 1.1, FI 1.2, FI 1.5, ED 3.2

---

#### ED 2.1 – Codice identificativo aula

- **Caso d'uso:** CU-06, CU-07, CU-10
- **Interfaccia utente:** IU 3.1, IU 3.2, IU 3.3
- **Classe/Modulo Java:** `model.Classroom`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 2.1, FI 2.2, FI 2.5, ED 3.1

---

#### ED 2.2 – Nome dell'aula

- **Caso d'uso:** CU-06, CU-07, CU-10
- **Interfaccia utente:** IU 3.1, IU 3.2, IU 3.3
- **Classe/Modulo Java:** `model.Classroom`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 2.1, FI 2.2, FI 2.5

---

#### ED 2.3 – Edificio dell'aula

- **Caso d'uso:** CU-06, CU-07
- **Interfaccia utente:** IU 3.1, IU 3.3
- **Classe/Modulo Java:** `model.Classroom`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 2.1, FI 2.2, BF 2.1

---

#### ED 2.4 – Piano dell'aula

- **Caso d'uso:** CU-06, CU-07
- **Interfaccia utente:** IU 3.1, IU 3.3
- **Classe/Modulo Java:** `model.Classroom`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 2.1, FI 2.2, BF 2.1

---

#### ED 2.5 – Capienza dell'aula

- **Caso d'uso:** CU-06, CU-07, CU-10
- **Interfaccia utente:** IU 3.1, IU 3.2, IU 3.3
- **Classe/Modulo Java:** `model.Classroom`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 2.1, FI 2.2, FI 2.5

---

#### ED 3.1 – Codice identificativo aula prenotata

- **Caso d'uso:** CU-12, CU-14
- **Interfaccia utente:** IU 4.1, IU 4.2, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3, FI 3.4, ED 2.1

---

#### ED 3.2 – E-mail docente responsabile

- **Caso d'uso:** CU-12, CU-14
- **Interfaccia utente:** IU 4.1, IU 4.2, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3, FI 3.4, ED 1.3

---

#### ED 3.3 – Nome dell'attività da svolgere

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.1, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3

---

#### ED 3.4 – Tipo di attività da svolgere

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.1, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3

---

#### ED 3.5 – Giorno dell'attività

- **Caso d'uso:** CU-11, CU-12, CU-14
- **Interfaccia utente:** IU 4.1, IU 4.3, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3, FI 3.5

---

#### ED 3.6 – Ora di inizio dell'attività

- **Caso d'uso:** CU-11, CU-12, CU-14
- **Interfaccia utente:** IU 4.1, IU 4.3, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3, FI 3.5

---

#### ED 3.7 – Ora di fine dell'attività

- **Caso d'uso:** CU-11, CU-12, CU-14
- **Interfaccia utente:** IU 4.1, IU 4.3, IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, FI 3.3, FI 3.5

---

#### ED 3.8 – Ricorrenza settimanale

- **Caso d'uso:** CU-12, CU-13
- **Interfaccia utente:** IU 4.4, IU 4.5
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1.1, FI 3.2, ED 3.8.1

---

#### ED 3.8.1 – Data di termine

- **Caso d'uso:** CU-12
- **Interfaccia utente:** IU 4.4
- **Classe/Modulo Java:** `model.Reservation`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1.1, ED 3.8

---

#### IU 1.1 – Struttura a schede

- **Caso d'uso:** CU-04, CU-09
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.MainController`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 2.1

---

#### IU 1.2 – Toolbar

- **Caso d'uso:** CU-01, CU-02, CU-03, CU-06, CU-07, CU-08
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.MainController`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 2.1

---

#### IU 1.3 – Navigazione

- **Caso d'uso:** CU-04, CU-09
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.MainController`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 2.1

---

#### IU 5.1 – Conferma azioni distruttive

- **Caso d'uso:** CU-03, CU-08, CU-13
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.DialogHelper`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 1.3, FI 2.3, FI 3.2, BF 1.2, BF 2.2, BF 3.2

---

#### IU 5.2 – Notifica di errore

- **Caso d'uso:** CU-01, CU-06, CU-11, CU-12
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.DialogHelper`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 3.1, RNF 1.2

---

#### IU 5.3 – Messaggi di successo

- **Caso d'uso:** CU-01, CU-02, CU-03, CU-06, CU-07, CU-08, CU-12, CU-13
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `ui.DialogHelper`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 1.2

---

#### RNF 1.1 – Persistenza dati

- **Caso d'uso:** CU-01, CU-02, CU-03, CU-06, CU-07, CU-08, CU-12, CU-13
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `archive.FileArchiveStorage`
- **Caso di test:** —
- **Requisiti/Dati correlati:** BF 1.1, BF 1.2, BF 2.1, BF 2.2, BF 3.1, BF 3.2

---

#### RNF 1.2 – Integrità dati

- **Caso d'uso:** CU-01, CU-02, CU-03, CU-06, CU-07, CU-08, CU-12, CU-13
- **Interfaccia utente:** IU 5.2
- **Classe/Modulo Java:** `archive.BackupManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** FI 1.2, FI 2.2, FI 3.1, BF 1.2, BF 2.2

---

#### RNF 1.3 – Backup dati

- **Caso d'uso:** CU-15
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `archive.BackupManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 1.1

---

#### RNF 1.4 – Ripristino dei dati

- **Caso d'uso:** CU-15
- **Interfaccia utente:** —
- **Classe/Modulo Java:** `archive.BackupManager`
- **Caso di test:** —
- **Requisiti/Dati correlati:** RNF 1.1, RNF 1.3

---

#### RNF 2.1 – Usabilità IU

- **Caso d'uso:** —
- **Interfaccia utente:** IU 1.1, IU 1.2, IU 1.3
- **Classe/Modulo Java:** —
- **Caso di test:** —
- **Requisiti/Dati correlati:** IU 2, IU 5

---

#### RNF 3.1 – Tecnologie utilizzate

- **Caso d'uso:** —
- **Interfaccia utente:** —
- **Classe/Modulo Java:** —
- **Caso di test:** —
- **Requisiti/Dati correlati:** —