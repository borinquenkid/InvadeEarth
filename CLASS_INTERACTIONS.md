# Class Interactions & Architecture

The `InvadeEarth` application operates primarily as a thick client utilizing an asynchronous RPC mechanism (via `DualRPC`) for real-time game state synchronization. Below is an overview of the primary classes, their functions, and how they interact to drive the application loop.

## Core Domain Models
Located in `org.invade` and `org.invade.rules`.

*   **`Board`**: The central repository of the game state. It contains lists of `Territory`, `Continent`, `Player`, `Card`, and `PlayableDeck`. Crucially, it stores the current `TurnMode` (what the game is currently waiting for, such as reinforcements, attacks, or acknowledgment). It maintains a list of `BoardMessageListener`s and fires events (like text chats) out to them.
*   **`Territory` / `Continent`**: Represent the physical game map. `Territory` maps explicitly to adjacent territories and holds the current `Force` occupying it and its `Player` owner. **Note:** Due to historical design, `Territory` is tightly coupled with `java.awt.Polygon` and `java.awt.Point` for UI rendering.
*   **`Player`**: Represents a game participant (human or AI). Contains their currently owned `Force` reinforcements, `Card` hand, and their chosen `Agent`. Also heavily coupled with `java.awt.Color` and `BufferedImage`.
*   **`Agent`**: The decision-making interface. Concrete subclasses include `LocalHumanAgent` (which yields to GUI input), `RandomAgent`, `AlphaAgent`, etc.
*   **`Rules`**: Defines the boundaries of gameplay (max dice, unit types available, starting deck generation). Evaluated heavily by `GameAlgorithm`.

## Execution and Control Flow
Located in `org.invade`.

*   **`InvadeEarth` (Main Class)**: Acts as the primary Swing UI `JFrame` AND the primary controller. It implements `BoardMessageListener` and `NetworkMessageListener`. It holds the `MapCanvas` and side-panel UI components.
*   **`GameThread`**: A background thread running the game loop. It takes the `Board` and yields control to a `GameAlgorithm` (which implements the rules of Risk-style gameplay). `GameThread` uses a `BlockingQueue` (via the `put()` and `take()` methods) to wait for inputs.
*   **`XMLHandler`**: The entire game state is serialized into XML strings using JDOM. Anytime a move is made or a game is loaded, `XMLHandler` converts the `Board` into XML to be sent over the wire or saved to disk.

## Networking (`DualRPC` / `gameserver` Package)
Located in `org.invade.gameserver`.

*   **`MessageSynchronizer`**: The source of truth on the Server. It ensures that moves requested by clients have the correct `lastTimestamp` to prevent race conditions or simultaneous conflicting moves.
*   **`Server` / `ServerHandler`**: Runs the `DualRpcServer`. `ServerHandler` processes incoming moves (via `sendMove`) from clients. If valid, it synchronizes the timestamp and broadcasts the new game state/move back to all clients using `sendEveryone`.
*   **`Client` / `ClientHandler`**: Connects to the server. Listens for async RPC calls. When `receiveNetworkMessage` is fired by the server, `ClientHandler` forwards it to `InvadeEarth.receiveNetworkMessage(String)`.

## Data Flow Diagram (The Game Loop)

1.  **Wait for Input**: The `GameThread` executes game rules and reaches a point where it needs input (e.g., waiting for a human to click a territory). It blocks on `queue.take()`.
2.  **User Action**: A user clicks the `MapCanvas`.
3.  **UI Event**: `InvadeEarth` (via an Action/Mouse Listener) translates that click into an `Object` (e.g., a `Territory` reference or a `SpecialMove`).
4.  **Local Validation & Dispatch**: `InvadeEarth.put(Object)` is called. It uses `MoveVerifier` to check if the move is legal.
5.  **Network Transmission**: If legal and network-connected, `InvadeEarth` uses `XMLHandler` to serialize the move to XML. It sends this XML to the `ClientHandler` -> `ServerHandler`.
6.  **Server Verification**: `ServerHandler` / `MessageSynchronizer` checks the timestamp. If valid, the Server broadcasts the XML move back to **all** connected clients.
7.  **Client Reception**: `ClientHandler` receives the async broadcast and calls `InvadeEarth.receiveNetworkMessage(String)`.
8.  **State Application**: `InvadeEarth` parses the XML into the `Object` move. It finally calls `gameThread.put(Object)`, which drops the move into the `BlockingQueue`.
9.  **Game Advances**: `GameThread` wakes up, applies the move to the `Board`, updates the `TurnMode`, and the UI redraws via `mapCanvas.repaint()`.

## UI Rendering (View Layer)
*   **`MapCanvas`**: A massive Swing `JPanel` that overrides `paintComponent`. It loops through `board.getTerritories()` and draws the `Polygon` shapes, fills them with `Player` colors, and overlays `Icon` and `Image` assets directly onto the canvas.
*   **UI/Model Coupling**: Because `MapCanvas` directly calls `territory.getShape()`, separating the domain models from the UI requires a significant rewrite to introduce a mapping layer (e.g., `BoardView`), as well as altering `XMLHandler` to serialize data primitives rather than `java.awt.Polygon` objects.