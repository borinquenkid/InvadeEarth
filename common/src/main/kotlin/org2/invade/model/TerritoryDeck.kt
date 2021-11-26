/*
 * TerritoryDeck.java
 *
 * Created on July 10, 2005, 6:15 PM
 *
 */
package org2.invade.model

import java.util.ArrayList

/**
 *
 * @author Jonathan Crosmer
 */
class TerritoryDeck : Deck<Territory?>() {
    fun drawNotOwnedBy(player: Player): Territory? {
        val territories: MutableList<Territory> = ArrayList()
        var result: Territory? = null
        while (result == null
            && !cards.isEmpty()
        ) {
            result = draw()
            if (result != null && result.owner === player) {
                territories.add(result)
                result = null
            }
        }
        for (alreadyOwn in territories) {
            discard(alreadyOwn)
        }
        return result
    }
}