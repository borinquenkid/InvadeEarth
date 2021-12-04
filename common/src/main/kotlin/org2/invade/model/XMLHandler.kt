/*
 * XMLHandler.java
 *
 * Created on June 23, 2005, 1:21 PM
 *
 */
package org2.invade.model

import org.jdom.Document
import org.jdom.Element
import org.jdom.JDOMException
import org.jdom.Text
import org.jdom.input.SAXBuilder
import org.jdom.output.Format
import org.jdom.output.XMLOutputter
import org2.invade.agents.Agent
import org2.invade.agents.RemoteAgent
import org2.invade.gui.InvadeEarth
import org2.invade.gui.SoundDriver
import org2.invade.model.Player.Companion.getDefaultColor
import org2.invade.resources.ResourceAnchor
import org2.invade.thread.GameThread
import java.awt.Color
import java.awt.Point
import java.awt.Polygon
import java.beans.XMLDecoder
import java.beans.XMLEncoder
import java.io.*

object XMLHandler {
    const val VERSION = "version"
    const val INDEX = "index"
    const val GAME = "game"
    const val BOARD = "board"
    const val WIDTH = "width"
    const val HEIGHT = "height"
    const val PLAYER_COUNT = "players"
    const val NAME = "name"
    const val CONTINENT = "continent"
    const val CONTINENT_BONUS = "bonus"
    const val TERRITORY = "territory"
    const val LANDING_SITE = "landingSite"
    const val DEVASTATED = "devastated"
    const val PLAGUE = "plague"
    const val POINT = "point"
    const val POLYGON = "polygon"
    const val X = "x"
    const val Y = "y"
    const val TERRITORY_TYPE = "territoryType"
    const val EDGE = "edge"
    const val EDGE_TYPE = "edgeType"
    const val MOVE_LIST = "moveList"
    const val LONG = "long"
    const val INT = "int"
    const val SPECIAL_MOVE = "specialMove"
    const val FORCE = "force"
    const val SPECIAL_UNIT = "specialUnit"
    const val REGULAR_UNITS = "regularUnits"
    const val CARD = "card"
    const val DECK = "deck"
    const val PLAYER = "player"
    const val RULES = "rules"
    const val TERRITORY_DUPLE = "territoryDuple"
    const val FORCE_PLACEMENT = "forcePlacement"
    const val IMAGE = "image"
    const val TEXT = "text"
    const val PLAYER_LIST = "playerList"
    const val SESSION_ID = "sessionID"
    const val AGENT = "agent"
    const val COLOR = "color"
    const val NETWORK = "network"
    const val WAIT = "wait"
    const val CONTINUE = "continue"
    const val LOAD_INCLUDED_MAP = "loadIncludedMap"
    const val IGNORE_SESSION_ID: Long = -1
    @JvmStatic
    fun toString(document: Document?): String {
        val outputter = XMLOutputter(Format.getPrettyFormat())
        return outputter.outputString(document)
    }

    @JvmStatic
    fun parseDocument(string: String?): Document? {
        return try {
            val parser = SAXBuilder()
            parser.build(StringReader(string))
        } catch (e: IOException) {
            null
        } catch (e: JDOMException) {
            null
        }
    }

    @JvmStatic
    fun writeDocument(file: File?, document: Document?): Boolean {
        val out: OutputStream
        out = try {
            FileOutputStream(file)
        } catch (e: FileNotFoundException) {
            return false
        }
        val outputter = XMLOutputter(Format.getPrettyFormat())
        try {
            outputter.output(document, out)
        } catch (e: IOException) {
            return false
        }
        return true
    }

    @JvmStatic
    fun readDocument(file: File?): Document? {
        val `in`: InputStream
        `in` = try {
            FileInputStream(file)
        } catch (e: FileNotFoundException) {
            return null
        }
        return readDocument(`in`)
    }

    @JvmStatic
    fun readDocument(`in`: InputStream?): Document? {
        val document: Document
        document = try {
            val parser = SAXBuilder()
            parser.build(`in`)
        } catch (e: IOException) {
            return null
        } catch (e: JDOMException) {
            return null
        }
        return document
    }

