# Proiect Joc 5x5 - Structura și Ghid Implementare

## 1. Ce am făcut deja ✅

### ChatModel (Domeniu)
Entitățile de bază pentru joc:
- ✅ `GameStatus.java` - enum (IN_PROGRESS, WON, LOST)
- ✅ `CellType.java` - enum (TRAP, FREE)
- ✅ `GameConfiguration.java` - tabel configurații (5x5)
- ✅ `GameConfigurationCell.java` - fiecare celulă a tablei
- ✅ `GameSession.java` - sesiune de joc pe user
- ✅ `GameMove.java` - fiecare mutare/alegere a jucătorului

### ChatPersistence (ORM + Repository)
- ✅ `HibernateUtils.java` - actualizat cu noile entități
- ✅ `IGameConfigurationRepository.java` interface
- ✅ `IGameConfigurationCellRepository.java` interface
- ✅ `IGameSessionRepository.java` interface (cu custom queries)
- ✅ `IGameMoveRepository.java` interface (cu custom queries)
- ✅ Implementări Hibernate pentru fiecare repository

### ChatServices (Business Logic Interface)
- ✅ `IGameService.java` - 11 metode pentru logica jocului
- ✅ `IGameObserver.java` - observer pattern pentru notificări live
- ✅ `IServicesFacade.java` - actualizat să extinde IGameService

### ChatNetworking (DTO + Protocol)
- ✅ `GameConfigurationDTO.java`
- ✅ `GameConfigurationCellDTO.java`
- ✅ `GameSessionDTO.java`
- ✅ `GameMoveDTO.java`
- ✅ `RankingEntryDTO.java`
- ✅ `StartGameRequestDTO.java`
- ✅ `ChoosePositionRequestDTO.java`
- ✅ `SevicesFacadeJsonProxy.java` - actualizat cu stubs pentru metode joc

---

## 2. Ce trebuie să faci tu, pas cu pas

### PASUL 1: Implementează `GameServiceImpl` în ChatServer
```
ChatServer/src/main/java/org/example/service/GameServiceImpl.java
```

Responsabilități:
- Login validation (username)
- Start game: generare board cu 6 capcane (min 1 per coloană)
- Choose position: validare, calcul puncte (2 * columnIndex), verificare capcană
- Finish game: timestamp, durată, clasament
- Clasament live: Observer pattern pentru notificări
- REST endpoints helper methods

Algoritm pentru generare board:
```
1. Creează 5 coloane
2. Pentru fiecare coloană: pun obligatoriu 1 capcană random
3. Apoi pun aleatoriu 1 capcană suplimentară în rând aleator
4. Asta garantează 6 capcane total și min 1 per coloană
```

### PASUL 2: Populează baza de date cu configurații inițiale
```
ChatPersistence/src/main/java/org/example/config/DatabaseInitializer.java
```

- Creează 1-2 configurații de board (GameConfiguration + GameConfigurationCell)
- Rulează cand se pornește serverul
- Alte configurații pot fi generate dinamic de service

### PASUL 3: Implementează UI în ChatClientFX
```
ChatClientFX/src/main/java/org/example/chatclientfx/gui/GameBoardController.java
ChatClientFX/src/main/java/org/example/chatclientfx/gui/RankingController.java
ChatClientFX/src/main/java/org/example/chatclientfx/gui/GameResultController.java
```

- Ecran 5x5 cu butoane pentru fiecare celulă
- Clasament live (se reîncarcă cand primești notificare de jucător nou)
- Afișaj rezultat: puncte, poziții capcane, rang clasament

### PASUL 4: Implementează REST endpoints în RestServices
```
RestServices/src/main/java/org/example/rest/GameRestController.java
```

REST 1: `GET /rest/games/finished/{username}`
- Returnează toate jocurile finalizate ale user-ului
- Doar jocurile în care a ajuns la coloana 5 (WON)
- Include: board config, mutările, puncte, durată

REST 2: `POST /rest/games/configurations/{configId}/cells/{cellId}`
- Body: `{"cellType": "FREE"}`
- Modifică o celulă din TRAP în FREE
- Returnează celula actualizată

### PASUL 5: Integrare cu ChatServer existență
```
ChatServer/src/main/java/org/example/StartJsonServer.java
```
- Instantiează `GameServiceImpl`
- Registrează ca observer de domeniu
- Semnalează `domainDataChanged("game")` pe finalizare

