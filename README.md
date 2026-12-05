# MotorShop 🏍️

Applicazione web per il catalogo e la gestione di prodotti dedicati al mondo motociclistico.

Il progetto combina un frontend interattivo, un’interfaccia amministrativa e un database MongoDB Atlas. Il catalogo è organizzato in cinque categorie: caschi, gomme, abbigliamento, accessori e manutenzione.

Sviluppato nell’ambito del corso di Web Systems Design & Architecture dell’Università degli Studi di Palermo, MotorShop è un progetto in evoluzione attraverso cui applicare sviluppo web, persistenza dei dati e architettura MVC.

## Funzionalità

### Catalogo clienti

- Visualizzazione dei prodotti suddivisi per categoria.
- Caricamento dei dati XML tramite richieste AJAX.
- Ricerca per nome, marca e descrizione.
- Ordinamento dei prodotti per nome e prezzo.
- Finestra di dettaglio con immagine e informazioni del prodotto.
- Indicazione della disponibilità.

### Carrello dimostrativo

- Caricamento di un carrello di esempio da XML.
- Modifica delle quantità e rimozione degli articoli.
- Aggiornamento dei subtotali e del totale.
- Simulazione del checkout.

### Amministrazione

- Login con credenziali lette da un file di configurazione.
- Autenticazione mantenuta tramite sessione HTTP.
- Visualizzazione, inserimento, modifica ed eliminazione dei prodotti.
- Modifica del prodotto organizzata secondo il pattern MVC.
- Logout con invalidazione della sessione.

### API XML

- Generazione dinamica degli XML a partire dai documenti MongoDB.
- Selezione dei prodotti per categoria.
- Accesso pubblico senza autenticazione.
- Conversione dei dati separata dalla servlet che gestisce la richiesta.

## Tecnologie

| Area | Tecnologie |
|---|---|
| Frontend | HTML5, CSS3, JavaScript, jQuery, AJAX |
| Modulo Spring | Java, Spring Boot |
| Modulo Jakarta | Jakarta Servlet, JSP, Expression Language |
| Persistenza | MongoDB Atlas, MongoDB Java Sync Driver |
| Formato dati | XML, XSD |
| Generazione XML | Java StAX |
| Server Jakarta | Apache Tomcat |
| Build | Maven |
| Versionamento | Git, GitHub |

## Organizzazione del progetto

Il repository contiene due moduli avviabili separatamente.

```text
MotorShop/
├── spring-backend/
│   └── src/main/
│       ├── java/
│       └── resources/static/
│           ├── index.html
│           ├── carrello.html
│           ├── css/
│           ├── js/
│           ├── immagini/
│           └── xml/
│
└── jakarta-backend/
    ├── config/
    │   └── mongodb.properties   # Configurazione locale esclusa da Git
    └── src/main/
        ├── java/com/example/jakartabackend/
        │   ├── db/
        │   ├── mvc/
        │   ├── xml/
        │   └── ...servlet
        └── webapp/
            ├── css/
            ├── index.jsp
            └── WEB-INF/
                ├── login.jsp
                └── admin/
```

**Spring Boot** serve il frontend clienti, le immagini e i file XML statici della prima fase del progetto.

**Jakarta EE** gestisce l’amministrazione, l’accesso a MongoDB e la generazione dinamica degli XML.

Attualmente il frontend utilizza ancora gli XML statici. Il collegamento alle API dinamiche di Jakarta rappresenta il prossimo passaggio di integrazione.

## MVC nella modifica dei prodotti

La modifica dei prodotti distingue tre responsabilità:

- **Model — `Prodotto`:** rappresenta i dati del prodotto.
- **Controller — `ModificaProdottoServlet`:** riceve le richieste, coordina lettura e aggiornamento dei dati e seleziona la vista.
- **View — `modifica-prodotto.jsp`:** presenta il form con i dati del prodotto.

La servlet inserisce il model negli attributi della richiesta e inoltra la richiesta alla JSP tramite `forward`.

Le JSP amministrative sono collocate in `WEB-INF`: vengono mostrate attraverso le servlet e non sono accessibili direttamente dal browser.

## Persistenza dei dati

I prodotti sono conservati nella collezione `prodotti` del database `motorshop`.

Ogni documento contiene:

