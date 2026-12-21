# Design di dettaglio dell'implementazione

**Progetto:** University Classroom Reservation App  
**Tecnologie:** Java 16, JavaFX/FXML, Maven, Jackson, JUnit 5

## 1\. Scopo

Questo documento descrive in modo sintetico come sono organizzate le classi presenti nell'implementazione. La specifica dei requisiti resta il riferimento per il comportamento richiesto; il documento di Design descrive l'architettura generale. Questa nota completa i due documenti indicando le responsabilità effettivamente assegnate alle classi.

La soluzione mantiene una struttura semplice, adatta a un progetto universitario. Non utilizza un DBMS e non introduce framework aggiuntivi rispetto a quelli già previsti.

## 2\. Organizzazione dei package

Il package principale è `it.unisa.diem.se.universityclassroomreservationapp`.

|Package|Contenuto|Responsabilità|
|-|-|-|
|package principale|`MainApp`, `AppBootstrap`|Avvio dell'applicazione e creazione dei servizi condivisi|
|`common`|`EsitoOperazione`, `ErroreCampo`, `StatoEsito`, `Orari`|Risultati delle operazioni, messaggi di validazione e controllo degli orari|
|`controller`|Controller JavaFX|Gestione degli eventi e aggiornamento delle schermate|
|`model.aule`|`Aula`, `FiltroAule`, `GestoreAule`, `IntGestoreAule`|Dati e operazioni sulle aule|
|`model.docenti`|`Docente`, `FiltroDocenti`, `GestoreDocenti`, `IntGestoreDocenti`|Dati e operazioni sui docenti|
|`model.prenotazioni`|`Prenotazione`, `SerieRicorrente`, `TipoAttivita`, filtri e gestori|Regole relative alle prenotazioni e alle ricorrenze|
|`model.persistenza`|`ArchivioSnapshot`, repository e gestore archivio|Lettura, validazione e salvataggio dei dati JSON|

Le interfacce `IntGestoreAule`, `IntGestoreDocenti`, `IntGestorePrenotazioni` e `IntGestoreArchivio` definiscono le operazioni utilizzate dagli altri componenti. I controller dipendono dalle interfacce dei servizi, non direttamente dalle classi concrete dei gestori.

## 3\. Modello dei dati

### Aula

Un'aula contiene codice, nome, edificio, piano e capienza. Il codice identifica l'aula e non viene modificato durante l'aggiornamento degli altri dati. La capienza deve essere maggiore di zero.

### Docente

Un docente contiene e-mail, nome e cognome. L'e-mail identifica il docente e non viene modificata durante l'aggiornamento del nome o del cognome.

### Prenotazione

Una prenotazione contiene identificativo, eventuale identificativo della serie, aula, docente, tipo di attività, denominazione, data e orari. L'intervallo è rappresentato come semiaperto `\\\[oraInizio, oraFine)`: due prenotazioni consecutive possono quindi avere fine e inizio coincidenti.

Gli orari sono gestiti con `LocalTime`, ma l'applicazione accetta esclusivamente valori al minuto e nel formato `HH:mm`.

### Serie ricorrente

Una serie contiene un identificativo, la data iniziale e la data finale selezionata. Le prenotazioni collegate alla serie sono create ogni sette giorni a partire dalla data iniziale. La data finale è inclusiva; viene creata soltanto un'occorrenza che non superi tale data.

## 4\. Responsabilità dei gestori

### `GestoreAule`

Gestisce inserimento, modifica, ricerca, ordinamento e cancellazione delle aule. Prima della cancellazione conta le prenotazioni collegate e impedisce l'operazione se il conteggio è maggiore di zero. Quando un'aula viene modificata, aggiorna anche i riferimenti alle occorrenze che la utilizzano.

### `GestoreDocenti`

Gestisce inserimento, modifica, ricerca, ordinamento e cancellazione dei docenti. L'ordinamento usa cognome e nome. La cancellazione è bloccata quando esistono prenotazioni collegate. La modifica aggiorna i riferimenti conservati nelle prenotazioni.

### `GestorePrenotazioni`

Gestisce ricerca della disponibilità, inserimento singolo, inserimento ricorrente, consultazione e cancellazione. Il controllo dei conflitti considera sia l'aula sia il docente.

Per rendere efficienti i controlli sulle prenotazioni, il gestore mantiene due indici in memoria organizzati per data e codice aula oppure per data ed e-mail docente. Gli indici vengono ricostruiti quando cambia lo snapshot dell'archivio. Gli elenchi delle aule e dei docenti rimangono liste semplici: le dimensioni previste dalla specifica non richiedono ulteriori strutture.

