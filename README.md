# University Classroom Reservation App

Progetto universitario di Ingegneria del Software – Gruppo 26.

Applicazione desktop per la gestione di aule, docenti e prenotazioni universitarie. La specifica dei requisiti è il riferimento vincolante per il comportamento richiesto; il documento di Design descrive l'organizzazione tecnica della soluzione.

## Tecnologie e prerequisiti

* JDK 16 (versione utilizzata nello sviluppo: 16.0.2)
* Apache Maven 3.8.8
* JavaFX 16 e FXML per l'interfaccia desktop
* Jackson Databind per la lettura e scrittura JSON
* JUnit Jupiter 5 per i test
* Doxygen per la documentazione delle interfacce pubbliche

Le dipendenze Java vengono scaricate e gestite da Maven. Non è necessario installare un DBMS.

Su Windows, prima di eseguire Maven, verificare che il terminale utilizzi il JDK 16. Se il JDK è installato nel percorso utilizzato dal gruppo, da PowerShell:

```powershell
$env:JAVA\_HOME = "C:\\Program Files\\Java\\jdk-16.0.2"
$env:Path = "$env:JAVA\_HOME\\bin;$env:Path"
java -version
mvn -version
```

Il comando `mvn -version` deve indicare Java 16.

## Struttura principale

```text
University\_Classroom\_Reservation\_App/
├── docs/
│   ├── requirements/       # Documento di specifica dei requisiti
│   ├── design/             # Documento di Design
│   ├── detail-design/      # Descrizione di dettaglio dell'implementazione
│   └── implementation/     # Note di allineamento e verifiche
├── src/
│   ├── main/
│   │   ├── java/           # Applicazione, controller, dominio e persistenza
│   │   └── resources/      # File FXML e CSS
│   └── test/java/          # Test JUnit
├── Doxyfile
├── pom.xml
└── README.md
```

I controller JavaFX dipendono dalle interfacce dei gestori applicativi. La logica di dominio e la persistenza non richiedono l'avvio della GUI.

## Compilazione, test ed esecuzione

Dalla cartella principale del progetto:

```bash
mvn clean verify
```

Il comando compila il progetto ed esegue i test JUnit.

Per avviare l'interfaccia desktop:

```bash
mvn javafx:run
```

Per eseguire soltanto i test:

```bash
mvn test
```

## Archivio locale

L'applicazione salva i dati in un archivio JSON UTF-8 nella cartella utente:

* Windows: `%USERPROFILE%\\.university-classroom-reservation-app\\archivio.json`
* Linux/macOS: `\~/.university-classroom-reservation-app/archivio.json`

Il file contiene la versione dello schema. In caso di archivio illeggibile o incoerente l'applicazione avvisa l'operatore, avvia una struttura vuota e conserva l'archivio originale come `archivio.json.bak` al primo salvataggio successivo.

Un piccolo file `archivio.json.lock` impedisce l'avvio di una seconda istanza che utilizzi lo stesso archivio. Il blocco viene rilasciato alla chiusura dell'applicazione.

## Test

I test unitari utilizzano un repository in memoria, così da verificare la logica senza avviare JavaFX e senza accedere al file system. I test di integrazione della persistenza utilizzano directory temporanee JUnit.

È presente anche un test con 200 aule, 500 docenti e 50.000 prenotazioni che misura ricerca disponibilità, filtraggio, controllo di una serie di 52 occorrenze e caricamento del JSON. I tempi dipendono dal computer sul quale vengono eseguiti: per la verifica finale di RNF-03 occorre usare il portatile di riferimento indicato nella specifica.

## Documentazione Doxygen

Eseguire Doxygen dalla cartella principale del progetto:

```bash
doxygen Doxyfile
```

La configurazione usa percorsi relativi alla cartella principale. L'indice HTML viene generato in:

`docs/doxygen/html/index.html`

La cartella generata è esclusa dal controllo versione e può essere ricreata in qualsiasi momento.

## Documenti e verifiche finali

* `docs/requirements/`: specifica dei requisiti.
* `docs/design/`: documento di Design.
* `docs/detail-design/Design\_Dettaglio\_Implementazione.md`: descrizione delle classi e dei flussi principali.
* `docs/implementation/Relazione\_di\_adeguamento.md`: riepilogo delle modifiche apportate e delle verifiche manuali ancora necessarie.

La prova di usabilità con tre persone esterne al gruppo, la verifica visiva a 1280×720 e le prove di portabilità sui sistemi operativi richiesti devono essere completate sul computer del gruppo: non possono essere sostituite dalla sola lettura del codice.

