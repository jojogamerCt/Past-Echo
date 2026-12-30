# Past Echo — Italiano

Past Echo per Minecraft Java Edition 26.3 registra fino a dieci secondi di movimento e azioni, poi evoca un'eco trasparente che ripete il passato mentre il giocatore continua ad agire.

## Novità della versione 1.0.1

- La skin del proprietario viene colorata come un fantasma in tempo reale con un livello trasparente compatibile con gli shader. La texture originale non viene modificata.
- Le particelle blu dell'eco sono state rimosse.
- L'eco riceve una copia completa dell'inventario per ogni fotogramma registrato: barra rapida e slot selezionato, armatura, mano principale e secondaria. In sopravvivenza, i blocchi piazzati dall'eco vengono presi dall'inventario del giocatore: se mancano, l'eco salta quel piazzamento.
- Le animazioni della mano principale e secondaria vengono sincronizzate per clic sinistro, attacchi, distruzione, interazioni con clic destro, uso degli oggetti e piazzamento.
- Può ripetere il piazzamento e la distruzione dei blocchi vanilla e attaccare l'entità registrata quando è ancora viva e vicina.
- Tutti gli oggetti vanilla vengono mostrati e animati nella mano corretta durante l'uso registrato.
- L'HUD in alto a sinistra mostra ora la ricarica di 12 secondi e torna correttamente su `ECO PRONTA` al termine.

Le azioni che modificano il mondo sono convalidate dal server: devono avvenire nella dimensione registrata, in un chunk già caricato e entro sei blocchi dall'eco. I blocchi distrutti vengono inoltre verificati per identità. Le copie degli oggetti restano solo nella registrazione. Con `echoConsumesItems` su `false` l'eco piazza i blocchi gratis (in sopravvivenza permette di duplicarli).

## Comandi e tasti

- `R`: avvia o interrompe la registrazione.
- `V`: riproduce l'ultima registrazione.
- `B`: cancella la registrazione.

Tutti i tasti sono rimappabili. Sono disponibili anche `/pastecho record`, `stop`, `replay`, `clear`, `status` e i comandi amministrativi descritti in [README.md](README.md).

## Requisiti e compilazione

Richiede Minecraft 26.3, Fabric Loader 0.19.5 o successivo, Fabric API 0.162.0+26.3 o successiva e Java 25. Per compilare: `gradlew.bat clean build`. Consulta [TESTING.md](TESTING.md) per la verifica completa.