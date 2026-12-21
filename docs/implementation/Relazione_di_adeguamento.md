# Relazione di adeguamento dell'implementazione

## 1\. Scopo e documenti di riferimento

Questa nota accompagna la revisione dell'implementazione del progetto *University Classroom Reservation App*. Il documento di specifica dei requisiti resta il riferimento vincolante; il documento di Design resta il riferimento per l'organizzazione tecnica. I due PDF originali non sono stati modificati.

Le modifiche riportate di seguito hanno lo scopo di ridurre le differenze emerse nel confronto tra requisiti, Design e codice, mantenendo strumenti e soluzioni adatti a un progetto universitario.

## 2\. Organizzazione effettivamente adottata

La struttura rimane basata su Java 16, Maven, JavaFX/FXML, Jackson e JUnit 5.

* **View:** i file FXML descrivono le schermate; il foglio CSS contiene gli stili principali.
* **Controller:** i controller gestiscono gli eventi della GUI. `MainController` si occupa della navigazione tra le schermate; `PrenotazioniController` gestisce anche il form di inserimento e la scelta dell'aula disponibile.
* **Dominio:** `Aula`, `Docente`, `Prenotazione` e `SerieRicorrente` rappresentano i dati e le relative regole.
* **Servizi:** `GestoreAule`, `GestoreDocenti` e `GestorePrenotazioni` implementano le operazioni applicative; i controller utilizzano le rispettive interfacce `IntGestore\*`.
* **Persistenza:** `GestoreArchivio` coordina le modifiche e `JsonArchivioRepository` legge e scrive lo snapshot JSON. I servizi dipendono dall'interfaccia `IntGestoreArchivio`.

Non sono state aggiunte classi separate per ogni singolo pulsante o form: le responsabilità previste dal Design sono mantenute nei controller già presenti, senza frammentare inutilmente il progetto.

## 3\. Correzioni apportate

### Regole di dominio

* Le entità hanno campi non modificabili direttamente.
* La modifica di aula o docente aggiorna anche i riferimenti conservati nelle prenotazioni.
* I codici aula e le e-mail sono confrontati senza distinzione tra maiuscole e minuscole.
* Gli orari sono accettati nel formato esatto `HH:mm`, con precisione al minuto.
* Gli intervalli restano semiaperti `\[inizio, fine)`, quindi due prenotazioni adiacenti sono consentite.
* Le serie settimanali vengono create in modo atomico; in presenza di un conflitto non viene inserita alcuna occorrenza.
* La cancellazione da una data in poi comprende la data selezionata e richiede che sia stata selezionata un'occorrenza effettiva della serie.

### Prestazioni

`GestorePrenotazioni` mantiene due indici semplici in memoria, organizzati per data e codice aula oppure per data ed e-mail docente. Gli indici vengono ricostruiti quando cambia lo snapshot dell'archivio. In questo modo il controllo esamina le prenotazioni della sola data e risorsa interessate. Gli elenchi di aule e docenti restano semplici liste: i limiti previsti (200 aule e 500 docenti) non giustificano strutture aggiuntive più complesse per questa applicazione.

Durante il caricamento JSON, i controlli dei conflitti raggruppano le prenotazioni per data e risorsa e le ordinano per ora di inizio, evitando il confronto di ogni prenotazione con tutte le altre.

### Persistenza e integrità

* La modifica dello stato viene pubblicata in memoria solo dopo il completamento del salvataggio.
* Il JSON è scritto in un file temporaneo nella stessa cartella dell'archivio.
* La scrittura utilizza `FileChannel.force(true)` prima della sostituzione.
* La sostituzione usa `ATOMIC\_MOVE`; se il file system non lo supporta, il salvataggio viene interrotto per non sostituire l'archivio con una procedura meno sicura.
* Dopo un caricamento incoerente, il file originale viene conservato come `.bak` prima del primo salvataggio successivo.
* Il caricamento controlla riferimenti, identificativi, orari, conflitti e coerenza delle occorrenze appartenenti alle serie.
* Un semplice file di blocco impedisce l'avvio di due istanze sullo stesso archivio.