---

## 3. Schema DB (SQL)

```sql
CREATE TABLE IF NOT EXISTS game_configurations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS game_configuration_cells (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    configuration_id BIGINT NOT NULL,
    row INT NOT NULL,
    col INT NOT NULL,
    cell_type VARCHAR(10) NOT NULL,
    FOREIGN KEY (configuration_id) REFERENCES game_configurations(id),
    UNIQUE KEY (configuration_id, row, col)
);

CREATE TABLE IF NOT EXISTS game_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    configuration_id BIGINT NOT NULL,
    current_column INT NOT NULL DEFAULT 1,
    score INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    duration_seconds BIGINT,
    FOREIGN KEY (configuration_id) REFERENCES game_configurations(id),
    FOREIGN KEY (username) REFERENCES users(username)
);

CREATE TABLE IF NOT EXISTS game_moves (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id BIGINT NOT NULL,
    row INT NOT NULL,
    col INT NOT NULL,
    column_index INT NOT NULL,
    is_trap BOOLEAN NOT NULL,
    points_awarded INT NOT NULL DEFAULT 0,
    played_at TIMESTAMP NOT NULL,
    FOREIGN KEY (session_id) REFERENCES game_sessions(id)
);
```

---

## 4. Flow-ul jocului (pentru implementare server)

1. **Login**: User-ul alege alias (username)
2. **StartGame**: 
   - Verifică user în BD
   - Creează GameSession nou
   - Selectează GameConfiguration (hard-coded 1 sau random)
   - Status = IN_PROGRESS
   - Returnează board-ul gol + clasament curent

3. **ChoosePosition** (x5 pentru coloane 1-5):
   - Validate: row 0-4, col corespunde coloanei curente
   - Check cell: TRAP vs FREE
   - Dacă TRAP: status = LOST, trimite end_time, finish
   - Dacă FREE: 
     - Points += 2 * columnIndex
     - currentColumn ++
     - Salvează GameMove
   - Dacă column == 5 și FREE: status = WON, finish

4. **FinishGame**:
   - Set endTime = now
   - DurationSeconds = (endTime - startTime).seconds
   - Salvează GameSession
   - Notifică toți observerii: `rankingUpdated()`
   - Returnează rezultat cu clasament actualizat

---

## 5. Cerință REST 2 (Modificare celulă)

Endpoint: `POST /rest/games/configurations/{configId}/cells/{cellId}`

Body: `{"cellType": "FREE"}` (din TRAP)

Server-side:
```java
1. Load configuration
2. Load cell cu cellId
3. Validate: cell.configuration_id == configId
4. Update cell.cellType din body
5. Save (repository.update)
6. Returnează updated cell
```

Asta e util pentru testing sau rulare scenario alternative.

---

## 6. Checklist Compilare & Testing

- [ ] Compilează ChatModel
- [ ] Compilează ChatPersistence
- [ ] Compilează ChatServices
- [ ] Compilează ChatNetworking
- [ ] Compilează ChatServer
- [ ] Compilează ChatClientFX
- [ ] Compilează RestServices

- [ ] Server pornește fără erori
- [ ] Logs apare în `ChatServer/logs/chatserver.log`
- [ ] Client conectare OK
- [ ] Start game → board generat
- [ ] Choose position → mutare validă
- [ ] Clasament update live
- [ ] REST 1 → Postman request OK
- [ ] REST 2 → Java client test OK

---

## 7. Next Steps - După ce termini ce mai sus

1. **Websocket pentru notificări live** (optional dar bun pentru UX)
2. **Caching clasament** (dacă prea lent)
3. **Game replay** (afișare mutări anterioare)
4. **Statistici pe user** (total wins, best score, etc)
5. **Multiplayer games** (extensie viitoare)

---

## 8. Alte Note

- `User` rămâne intact, nu-l atingi
- ORM = Hibernate, și-n schema noastră doar GameConfiguration* și GameSession* sunt JPA
- UserRepository rămâne JDBC vechi
- Logging cu Log4j2 (deja ai fișierele de config)
- Pattern: Repository → Service → Controller REST
- Observere: DomainUpdatePublisher triggerează notificări

---

Baftă! Dacă ai întrebări pe drumul implementării, zimi pe care parte stai blocat.