    @JvmStatic
    fun load(file: File?, board: Board): Boolean {
        return load(readDocument(file), board, null)
    }

    @JvmStatic
    fun load(
        document: Document?, board: Board,
        gameThreadHolder: HasGameThread?
    ): Boolean {
        if (document == null) {
            return false
        }
        try {
            parseGameDocument(document, board, gameThreadHolder)
        } catch (e: InvalidXMLException) {
            return false
        }
        return true
    }

    @JvmStatic
    fun save(file: File?, board: Board): Boolean {
        return writeDocument(file, createGameDocument(board))
    }

    fun createGameDocument(board: Board): Document {
        return createGameDocument(null, board, null)
    }

    @JvmStatic
    @JvmOverloads
    fun createGameDocument(
        originalBoardState: Document?, board: Board,
        log: List<Any?>?, addPlayerData: Boolean = false, loadedDefaultMapPath: String? = null
    ): Document {
        val root = Element(GAME)
        root.setAttribute(VERSION, InvadeEarth.VERSION)
        val playerCount = board.players.size
        if (playerCount > 0) {
            root.setAttribute(PLAYER_COUNT, Integer.toString(playerCount))
        }
        val result = Document(root)
        if (addPlayerData && originalBoardState != null) {
            try {
                root.addContent(extractPlayerListElement(originalBoardState))
            } catch (ex: InvalidXMLException) {
                ex.printStackTrace() // Should not happen
            }
        }
        root.addContent(createElement(board.rules))
        if (originalBoardState != null) {
            try {
                if (loadedDefaultMapPath != null) {
                    // include only an instruction to load the board
                    // from the included maps
                    root.addContent(Element(BOARD).addContent(Element(LOAD_INCLUDED_MAP).addContent(loadedDefaultMapPath)))
                } else {
                    // include complete board XML info
                    root.addContent(extractBoardElement(originalBoardState))
                }
            } catch (ex: InvalidXMLException) {
                ex.printStackTrace() // Should not happen
            }
        } else {
            root.addContent(createElement(board))
        }
        if (log != null) {
            root.addContent(createElement(board, log))
        }
        return result
    }

    fun createElement(name: String?, value: Int): Element {
        return Element(name).addContent(Text(Integer.toString(value)))
    }

    fun createElement(name: String?, value: Long): Element {
        return Element(name).addContent(Text(java.lang.Long.toString(value)))
    }

    fun createElement(name: String?, value: Enum<*>?): Element {
        return Element(name).addContent(Text(value!!.name))
    }

    fun createElement(name: String?, value: Any?): Element {
        return Element(name).addContent(Text(value.toString()))
    }

    fun addFlag(parent: Element, name: String?, value: Boolean) {
        if (value) {
            parent.addContent(Element(name))
        }
    }

    fun createIndexReference(name: String?, index: Int): Element {
        return Element(name).setAttribute(INDEX, Integer.toString(index))
    }

    fun <E> addIndexReference(
        parent: Element, name: String?,
        `object`: E, list: List<E>
    ) {
        val index = list.indexOf(`object`)
        if (index >= 0) {
            parent.addContent(createIndexReference(name, index))
        }
    }

    fun createElement(board: Board): Element {
        val result = Element(BOARD)
        result.addContent(createElement(WIDTH, board.size.width))
        result.addContent(createElement(HEIGHT, board.size.height))
        if (board.mapImage != null) {
            result.addContent(createElement(IMAGE, board.mapImage))
        }
        for (continent in board.continents) {
            result.addContent(createElement(continent, board))
        }
        for (territory in board.territories) {
            result.addContent(createElement(territory, board))
        }
        return result
    }

    fun createElement(point: Point): Element {
        val result = Element(POINT)
        result.addContent(createElement(X, point.x))
        result.addContent(createElement(Y, point.y))
        return result
    }

    fun createElement(continent: Continent, board: Board?): Element {
        val result = Element(CONTINENT)
        result.addContent(createElement(NAME, continent.name))
        result.addContent(createElement(CONTINENT_BONUS, continent.bonus))
        if (continent.color != null) {
            result.addContent(createElement(COLOR, continent.color.rgb))
        }
        return result
    }

