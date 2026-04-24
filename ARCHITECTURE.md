# InvadeEarth Architecture Summary

`InvadeEarth` is a risk-like strategy game built in Java and Kotlin. The application structure relies on a common modular architecture, using standard Swing/AWT for the UI and DualRPC for the client-server network communication.

## Core Modules and Technologies

- **UI Framework:** Standard Java Swing and AWT (`JFrame`, `JPanel`, etc.).
- **Build System:** Maven (`pom.xml`), with mixed Java and Kotlin source directories using the `kotlin-maven-plugin`. The code is compiled to target Java 21.
- **Networking:** `DualRPC` library (com.retrogui.dualrpc), utilizing an asynchronous remote procedure call system to facilitate real-time updates and game state synchronization between the server and clients.
- **Audio:** Custom `SoundDriver` using standard `javax.sound.sampled` API.

## Code Organization (`common/src/main/`)

### `org.invade` & `org2.invade`

The core game logic and UI are structured around these packages. Originally written in Java (`org.invade`), several components have been transitioned or written in Kotlin (`org2.invade`).

#### 1. Main Client GUI & Game Loop (`org.invade.InvadeEarth`, `org2.invade.gui.InvadeEarth`)
- **`InvadeEarth`** and its Kotlin counterparts manage the primary client execution and the main game window.
- The UI contains map canvases (`MapCanvas.java`), sidebars for tracking resources and territories, and cards/dice interfaces.
- Uses `BoardMessageListener` and `NetworkMessageListener` interfaces to listen for logic and game-state updates.

#### 2. Game State and Logic (`org.invade.Board`, `org.invade.Territory`, `org.invade.Rules`)
- **`Board`**: Holds the entire game state. Maintains lists of territories, continents, players, active game rules, decks, and handles turn tracking (`TurnMode`).
- **`Territory`**: Represents individual game map regions. Tracks its owner (`Player`), the occupying `Force`, the `TerritoryType` (LAND, WATER, etc.), its geographical `Shape` (Polygon), and its adjacent edge links.
- **`Rules`**: An interface providing game rule configurations, unit capacities, max attack/defense dice counts, and specific scenarios like the availability of special units.

#### 3. Client/Server Model (`org.invade.gameserver.*`, `org2.invade.gameserver.*`)
The architecture handles multiplayer functionality via a dedicated server mechanism:
- **`Server.java` / `Server.kt`**: Main entry points to initialize the `DualRpcServer`.
- **`Client.java`**: Acts as the network stub connecting the user's GUI to the Game Server using `DualRpcClient`.
- **`ServerHandler` / `ClientHandler`**: Used as endpoint mappings by DualRPC for synchronous and asynchronous messaging passing over the network to apply commands such as drawing cards or moving pieces.

#### 4. AI and Agents (`org.invade.Agent`, `org.invade.agents.*`)
- The `Agent` abstract class determines how a player's logic operates on the board.
- Subclasses like `RandomAgent`, `AlphaAgent`, `BetaAgent`, and `ReplayAgent` implement different deterministic and non-deterministic logic sequences.
- `LocalHumanAgent` is used as a proxy allowing humans to perform actions through the Swing GUI.

#### 5. Decks and Cards (`org.invade.commandcards.*`, `org.invade.miraclecards.*`)
The game is heavy on modifier cards, structured mostly under `CommandCard` and `MiracleCard` interfaces/abstracts. These allow users to invoke complex abilities dynamically (e.g., Nukes, Truces, Special Forces).

## Build Setup & Migrations

The project was originally written for Java 8. It has been successfully migrated to use modern Java releases:
- The base package was bumped to support Java 21 (`<maven.compiler.source>21</maven.compiler.source>`).
- Sun's proprietary and deprecated `sun.audio` packages were completely replaced by the standard and highly compatible `javax.sound.sampled` libraries via the `SoundDriver` class refactoring.