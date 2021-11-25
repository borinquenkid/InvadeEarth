/*
 * Deck.java
 *
 * Created on July 10, 2005, 6:15 PM
 *
 */
package org2.invade.model

import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
open class Deck<E> {
    val cards: MutableList<E?> = ArrayList()
    private val discarded: MutableList<E?> = ArrayList()
    open var name = "Deck"
    fun shuffle(random: Random?) {
        Collections.shuffle(cards, random)
    }

    fun draw(): E? {
        if (cards.isEmpty()) {
            recycleDiscarded()
            if (cards.isEmpty()) {
                return null
            }
        }
        return cards.removeAt(cards.size - 1)
    }


    fun discard(card: E) {
        discarded.add(card)
    }

    fun recycleDiscarded() {
        Collections.reverse(discarded)
        cards.addAll(discarded)
        discarded.clear()
    }

    open fun add(vararg moreCards: E) {
        for (card in moreCards) {
            cards.add(card)
        }
    }

    override fun toString(): String {
        return name
    }
}