    fun createElement(territory: Territory, board: Board): Element {
        val result = Element(TERRITORY)
        result.addContent(createElement(NAME, territory.name))
        result.addContent(createElement(TERRITORY_TYPE, territory.type))
        addFlag(result, LANDING_SITE, territory.isLandingSite)
        addFlag(result, DEVASTATED, territory.isDevastated)
        addFlag(result, PLAGUE, territory.isPlague)
        addIndexReference(result, CONTINENT, territory.continent, board.continents)
        if (!territory.force.isEmpty) {
            result.addContent(createElement(territory.force))
        }
        result.addContent(createElement(territory.center))
        result.addContent(createElement(territory.shape))
        for (to in territory.getAdjacent(true)) {
            result.addContent(
                createElement(
                    board.territories.indexOf(to),
                    territory.getEdgeType(to, true)
                )
            )
        }
        return result
    }

    fun createElement(territoryIndex: Int, edgeType: EdgeType?): Element {
        val result = Element(EDGE)
        result.addContent(createIndexReference(TERRITORY, territoryIndex))
        result.addContent(createElement(EDGE_TYPE, edgeType))
        return result
    }

    fun createElement(polygon: Polygon): Element {
        val result = Element(POLYGON)
        for (i in 0 until polygon.npoints) {
            result.addContent(createElement(Point(polygon.xpoints[i], polygon.ypoints[i])))
        }
        return result
    }

    fun createElement(rules: Rules?): Element {
        return createJavaElement(RULES, rules)
    }

    fun createJavaElement(name: String?, `object`: Any?): Element {
        val out: OutputStream = ByteArrayOutputStream()
        val encoder = XMLEncoder(out)
        encoder.writeObject(`object`)
        encoder.close()
        val document = parseDocument(out.toString())
        val result = document!!.rootElement
        document.removeContent(result)
        return Element(name).addContent(result)
    }

    @JvmStatic
    @JvmOverloads
    @Throws(InvalidXMLException::class)
    fun parseGameDocument(
        document: Document, board: Board,
        gameThreadHolder: HasGameThread?, mySessionID: Long = 0
    ) {
        if (document.rootElement.name == GAME) {
            parsePlayerCount(document.rootElement, board)
            // Since execution order is important, we do not use a for-loop
            var child: Element? = null
            if (document.rootElement.getChild(RULES).also { child = it } != null) {
                parseRules(child, board)
            }
            if (document.rootElement.getChild(BOARD).also { child = it } != null) {
                parseBoard(child, board)
                if (gameThreadHolder != null) {
                    gameThreadHolder.setGameThread(GameThread().start(board))
                }
            }
            if (document.rootElement.getChild(PLAYER_LIST).also { child = it } != null
                && mySessionID != 0L) {
                parsePlayerList(child, board, mySessionID)
            }
            if (document.rootElement.getChild(MOVE_LIST).also { child = it } != null
                && gameThreadHolder != null) {
                parseMoveList(child, board, gameThreadHolder.getGameThread())
            }
        } else {
            throw InvalidXMLException("Missing <game> root element")
        }
    }

    @Throws(InvalidXMLException::class)
    fun extractBoardElement(document: Document): Element {
        return if (document.rootElement.name == GAME) {
            val element = document.rootElement.getChild(BOARD)
                ?: throw InvalidXMLException("Missing <board> element")
            element.clone() as Element
        } else {
            throw InvalidXMLException("Missing <game> root element")
        }
    }