### Interfaccia

* La finestra viene inizializzata a 1280×720.
* La schermata prenotazioni permette di ricercare le aule libere, selezionarne una dall'elenco e visualizzare un riepilogo prima della conferma.
* Gli errori restituiti dai servizi riportano il campo e la causa; la GUI li mostra all'operatore.
* Gli esiti delle operazioni, inclusi gli errori di persistenza, sono mostrati dopo l'operazione.

### Test e documentazione

I test unitari usano `RepositoryMemoria`, che non accede al file system. I test di integrazione relativi al JSON e al blocco dell'archivio usano directory temporanee. Sono stati aggiunti test per entità, filtri, servizi, prenotazioni, serie, persistenza e prestazioni.

Il `Doxyfile` utilizza percorsi relativi (`src/main/java` e `docs/doxygen`), così da poter essere eseguito dalla cartella principale del progetto anche su un altro computer.

## 4\. Mappatura sintetica dei test

|Area|Test principali|
|-|-|
|Validazione orari e risultati|`OrariTest`, `EsitoOperazioneTest`|
|Aule e filtri|`AulaTest`, `FiltroAuleTest`, `GestoreAuleTest`|
|Docenti e filtri|`DocenteTest`, `FiltroDocentiTest`, `GestoreDocentiTest`|
|Prenotazioni e ricorrenze|`PrenotazioneTest`, `SerieRicorrenteTest`, `FiltroPrenotazioniTest`, `GestorePrenotazioniTest`|
|Archivio in memoria|`ArchivioSnapshotTest`, `GestoreArchivioTest`|
|JSON e backup|`JsonArchivioRepositoryTest`|
|Una sola istanza|`BloccoArchivioTest`|
|Dataset prestazionale|`GestorePrenotazioniPrestazioniTest`|

## 5\. Verifiche da completare sul computer del gruppo

La revisione del codice non sostituisce le prove richieste dalla specifica. I controlli statici e la compilazione con il compilatore disponibile verificano la coerenza sintattica dei sorgenti; non equivalgono a una build Maven con le dipendenze reali e non certificano l'esecuzione della GUI. Prima della consegna occorre:

1. Impostare JDK 16 e lanciare `mvn clean verify`.
2. Avviare l'applicazione con `mvn javafx:run` e provare inserimento, modifica, ricerca e cancellazione di aule e docenti.
3. Verificare prenotazioni singole, conflitti per aula e docente, intervalli adiacenti, serie settimanali, atomicità e cancellazione dalla data selezionata inclusa.
4. Provare un archivio JSON valido, assente e volutamente incoerente; verificare il backup `.bak` e il comportamento dopo un errore di salvataggio.
5. Aprire una seconda istanza mentre la prima è attiva e verificare che venga impedito l'accesso allo stesso archivio.
6. Verificare che tutte le schermate siano utilizzabili a 1280×720.
7. Svolgere la prova di usabilità con almeno tre persone esterne al gruppo.
8. Eseguire i test prestazionali su una macchina che rispetti le caratteristiche indicate in RNF-03 e annotare i tempi ottenuti.
9. Verificare build ed esecuzione sui sistemi operativi previsti da RNF-05.
10. Eseguire `doxygen Doxyfile` dalla cartella principale e aprire `docs/doxygen/html/index.html`.

La cartella è stata sottoposta a controlli statici e alla compilazione delle classi di dominio con il compilatore Java disponibile nell'ambiente di revisione. L'ambiente di revisione non dispone di Maven né delle dipendenze JavaFX/Jackson/JUnit, perciò l'esecuzione completa di `mvn clean verify`, l'avvio della GUI e Doxygen devono essere eseguiti sul computer del gruppo.

