/*
 * AbstractCommandCard.java
 *
 * Created on July 10, 2005, 5:30 PM
 *
 */
package org2.invade.commandcards



import org2.invade.gui.MapCanvas
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.awt.Frame

/**
 * @author Jonathan Crosmer
 */
abstract class AbstractCommandCard(
    open var requiredCommander: SpecialUnit?, // Ignore any board state
    val powerUpCost: Int, // Ignore any board state
    open val name: String,
    private var deck: PlayableDeck? = null,
    private var player: Player? = null
) : Card {

    override fun getPlayer(): Player? {
        return player
    }

    open fun setPlayer(player: Player) {
        this.player = player
    }

    override fun getDeck(): PlayableDeck? {
        return deck
    }

    override fun setDeck(deck: PlayableDeck) {
        this.deck = deck
    }

    override fun canPlay(board: Board): Boolean {
        return ((board!!.getUnitCount(board.currentPlayer, requiredCommander) > 0
                || requiredCommander == null)
                && board.currentPlayer.energy >= getPowerUpCost(board) && !CommonBoardMethods.isFrequencyJamAgainst(
            board,
            board.currentPlayer
        ))
    }

    open fun getPlayMessage(playerName: String, name: String): String? {
        return "$playerName plays $name"
    }

    /* Play and doAction should only be called by a GameThread. */
    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        val current = board!!.currentPlayer
        board.sendMessage(getPlayMessage(current.name, name))
        val previous = board.lastCardUsed
        board.lastCardUsed = this
        board.currentPlayer.addEnergy(-getPowerUpCost(board))
        current.cards.remove(this)
        doAction(board, gameThread)
        board.currentPlayer = current
        board.lastCardUsed = previous
    }

    /* Performs the action associated with this card.*/
    @Throws(EndGameException::class)
    abstract fun doAction(board: Board, gameThread: GameThread)
    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (hidden && !inPlay) {
            if (deck == null) requiredCommander.toString().split(" ".toRegex())
                .toTypedArray()[0] + " Command Card" else deck.toString()
        } else name
    }

    override fun toString(): String {
        return name
    }


    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
    }


    open fun getPowerUpCost(board: Board): Int {
        var extra = 0
        for (card in board.cardsInPlay) {
            if (card is EconomicCard) {
                extra += (card as EconomicCard).getCardPowerUpChange(board)
            }
        }
        return powerUpCost + extra
    }

    open val whenString: String?
        get() = BEFORE_FIRST_INVASION
    open val descriptionString: String?
        get() = "(No description)"

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {
        CommandCardDisplay(parent, this).isVisible = true
    }

    override fun canDisplayWhenActive(board: Board): Boolean {
        return true
    }

    companion object {
        const val BEFORE_FIRST_INVASION = "Play on your turn " +
                "before your first invasion is declared."
        const val END_OF_TURN = "Play at the end of your turn."
        const val END_OF_GAME = "Play at the end of the game."
        fun getOnInvasionString(territoryType: TerritoryType): String {
            return ("Play after an opponent declares an invasion into a "
                    + territoryType.noun.toLowerCase() + " territory.")
        }

        fun getOnInvadeYouString(territoryType: TerritoryType?): String {
            return ("Play after an opponent declares an invasion into a"
                    + (if (territoryType == null) "" else " " + territoryType.noun.toLowerCase())
                    + " territory you occupy.")
        }
    }

//    /**
//     * Creates a new instance of Card
//     */
//    init {
//        setDeck(null)
//    }
}