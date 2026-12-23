# MotorShop 🏍️

E-commerce di prodotti per motociclisti sviluppato per il corso di **Web Systems Design & Architecture** dell’Università degli Studi di Palermo, A.A. 2026–27.

Con il secondo assignment, il catalogo e il carrello del primo rilascio sono collegati a due servizi Java indipendenti. **Jakarta EE** gestisce prodotti e disponibilità su MongoDB Atlas. **Spring Boot** gestisce il negozio, il carrello e gli ordini su MySQL.

[Architettura](#architettura) · [Checkout](#checkout) · [Avvio in locale](#avvio-in-locale) · [API](#api) · [Prova del flusso](#prova-del-flusso)

## Funzionalità

| Area | Cosa puoi fare |
|---|---|
| Catalogo | Sfogliare caschi, gomme, abbigliamento, accessori e manutenzione. Cercare per nome, marca o descrizione e ordinare per nome o prezzo. |
| Dettaglio prodotto | Aprire la scheda con foto, descrizione, prezzo e disponibilità. |
| Carrello | Aggiungere articoli, cambiare le quantità e rimuovere prodotti. Il contatore, i subtotali e il totale si aggiornano tramite AJAX. |
| Ordini | Confermare l’acquisto, consultare lo storico, aprire i dettagli di un ordine e aggiungere di nuovo un articolo al carrello. |
| Amministrazione | Accedere con credenziali, inserire e modificare prodotti, segnarli come esauriti e ripristinarne la disponibilità. |

**Ambito del secondo rilascio.** L’amministratore accede con una sessione HTTP. Il negozio usa un unico cliente di prova (`utente_id = 1`), quindi tutti i visitatori condividono carrello e storico. Il checkout registra l’ordine senza elaborare pagamenti.

## Architettura

```mermaid
flowchart LR
    C[Cliente] -->|HTML e AJAX| S[Spring Boot · 8080]
    S -->|Spring Data JPA| SQL[(MySQL)]
    S -->|WebClient · XML e immagini| J[Jakarta EE · 8081]
    A[Amministratore] -->|Servlet e JSP| J
    J -->|MongoDB Java Sync Driver| M[(MongoDB Atlas)]
```

Il browser del cliente invia le richieste alla stessa origine che serve il frontend. [CatalogoController](spring-backend/src/main/java/com/example/motorshop/controller/CatalogoController.java) inoltra le richieste del catalogo a Jakarta tramite [CatalogoClient](spring-backend/src/main/java/com/example/motorshop/client/CatalogoClient.java). Questo permette di usare percorsi relativi per XML e immagini ed evita richieste cross-origin dal browser. Ogni servizio accede esclusivamente al proprio database.

### Come sono divise le responsabilità

| Livello | [Spring Boot](spring-backend/src/main) | [Jakarta EE](jakarta-backend/src/main) |
|---|---|---|
| Presentazione | HTML, CSS, JavaScript e jQuery per catalogo e carrello. Thymeleaf per conferma e storico. | JSP ed Expression Language per login e amministrazione. |
| Controller | `CatalogoController`, `CarrelloController` e `OrdineController` | Servlet per le API pubbliche e le operazioni amministrative |
| Logica applicativa | `CarrelloService` e `OrdineService` | `ProdottoService` |
| Accesso ai dati | Repository Spring Data JPA e Hibernate | `ProdottoRepository` e client MongoDB condiviso |

- **MVC in Jakarta.** [ModificaProdottoServlet](jakarta-backend/src/main/java/com/example/jakartabackend/mvc/ModificaProdottoServlet.java) recupera il bean `Prodotto` tramite il servizio, lo inserisce nella richiesta e la inoltra alla [JSP di modifica](jakarta-backend/src/main/webapp/WEB-INF/admin/modifica-prodotto.jsp). Il salvataggio avviene con `POST`. Le servlet amministrative verificano il flag `loggedIn` e il logout invalida la sessione.
- **MVC in Spring.** [OrdineController](spring-backend/src/main/java/com/example/motorshop/controller/OrdineController.java) passa a Thymeleaf i dati per le pagine di conferma e storico. Quando il cliente espande un ordine, `@ResponseBody` restituisce i dettagli in XML e [ordini.js](spring-backend/src/main/resources/static/js/ordini.js) aggiorna la tabella.
- **Scambio dei dati.** Jakarta genera gli XML con StAX. Per il singolo articolo, `CatalogoClient.prodotto(id)` esegue la richiesta HTTP e `datiProdotto(id)` legge dalla risposta nome, prezzo, immagine e disponibilità.

### Catalogo e persistenza

MongoDB conserva i documenti nella collezione `prodotti`. La query filtra per categoria e usa `$sample` per estrarre **fino a cinque prodotti**. Ricerca e ordinamento si applicano ai risultati caricati nel browser. Il campo numerico `id` identifica il prodotto in entrambi i servizi. Il campo interno `_id` resta in MongoDB.

Le [foto dei prodotti](jakarta-backend/src/main/webapp/immagini) risiedono in Jakarta. Il documento e l’XML contengono il percorso relativo, ad esempio `immagini/caschi/casco-carbonio.jpg`. Il logo del negozio rimane in Spring Boot.

| Tabella MySQL | Dati conservati |
|---|---|
| `carrello` | Una riga per coppia univoca `utente_id` e `prodotto_id`, con la quantità. |
| `ordine` | Identificativo, utente, data e totale dell’acquisto. |
| `dettaglio_ordine` | Una riga per prodotto acquistato, collegata all’ordine tramite `ordine_id`. Conserva ID prodotto, nome, prezzo unitario, quantità e percorso della foto. |

Il carrello mostra i dati correnti del catalogo. Lo storico legge i valori salvati al momento dell’acquisto, quindi una modifica successiva del prezzo lascia invariati i vecchi ordini.

## Checkout

1. [carrello.js](spring-backend/src/main/resources/static/js/carrello.js) invia a Spring i prezzi mostrati al cliente, associati agli ID dei prodotti.
2. [OrdineService](spring-backend/src/main/java/com/example/motorshop/service/OrdineService.java) legge le quantità da MySQL e richiede a Jakarta i dati aggiornati di ogni articolo.
3. Se un prezzo è cambiato, il checkout si interrompe. Se un prodotto è diventato `Esaurito`, il servizio lo rimuove dal carrello. In entrambi i casi Spring risponde con `409 Conflict`, il browser mostra l’avviso e ricarica il carrello prima di una nuova conferma.
4. Se i controlli passano, il servizio calcola il totale con `BigDecimal`, salva ordine e dettagli e svuota il carrello nella stessa transazione. Spring restituisce `201 Created` con l’ID che il browser usa per aprire la conferma.

L’azione amministrativa **Segna come esaurito** aggiorna la disponibilità e conserva il documento in MongoDB. Il prodotto resta consultabile per ID e può tornare in vendita.

## Avvio in locale

Servono JDK 17, Apache Tomcat 11, MySQL e un cluster MongoDB Atlas accessibile dalla macchina di sviluppo. Entrambi i moduli includono il Maven Wrapper. Esegui i comandi dalla radice del repository. Su Windows usa `mvnw.cmd` al posto di `./mvnw`.

### 1. Configura MongoDB e l’accesso amministrativo

In Atlas autorizza l’IP di sviluppo e crea un utente del database con accesso in lettura e scrittura a `motorshop`. In `mongosh`, collegato al cluster, crea l’indice univoco sull’ID applicativo.

```javascript
use motorshop
db.prodotti.createIndex({ id: 1 }, { unique: true })
```

Crea la cartella `jakarta-backend/config` e il file `mongodb.properties` al suo interno. Sostituisci i segnaposto con i dati locali. Il file è escluso da Git.

```properties
mongodb.uri=mongodb+srv://DB_USER:DB_PASSWORD@CLUSTER.mongodb.net/
mongodb.database=motorshop
admin.username=ADMIN_USER
admin.password=ADMIN_PASSWORD
```

In [web.xml](jakarta-backend/src/main/webapp/WEB-INF/web.xml) aggiorna il valore di `motorshop.config` con il **percorso assoluto** del file sulla tua macchina. Il listener MongoDB e la servlet di login leggono questo parametro dal `ServletContext`.

```xml
<context-param>
    <param-name>motorshop.config</param-name>
    <param-value>/percorso/assoluto/MotorShop/jakarta-backend/config/mongodb.properties</param-value>
</context-param>
```

### 2. Avvia Jakarta EE

Configura il connettore HTTP di Tomcat sulla porta `8081`. In IntelliJ puoi distribuire l’artefatto WAR exploded con contesto `/jakarta_backend_war_exploded`. Per generare il WAR da terminale usa il comando seguente.

```bash
(cd jakarta-backend && ./mvnw clean package)
```

Per mantenere lo stesso contesto con Tomcat standalone, copia `jakarta-backend/target/jakarta-backend-1.0-SNAPSHOT.war` in `webapps` con il nome `jakarta_backend_war_exploded.war` e avvia Tomcat. Se scegli un contesto diverso, aggiorna anche `catalogo.base-url` in Spring.

Apri il [login amministratore](http://localhost:8081/jakarta_backend_war_exploded/login). Se il catalogo è vuoto, usa **Inserisci un prodotto** per creare un primo articolo con una foto già inclusa nel progetto.

| Campo | Valore di esempio |
|---|---|
| ID | `501` |
| Nome | Casco integrale |
| Categoria | Caschi |
| Descrizione | Calotta in fibra di carbonio |
| Prezzo | `420.00` |
| Marca | AGV |
| Percorso immagine | `immagini/caschi/casco-carbonio.jpg` |
| Disponibilità | Disponibile |

Il servizio salva il prezzo come `Decimal128`. Puoi controllare subito la [risposta XML del prodotto 501](http://localhost:8081/jakarta_backend_war_exploded/prodotto-xml?id=501).

### 3. Configura MySQL e avvia Spring Boot

Crea il database con un account MySQL autorizzato.

```sql
CREATE DATABASE IF NOT EXISTS motorshop CHARACTER SET utf8mb4;
```

Controlla i valori in [application.properties](spring-backend/src/main/resources/application.properties). Con `ddl-auto=update` Hibernate crea o aggiorna le tabelle all’avvio.

```properties
catalogo.base-url=http://localhost:8081/jakarta_backend_war_exploded
spring.datasource.url=jdbc:mysql://localhost:3306/motorshop
spring.jpa.hibernate.ddl-auto=update
```

Per tenere le credenziali locali fuori dal repository, imposta `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` nell’ambiente del processo Spring Boot o nella configurazione di esecuzione dell’IDE. L’utente deve poter creare e aggiornare le tabelle.

```bash
(cd spring-backend && ./mvnw spring-boot:run)
```

Apri il [catalogo](http://localhost:8080/), il [carrello](http://localhost:8080/carrello.html) o lo [storico ordini](http://localhost:8080/ordini).

## API

### Jakarta EE · Catalogo pubblico

I percorsi sono relativi al contesto di Tomcat. Le richieste al catalogo sono pubbliche.

| Metodo | Percorso | Risposta |
|---|---|---|
| GET | `/prodotti-xml?categoria=caschi` | XML con il campione della categoria. Se omessa, Jakarta usa `caschi`. |
| GET | `/prodotto-xml?id=501` | XML con un singolo prodotto, oppure `404` per un ID inesistente. |
| GET | `/immagini/{categoria}/{nome}` | File dell’immagine del prodotto. |

### Spring Boot · Negozio

I percorsi sono relativi a `http://localhost:8080`.

| Metodo | Percorso | Risposta |
|---|---|---|
| GET | `/prodotti-xml?categoria=caschi` | XML restituito da Jakarta. Spring richiede il parametro `categoria`. |
| GET | `/immagini/{categoria}/{nome}` | Immagine recuperata da Jakarta. |
| GET | `/carrello` | XML con gli articoli del carrello. |
| GET | `/carrello/quantita` | Somma delle quantità per il contatore. |
| POST | `/carrello/aggiungi?id=501` | Aggiunge un’unità e restituisce il conteggio aggiornato. |
| PUT | `/carrello/modifica?id=501&quantita=2` | Aggiorna la quantità e restituisce `204`. |
| DELETE | `/carrello/rimuovi?id=501` | Rimuove la riga e restituisce `204`. |
| POST | `/ordini/checkout` | Riceve un oggetto JSON come `{"501":420.00}` e restituisce l’ID dell’ordine creato. |
| GET | `/ordini/conferma/{id}` | Pagina HTML con numero e totale dell’ordine. |
| GET | `/ordini` | Pagina HTML con gli ordini dal più recente. |
| GET | `/ordini/{id}/dettagli` | XML con gli articoli acquistati, nello stesso formato del carrello. |

<details>
<summary>Esempi di risposta XML per il prodotto 501 e per il carrello</summary>

```xml
<prodotti categoria="caschi">
    <prodotto>
        <id>501</id>
        <nome>Casco integrale</nome>
        <descrizione>Calotta in fibra di carbonio</descrizione>
        <prezzo>420.00</prezzo>
        <marca>AGV</marca>
        <immagine>immagini/caschi/casco-carbonio.jpg</immagine>
        <disponibilita>Disponibile</disponibilita>
    </prodotto>
</prodotti>
```

```xml
<carrello>
    <elemento>
        <idProdotto>501</idProdotto>
        <nome>Casco integrale</nome>
        <prezzoUnitario>420.00</prezzoUnitario>
        <quantita>2</quantita>
        <immagine>immagini/caschi/casco-carbonio.jpg</immagine>
    </elemento>
</carrello>
```

</details>

## Prova del flusso

1. Con il prodotto di esempio disponibile e il carrello vuoto, aggiungi il casco e porta la quantità a due. Ricarica la pagina per verificare che il totale resti **840,00 €**.
2. Lascia aperto il carrello. In una seconda scheda, modifica il prezzo del casco a **450,00 €** dall’amministrazione.
3. Procedi all’ordine. Il primo tentativo mostra l’avviso e aggiorna il totale a **900,00 €**. Conferma di nuovo per registrare l’ordine.
4. Apri **I miei ordini**, espandi i dettagli e aggiungi di nuovo il casco al carrello. Apri il carrello e, nell’altra scheda, segna il casco come esaurito.
5. Riprova il checkout. L’articolo viene rimosso e il vecchio ordine mantiene quantità e prezzo d’acquisto. Per ripetere la prova, ripristina prezzo e disponibilità dall’amministrazione.

## Limiti noti e prossimi sviluppi

- Il frontend gestisce il carrello vuoto. Lo schema XSD del primo assignment richiede almeno un elemento, quindi la risposta `<carrello/>` resta un caso da allineare.
- Il pulsante di checkout si disabilita durante l’invio. Due richieste simultanee sullo stesso carrello possono ancora causare un errore HTTP 500. Un prossimo intervento riguarda la gestione di questo conflitto lato server.
- Il prossimo rilascio prevede l’autenticazione dei clienti con Spring Security e la separazione di carrelli e ordini per account.

---

**Simone Sottile** · Università degli Studi di Palermo · Web Systems Design & Architecture