### `GestoreArchivio`

Coordina lo snapshot corrente e il repository. Per ogni modifica prepara uno snapshot candidato, lo salva e soltanto dopo aggiorna lo stato in memoria. Se il salvataggio fallisce, lo snapshot precedente rimane quello corrente.

## 5\. Flussi principali

### Inserimento di una prenotazione singola

1. Il controller verifica la presenza dei dati richiesti e interpreta gli orari nel formato `HH:mm`.
2. Il gestore individua aula e docente nell'archivio.
3. Il gestore controlla le prenotazioni della stessa data per la stessa aula e per lo stesso docente.
4. Se trova una sovrapposizione, restituisce le date in conflitto e non modifica l'archivio.
5. Se non trova conflitti, crea la prenotazione e chiede al gestore dell'archivio di salvarla.
6. Il controller mostra l'esito all'operatore e aggiorna la tabella.

### Inserimento di una serie settimanale

1. Il controller raccoglie data iniziale, data finale e dati comuni della prenotazione.
2. Il gestore genera le date a intervalli di sette giorni, fino alla data finale inclusa.
3. Il gestore controlla tutte le occorrenze prima di effettuare il salvataggio.
4. Se almeno una data presenta un conflitto, l'intera serie viene rifiutata e non viene salvata alcuna occorrenza.
5. Se tutte le date sono disponibili, vengono creati identificativo della serie e identificativi delle occorrenze; i dati vengono salvati in un'unica operazione.

### Cancellazione delle occorrenze future

L'operatore seleziona un'occorrenza della serie. Il gestore elimina tale occorrenza e tutte quelle con data successiva. Se restano occorrenze precedenti, la data finale memorizzata per la serie viene aggiornata all'ultima data rimasta; se non resta alcuna occorrenza, vengono eliminati anche i metadati della serie.

## 6\. Interfaccia JavaFX

I file FXML descrivono le schermate e i controller Java gestiscono gli eventi.

|File FXML|Controller|Funzione|
|-|-|-|
|`Main.fxml`|`MainController`|Finestra principale e navigazione|
|`Home.fxml`|`HomeController`|Schermata iniziale|
|`Aule.fxml`|`AuleController`|Inserimento, modifica, ricerca e cancellazione aule|
|`Docenti.fxml`|`DocentiController`|Inserimento, modifica, ricerca e cancellazione docenti|
|`Prenotazioni.fxml`|`PrenotazioniController`|Consultazione, disponibilità e gestione prenotazioni|

I controller utilizzano `DialogController` per mostrare messaggi e richiedere conferme per le operazioni di cancellazione e registrazione. La finestra principale è inizializzata con dimensioni 1280×720.

## 7\. Persistenza JSON

`JsonArchivioRepository` salva un documento JSON UTF-8 con i campi principali:

* `schemaVersion`: versione del formato;
* `aule`: elenco delle aule;
* `docenti`: elenco dei docenti;
* `serieRicorrenti`: metadati delle serie;
* `prenotazioni`: singole prenotazioni e occorrenze delle serie.

Le prenotazioni conservano i codici delle aule e le e-mail dei docenti; durante il caricamento il repository risolve tali riferimenti e ricostruisce gli oggetti condivisi. Il caricamento verifica identificativi, riferimenti, orari, conflitti e coerenza delle occorrenze ricorrenti.

Il salvataggio utilizza un file temporaneo nella stessa directory dell'archivio, forza la scrittura dei dati e tenta la sostituzione atomica. Se l'archivio precedente era incoerente, viene conservato come file `.bak` prima del successivo salvataggio. Un file di blocco impedisce l'apertura contemporanea di più istanze sullo stesso archivio.

## 8\. Test

I test unitari dei gestori utilizzano `RepositoryMemoria`, così da non dipendere da file reali. I test del repository JSON e del blocco dell'archivio utilizzano directory temporanee.

Le classi di test sono organizzate per area: validazione, aule, docenti, prenotazioni, serie e persistenza. È presente anche un test con il dataset dimensionale indicato dalla specifica. I tempi ottenuti dal test devono essere verificati sul computer di riferimento del gruppo.

## 9\. Verifiche da eseguire prima della consegna

La presenza dei test non sostituisce le verifiche sull'ambiente finale. Prima della consegna occorre eseguire `mvn clean verify`, avviare la GUI con `mvn javafx:run`, provare le operazioni principali, eseguire Doxygen e completare le prove di usabilità, prestazioni e portabilità richieste dalla specifica.

