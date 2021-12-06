/*
 * PlayableDeck.java
 *
 * Created on July 10, 2005, 6:15 PM
 *
 */
package org2.invade.model


import org2.invade.rules.DefaultRules
import java.awt.Color
import java.awt.Component
import javax.swing.DefaultListCellRenderer
import javax.swing.Icon
import javax.swing.JList

/**
 *
 * @author Jonathan Crosmer
 */
class PlayableDeck : Deck<Card?>() {
    var isDeckDisabled = false
    private var price = 1
    private var _requiredUnit: SpecialUnit? = null
    var requiredUnit: SpecialUnit?
        get() = _requiredUnit
        set(value) {
            _requiredUnit = value
            listCellRendererComponent!!.icon = requiredUnit!!.icon
        }
    var listCellRendererComponent: DefaultListCellRenderer? = null
    fun getPrice(board: Board): Int {
        var extra = 0
        for (card in board.cardsInPlay) {
            if (card is EconomicCard) {
                extra += (card as EconomicCard).getCardPriceChange(board)
            }
        }
        return price + extra
    }

    fun setPrice(price: Int) {
        this.price = price
    }




    override var name: String
        get() = super.name
        set(name) {
            super.name = name!!
        }

    override fun add(vararg moreCards: Card?) {
        for (card: Card? in moreCards) {
            cards.add(card)
            card!!.setDeck(this)
        }
    }

    /* Returns true if the current player has the required commander (if any)
     * for this deck and the deck is not empty. */
    fun canDraw(board: Board): Boolean {
        return ((requiredUnit == null ||
                board.getUnitCount(board.currentPlayer, requiredUnit) > 0)
                && !cards.isEmpty())
    }

    /* Returns true if the current player "canDraw" a card and has enough
     * energy to pay for it. */
    fun canBuy(board: Board): Boolean {
        return canDraw(board) && board.currentPlayer.energy >= getPrice(board)
    }

    val icon: Icon
        get() = if (requiredUnit != null) {
            requiredUnit!!.icon
        } else DefaultRules.SPACE_STATION.icon
    val color: Color
        get() = if (requiredUnit != null) {
            requiredUnit!!.color
        } else Color.BLACK

    fun setDisabled(disabled: Boolean) {
        isDeckDisabled = disabled
    }

    private class ListCellRenderer : javax.swing.ListCellRenderer<Any> {
        override fun getListCellRendererComponent(
            list: JList<*>,
            value: Any?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean
        ): Component {
            if (value == null) {
                return DefaultListCellRenderer()
            }
            val component: Component = (value as PlayableDeck).listCellRendererComponent!!
            (component as DefaultListCellRenderer).text =
                value.name + ":  " + value.cards.size
            if (value.isDeckDisabled) {
                component.setBackground(Color.LIGHT_GRAY)
                component.setForeground(Color.GRAY)
            } else {
                if (isSelected) {
                    component.setBackground(list.selectionBackground)
                    component.setForeground(list.selectionForeground)
                } else {
                    component.setBackground(list.background)
                    component.setForeground(list.foreground)
                }
            }
            return component
        }
    }

    companion object {
        @JvmField
        val RENDERER: javax.swing.ListCellRenderer<Any> = ListCellRenderer()
    }

    init {
        listCellRendererComponent = DefaultListCellRenderer()
        listCellRendererComponent!!.isOpaque = true
    }
}