    @Throws(InvalidXMLException::class)
    fun extractPlayerListElement(document: Document): Element {
        return if (document.rootElement.name == GAME) {
            val element = document.rootElement.getChild(PLAYER_LIST)
                ?: throw InvalidXMLException("Missing <board> element")
            element.clone() as Element
        } else {
            throw InvalidXMLException("Missing <game> root element")
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseInt(element: Element?): Int {
        return try {
            element!!.text.toInt()
        } catch (e: NumberFormatException) {
            throw InvalidXMLException(
                "Number format exception in " + element
                        + " with text: " + element!!.text
            )
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseLong(element: Element?): Long {
        return try {
            element!!.text.toLong()
        } catch (e: NumberFormatException) {
            throw InvalidXMLException(
                "Number format exception in " + element
                        + " with text: " + element!!.text
            )
        }
    }

    @Throws(InvalidXMLException::class)
    fun <E> parseIndexReference(element: Element?, list: List<E>): E {
        try {
            return list[element!!.getAttributeValue(INDEX).toInt()]
        } catch (e: NumberFormatException) {
        } catch (e: NullPointerException) {
        } catch (e: IndexOutOfBoundsException) {
        }
        throw InvalidXMLException("Could not resolve index in $element")
    }

    @Throws(InvalidXMLException::class)
    fun <T : Enum<T>?> parseEnum(
        element: Element?,
        enumClass: Class<T>?
    ): T {
        try {
            return java.lang.Enum.valueOf(enumClass, element!!.text)
        } catch (e: IllegalArgumentException) {
        }
        throw InvalidXMLException(
            "Could not resolve enum type in "
                    + element + " with value: " + element!!.text
        )
    }

    @Throws(InvalidXMLException::class)
    fun parsePlayerCount(element: Element, board: Board) {
        try {
            val playerCountString = element.getAttributeValue(PLAYER_COUNT)
            if (playerCountString != null) {
                val playerCount = playerCountString.toInt()
                if (playerCount > 0 && playerCount != board.players.size) {
                    board.players.clear()
                    for (i in 0 until playerCount) {
                        board.players.add(
                            Player(
                                "Player " + (i + 1),
                                getDefaultColor(i)
                            )
                        )
                    }
                }
            }
        } catch (e: NumberFormatException) {
        }
    }

    //    public static List getMove(Document document, int actionId) 
    //    throws InvalidXMLException {
    //        Element movelist;
    //        if( (movelist = document.getRootElement().getChild(MOVE_LIST)) != null ) {
    //            return (List)(movelist.getChildren().get(actionId - 1)); //-1 b/c the list is 0 indexed, but action (movelist) ids are 
    //                                                                     //1 based (b/c .size() of game log used to create actionids) 
    //        }
    //        return null;
    //    }
    @Throws(InvalidXMLException::class)
    fun parseBoard(element: Element?, board: Board) {
        // Load an included map instead of looking for board XML info here
        // if the LOAD_INCLUDED_MAP element is present
        val loadIncludedMap = element!!.getChild(LOAD_INCLUDED_MAP)
        if (loadIncludedMap != null) {
            val includedMapDocument = readDocument(
                ResourceAnchor::class.java.getResourceAsStream(loadIncludedMap.text)
            )
            parseBoard(includedMapDocument!!.rootElement.getChild(BOARD), board)
            return
        }
        board.territories.clear()
        for (`object` in element.getChildren(TERRITORY)) {
            board.territories.add(Territory())
        }
        board.continents.clear()
        for (`object` in element.getChildren(CONTINENT)) {
            board.continents.add(Continent())
        }
        var territoryIndex = 0
        var continentIndex = 0
        for (`object` in element.children) {
            val child = `object` as Element?
            if (child!!.name == WIDTH) {
                board.size.width = parseInt(child)
            } else if (child.name == HEIGHT) {
                board.size.height = parseInt(child)
            } else if (child.name == IMAGE) {
                board.mapImage = child.text
            } else if (child.name == TERRITORY) {
                val territory = board.territories[territoryIndex]
                parseTerritory(child, territory, board)
                territoryIndex++
            } else if (child.name == CONTINENT) {
                val continent = board.continents[continentIndex]
                parseContinent(child, continent)
                continentIndex++
            }
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseContinent(element: Element?, continent: Continent) {
        for (`object` in element!!.children) {
            val child = `object` as Element?
            if (child!!.name == NAME) {
                continent.name = child.text
            } else if (child.name == CONTINENT_BONUS) {
                continent.bonus = parseInt(child)
            } else if (child.name == COLOR) {
                continent.color = Color(parseInt(child))
            }
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseTerritory(
        element: Element?, territory: Territory,
        board: Board
    ) {
        for (`object` in element!!.children) {
            val child = `object` as Element?
            if (child!!.name == NAME) {
                territory.name = child.text
            } else if (child.name == LANDING_SITE) {
                territory.isLandingSite = true
            } else if (child.name == DEVASTATED) {
                territory.setDevastated(true, board)
            } else if (child.name == PLAGUE) {
                territory.isPlague = true
            } else if (child.name == CONTINENT) {
                territory.continent = parseIndexReference(child, board.continents)
            } else if (child.name == TERRITORY_TYPE) {
                territory.type = parseEnum(child, TerritoryType::class.java)
            } else if (child.name == POINT) {
                parsePoint(child, territory.center)
            } else if (child.name == POLYGON) {
                parsePolygon(child, territory.shape)
            } else if (child.name == EDGE) {
                parseEdge(child, territory, board)
            } else if (child.name == FORCE) {
                parseForce(child, board, territory.force)
            }
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseEdge(
        element: Element?, from: Territory,
        board: Board
    ) {
        if (element!!.getChild(TERRITORY) == null
            || element.getChild(EDGE_TYPE) == null
        ) {
            throw InvalidXMLException("Edge is missing data")
        }
        val to = parseIndexReference(
            element.getChild(TERRITORY),
            board.territories
        )
        val edgeType = parseEnum(
            element.getChild(EDGE_TYPE), EdgeType::class.java
        )
        from.setDirectedEdge(to, edgeType, true)
    }

    @Throws(InvalidXMLException::class)
    fun parsePoint(element: Element?, point: Point) {
        for (`object` in element!!.children) {
            val child = `object` as Element?
            if (child!!.name == X) {
                point.x = parseInt(child)
            }
            if (child.name == Y) {
                point.y = parseInt(child)
            }
        }
    }

    @Throws(InvalidXMLException::class)
    fun parsePolygon(element: Element?, polygon: Polygon) {
        polygon.reset()
        val point = Point()
        for (o in element!!.getChildren(POINT)) {
            if (o is Element) {
                parsePoint(o, point)
                polygon.addPoint(point.x, point.y)
            }
        }
    }

    @Throws(InvalidXMLException::class)
    fun parseRules(element: Element?, board: Board) {
        try {
            val `object` = parseJavaObject(element)
                ?: throw InvalidXMLException("Rules tag has invalid data")
            board.rules = (`object` as Rules)
        } catch (e: ClassCastException) {
            throw InvalidXMLException("Rules tag has invalid data")
        }
    }

    /* The parent parameter is an element that was generated by
     * a call to createJavaElement(...). */
    @Throws(InvalidXMLException::class)
    fun parseJavaObject(parent: Element?): Any {
        val element = parent!!.children[0] as Element
        element.detach()
        val document = Document(element)
        val `in`: InputStream = ByteArrayInputStream(toString(document).toByteArray())
        val decoder = XMLDecoder(`in`)
        return try {
            val result = decoder.readObject()
            element.detach()
            parent.addContent(element)
            result
        } catch (e: ArrayIndexOutOfBoundsException) {
            throw InvalidXMLException("Missing data in Java Bean XML")
        }
    }

    /* These methods are for persisting the state of the game after moves have
     * been made.
     */
    @JvmStatic
    fun save(
        file: File?,
        originalBoardState: Document?,
        board: Board,
        gameThread: GameThread
    ): Boolean {
        val log = gameThread.getLog()
        val document =
            createGameDocument(originalBoardState, board, log, true, null)
        return writeDocument(file, document)
    }

    fun createElement(board: Board, log: List<Any?>): Element {
        val result = Element(MOVE_LIST)
        for (`object` in log) {
            if (`object` is Long) {
                result.addContent(createElement(LONG, `object`))
            } else if (`object` is Int) {
                result.addContent(createElement(INT, `object`))
            } else if (`object` is Territory) {
                result.addContent(
                    createIndexReference(
                        TERRITORY,
                        board.territories.indexOf(`object`)
                    )
                )
            } else if (`object` is SpecialMove) {
                result.addContent(createElement(SPECIAL_MOVE, `object`))
            } else if (`object` is Force) {
                result.addContent(createElement(`object` as Force?))
            } else if (`object` is Card) {
                result.addContent(
                    createIndexReference(
                        CARD,
                        board.getAllCards().indexOf(`object`)
                    )
                )
            } else if (`object` is PlayableDeck) {
                result.addContent(
                    createIndexReference(
                        DECK,
                        board.decks.indexOf(`object`)
                    )
                )
            } else if (`object` is Player) {
                result.addContent(
                    createIndexReference(
                        PLAYER,
                        board.players.indexOf(`object`)
                    )
                )
            } else if (`object` is SpecialUnit) {
                result.addContent(
                    createElement(
                        SPECIAL_UNIT,
                        `object` as SpecialUnit?
                    )
                )
            } else if (`object` is TerritoryDuple) {
                val duple = `object`
                result.addContent(
                    Element(TERRITORY_DUPLE)
                        .addContent(
                            createIndexReference(
                                TERRITORY,
                                board.territories.indexOf(duple.first)
                            )
                        )
                        .addContent(
                            createIndexReference(
                                TERRITORY,
                                board.territories.indexOf(duple.second)
                            )
                        )
                )
            } else if (`object` is ForcePlacement) {
                val duple = `object`
                result.addContent(
                    Element(FORCE_PLACEMENT)
                        .addContent(
                            createIndexReference(
                                TERRITORY,
                                board.territories.indexOf(duple.territory)
                            )
                        )
                        .addContent(createElement(duple.force))
                )
            }
        }
        return result
    }

    fun createElement(force: Force?): Element {
        val result = Element(FORCE)
        result.addContent(createElement(REGULAR_UNITS, force!!.getRegularUnits()))
        for (special in force.specialUnits) {
            result.addContent(createElement(SPECIAL_UNIT, special))
        }
        return result
    }

    // Apply the move list to the board
    // Disable sound and animations during this operation if the move list
    // has multiple elements
    @JvmStatic
    @Throws(InvalidXMLException::class)
    fun parseMoveList(
        element: Element?, board: Board,
        gameThread: GameThread?
    ) {
        val sound = SoundDriver.isSoundEnabled()
        if (element!!.children.size > 1) {
            SoundDriver.setSoundEnabled(false)
        }
        for (current in element.children) {
            val move = parseMove(current as Element?, board)
            gameThread!!.put(move!!)
        }
        if (element.children.size > 1) {
            for (territory in board.territories) {
                territory.territoryStatus = Territory.Status.NONE
            }
        }
        SoundDriver.setSoundEnabled(sound)
    }

    @Throws(InvalidXMLException::class)
    fun parseMove(element: Element?, board: Board): Any? {
        if (element!!.name == LONG) {
            return parseLong(element)
        } else if (element.name == INT) {
            return parseInt(element)
        } else if (element.name == TERRITORY) {
            return parseIndexReference(element, board.territories)
        } else if (element.name == SPECIAL_MOVE) {
            return parseEnum(element, SpecialMove::class.java)
        } else if (element.name == FORCE) {
            val force = Force()
            parseForce(element, board, force)
            return force
        } else if (element.name == CARD) {
            return parseIndexReference(element, board.getAllCards())
        } else if (element.name == DECK) {
            return parseIndexReference(element, board.decks)
        } else if (element.name == PLAYER) {
            return parseIndexReference(element, board.players)
        } else if (element.name == SPECIAL_UNIT) {
            return board.rules.getUnitWithName(element.text)
        } else if (element.name == TERRITORY_DUPLE) {
            val children = element.children
            if (children.size < 2) {
                throw InvalidXMLException("Need two territories")
            }
            return TerritoryDuple(
                parseIndexReference(children[0] as Element?, board.territories),
                parseIndexReference(children[1] as Element?, board.territories)
            )
        } else if (element.name == FORCE_PLACEMENT) {
            val children = element.children
            if (children.size < 2) {
                throw InvalidXMLException("Need territory and force")
            }
            val force = Force()
            parseForce(children[1] as Element?, board, force)
            return ForcePlacement(
                parseIndexReference(children[0] as Element?, board.territories),
                force
            )
        }
        return null
    }

    @Throws(InvalidXMLException::class)
    fun parseForce(element: Element?, board: Board, force: Force) {
        for (`object` in element!!.children) {
            val child = `object` as Element?
            if (child!!.name == REGULAR_UNITS) {
                force.addRegularUnits(parseInt(child))
            } else if (child.name == SPECIAL_UNIT) {
                force.specialUnits.add(board.rules.getUnitWithName(child.text)!!)
            }
        }
    }

    @JvmStatic
    fun getMoveList(document: Document): List<*>? {
        var child: Element
        return if (document.rootElement.getChild(MOVE_LIST).also { child = it } != null) {
            (child.clone() as Element).children
        } else null
    }

    /* The code below is used for traffic across a network. */
    @JvmStatic
    fun createMessageDocument(contents: String?): Document {
        return Document(createElement(TEXT, contents))
    }

    @JvmStatic
    fun parseMessage(document: Document): String {
        return document.rootElement.text
    }

    fun createNetworkDirective(contents: String?): String {
        return toString(createNetworkDirectiveDocument(contents))
    }

    fun createNetworkDirectiveDocument(contents: String?): Document {
        return Document(createElement(NETWORK, contents))
    }

    fun parseNetworkDirectiveDocument(document: Document): String {
        return document.rootElement.text
    }

    @JvmStatic
    @JvmOverloads
    fun createElement(players: List<Player>, ignoreSessionID: Boolean = false): Element {
        val result = Element(PLAYER_LIST)
        for (player in players) {
            val element = Element(PLAYER)
            element.addContent(createElement(NAME, player.name))
            element.addContent(createJavaElement(AGENT, player.agent))
            if (!ignoreSessionID) {
                element.addContent(createElement(SESSION_ID, player.sessionID))
            }
            element.addContent(createElement(COLOR, player.color.rgb))
            result.addContent(element)
        }
        return result
    }

    @Throws(InvalidXMLException::class)
    fun parsePlayerList(
        element: Element?, board: Board,
        mySessionID: Long
    ) {
        board.players.clear()
        for (`object` in element!!.getChildren(PLAYER)) {
            val child = `object` as Element?
            val player = Player("??? (Missing Name)", Color.BLACK)
            parsePlayer(child, player, mySessionID)
            board.players.add(player)
        }
    }

    @Throws(InvalidXMLException::class)
    fun parsePlayer(
        element: Element?, player: Player,
        mySessionID: Long
    ) {
        player.sessionID = 0 // In case there is no element
        for (`object` in element!!.children) {
            val child = `object` as Element?
            if (child!!.name == NAME) {
                player.name = child.text
            }
            if (child.name == COLOR) {
                player.color = Color(parseInt(child))
            } else if (child.name == SESSION_ID) {
                val sessionID = parseInt(child).toLong()
                player.sessionID = sessionID
            }
        }
        if (player.sessionID == mySessionID || player.sessionID == 0L) {
            val `object` = parseJavaObject(element.getChild(AGENT))
                ?: throw InvalidXMLException("Agent tag has invalid data")
            player.agent = (`object` as Agent)
        } else {
            player.agent = RemoteAgent()
        }
    }

    @JvmStatic
    @Throws(InvalidXMLException::class)
    fun parseOnlyPlayerList(document: Document, board: Board) {
        if (document.rootElement.getChild(PLAYER_LIST) != null) {
            parsePlayerList(
                document.rootElement.getChild(PLAYER_LIST),
                board, 0
            )
        }
    }

    @JvmStatic
    fun isMessage(document: Document): Boolean {
        return document.rootElement.name == TEXT
    }

    @JvmStatic
    fun isNetworkDirective(document: Document): Boolean {
        return document.rootElement.name == NETWORK
    }

    @JvmStatic
    fun isGame(document: Document): Boolean {
        return document.rootElement.name == GAME
    }

    @JvmStatic
    fun isMoveList(document: Document): Boolean {
        return document.rootElement.name == MOVE_LIST
    }

    @JvmStatic
    fun createMoveListDocument(board: Board, log: List<Any?>): Document {
        return Document(createElement(board, log))
    }

    @JvmStatic
    fun createPlayerListDocument(players: List<Player>): Document {
        return Document(Element(GAME).addContent(createElement(players, true)))
    }
}