| Campo | Descrizione |
|---|---|
| `_id` | Identificativo MongoDB |
| `id` | Identificativo numerico del prodotto |
| `categoria` | Categoria merceologica |
| `nome` | Nome del prodotto |
| `descrizione` | Descrizione estesa |
| `prezzo` | Importo memorizzato come Decimal128 |
| `marca` | Marca del prodotto |
| `immagine` | Percorso relativo dell’immagine |
| `disponibilita` | Disponibile oppure Esaurito |

Sul campo `id` è previsto un indice univoco.

Il client MongoDB viene inizializzato all’avvio dell’applicazione e condiviso dalle servlet. Alla chiusura dell’applicazione vengono rilasciate le risorse.

Le immagini sono conservate nel modulo Spring Boot. MongoDB e XML contengono il relativo percorso, ad esempio:

```text
immagini/caschi/casco-carbonio.jpg
```

## API pubblica

```http
GET /prodotti-xml?categoria=caschi
```

Categorie supportate:

- `caschi`
- `gomme`
- `abbigliamento`
- `accessori`
- `manutenzione`

L’endpoint restituisce tutti i prodotti della categoria richiesta in formato `application/xml`. Se il parametro viene omesso, viene utilizzata la categoria `caschi`.

Esempio di risposta:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<prodotti categoria="caschi">
    <prodotto>
        <id>501</id>
        <nome>Casco Integrale in Fibra di Carbonio</nome>
        <descrizione>Casco ultra leggero con aerodinamica da pista.</descrizione>
        <prezzo>420.00</prezzo>
        <marca>AGV</marca>
        <immagine>immagini/caschi/casco-carbonio.jpg</immagine>
        <disponibilita>Disponibile</disponibilita>
    </prodotto>
</prodotti>
```

L’identificativo interno `_id` di MongoDB non viene esportato.

## Avvio in locale

### Prerequisiti

- JDK 17 o successivo compatibile con le dipendenze del progetto.
- Maven, oppure il Maven Wrapper disponibile nel modulo Spring.
- Apache Tomcat 11 per il modulo Jakarta.
- Un cluster MongoDB Atlas con un utente autorizzato e l’indirizzo IP di sviluppo abilitato.

### Configurazione

Creare il file locale:

```text
jakarta-backend/config/mongodb.properties
```

Inserire la propria configurazione:

```properties
mongodb.uri=mongodb+srv://DB_USER:DB_PASSWORD@CLUSTER.mongodb.net/
mongodb.database=motorshop

admin.username=ADMIN_USER
admin.password=ADMIN_PASSWORD
```

Il file è escluso dal versionamento tramite `.gitignore`.

Nelle opzioni della JVM utilizzata da Tomcat impostare il percorso assoluto del file:

```text
-Dmotorshop.config=/percorso/assoluto/MotorShop/jakarta-backend/config/mongodb.properties
```

Nel database creare la collezione `prodotti`, l’indice univoco su `id` e i documenti del catalogo, utilizzando Decimal128 per il prezzo.

### Modulo Spring Boot

Dalla cartella `spring-backend`:

```bash
./mvnw spring-boot:run
```

Il frontend è disponibile all’indirizzo:

```text
http://localhost:8080/
```

### Modulo Jakarta EE

Dalla cartella `jakarta-backend`:

```bash
mvn clean package
```

Distribuire il WAR generato nella cartella `target` su Tomcat, configurato sulla porta `8081` per eseguire contemporaneamente entrambi i moduli.

Con il contesto IntelliJ `jakarta_backend_war_exploded`, gli indirizzi sono:

```text
Login amministratore:
http://localhost:8081/jakarta_backend_war_exploded/login

API XML:
http://localhost:8081/jakarta_backend_war_exploded/prodotti-xml?categoria=caschi
```

Il percorso del contesto dipende dalla configurazione di deployment.

## Competenze applicate

- Gestione del ciclo richiesta–risposta HTTP.
- Utilizzo di Servlet, JSP e attributi della richiesta.
- Applicazione del pattern MVC.
- Gestione delle sessioni e separazione tra accesso pubblico e amministrativo.
- Operazioni CRUD su un database documentale.
- Generazione XML con StAX e utilizzo di schemi XSD.
- Aggiornamento dell’interfaccia tramite AJAX.
- Configurazione delle credenziali esterna al codice Java.

## Prossimi sviluppi

- Collegare il frontend agli XML generati da Jakarta.
- Estendere le funzionalità del modulo Spring Boot.
- Integrare il carrello con i dati persistenti.
- Aggiungere test automatici sui flussi principali.

## Autore

**Simone Sottile**

Progetto universitario — Università degli Studi di Palermo.
