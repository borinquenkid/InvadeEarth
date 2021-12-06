/*
 * BonusCard.java
 *
 * Created on August 1, 2005, 8:51 AM
 *
 */
package org2.invade.classic

import org2.invade.*
import org2.invade.gui.MapCanvas
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.awt.Frame
import java.util.*

class BonusCard(
    private var type: Type? = null,
    private var territory: Territory? = null,
    private var player: Player? = null,
    private var deck: PlayableDeck? = null,
) : AutomaticCard {
    enum class Type(var typeName: String) {
        INFANTRY("Infantry"), CAVALRY("Cavalry"), ARTILLERY("Artillery");

        override fun toString(): String {
            return typeName
        }
    }

    fun getTerritory() : Territory? {
        return territory
    }

    fun getType(): Type? {
        return type
    }


    override fun canPlay(board: Board): Boolean {
        if (!(board!!.isBeforeFirstInvasion
                    || board.turnMode == TurnMode.FORCE_PLAY_CARD)
        ) {
            return false
        }
        val required: MutableList<Card> = ArrayList(board.cardsInPlay)
        required.add(this)
        val optional: MutableList<Card> = ArrayList(board.currentPlayer.cards)
        optional.remove(this)
        return canFormSet(getBonusCards(required), getBonusCards(optional))
    }

    override fun toString(): String {
        return getName(false, false)
    }

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {
        BonusCardDisplay(parent, this, mapCanvas).isVisible = true
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        if (hidden && !inPlay) {
            return if (deck == null) DEFAULT_DECK_NAME else deck.toString()
        }
        return if (isWild) {
            WILD_NAME
        } else type.toString() + " (" + territory!!.name + ")"
    }

    override fun getDeck(): PlayableDeck? {
        return deck
    }

    override fun setDeck(deck: PlayableDeck) {
        this.deck = deck
    }

    override fun getPlayer(): Player? {
        return player
    }

    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        val current: Player = board!!.currentPlayer
        board.sendMessage(current.name + " plays " + getName(false, true))
        current.cards.remove(this)
        player = current
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
    }

    val isWild: Boolean
        get() = type == null

    override fun canDisplayWhenActive(board: Board): Boolean {
        return true
    }

    companion object {
        @JvmField
        val SET_SIZE = Type.values().size
        const val WILD_NAME = "Wild"
        const val DEFAULT_DECK_NAME = "Bonus Card"

        @JvmStatic
        fun getBonusCards(cards: List<Card>): List<BonusCard> {
            val result: MutableList<BonusCard> = ArrayList()
            for (card in cards) {
                if (card is BonusCard) {
                    result.add(card)
                }
            }
            return result
        }

        fun canFormSet(required: List<BonusCard>, optional: List<BonusCard>?): Boolean {
            val available: MutableList<BonusCard> = ArrayList()
            available.addAll(required)
            available.addAll(optional!!)
            var firstType: Type? = null
            for (card in required) {
                if (!card.isWild) {
                    firstType = if (firstType == null) {
                        card.type
                    } else {
                        return if (firstType == card.type) {
                            areAllSameType(required) && hasSetSameType(available, firstType)
                        } else {
                            areAllDifferentTypes(required) && hasSetDifferentTypes(available)
                        }
                    }
                }
            }
            return if (firstType != null) {
                hasSetSameType(available, firstType) || hasSetDifferentTypes(available)
            } else hasAnySet(available)
        }

        fun hasAnySet(cards: List<BonusCard>): Boolean {
            for (type in Type.values()) {
                if (hasSetSameType(cards, type)) {
                    return true
                }
            }
            return hasSetDifferentTypes(cards)
        }

        fun hasSetSameType(cards: List<BonusCard>, type: Type): Boolean {
            var sameTypeCount = 0
            var wilds = 0
            for (bonusCard in cards) {
                if (bonusCard.isWild) {
                    wilds++
                } else if (bonusCard.type == type) {
                    sameTypeCount++
                }
            }
            return sameTypeCount + wilds >= SET_SIZE
        }

        fun hasSetDifferentTypes(cards: List<BonusCard>): Boolean {
            val differentTypesOwned: MutableSet<Type?> = HashSet()
            var wilds = 0
            for (bonusCard in cards) {
                if (bonusCard.isWild) {
                    wilds++
                } else {
                    differentTypesOwned.add(bonusCard.type)
                }
            }
            return if (differentTypesOwned.size + wilds >= SET_SIZE) {
                true
            } else false
        }

        fun areAllDifferentTypes(cards: List<BonusCard>): Boolean {
            val differentTypesOwned: MutableSet<Type?> = HashSet()
            for (bonusCard in cards) {
                if (!(bonusCard.isWild
                            || differentTypesOwned.add(bonusCard.type))
                ) {
                    return false
                }
            }
            return true
        }

        fun areAllSameType(cards: List<BonusCard>): Boolean {
            var firstType: Type? = null
            for (bonusCard in cards) {
                if (firstType == null) {
                    firstType = bonusCard.type
                } else if (!(bonusCard.isWild
                            || bonusCard.type == firstType)
                ) {
                    return false
                }
            }
            return true
        }
    }
}