/*
 * Die.java
 *
 * Created on July 6, 2005, 4:37 PM
 *
 */
package org2.invade.model

import java.util.*

class Die(var value: Int, var diceType: DiceType) : Comparable<Die> {

    constructor(random: Random, diceType: DiceType) : this(0, diceType) {
        roll(random)
    }

    override fun compareTo(other: Die): Int {
        return value - other.value
    }

    fun roll(random: Random) {
        if (diceType == DiceType.SIX_SIDED) {
            value = random.nextInt(6) + 1
        } else if (diceType == DiceType.EIGHT_SIDED) {
            value = random.nextInt(8) + 1
        }
    }
}