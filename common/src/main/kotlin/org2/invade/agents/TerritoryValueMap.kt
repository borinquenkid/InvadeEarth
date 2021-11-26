/*
 * TerritoryValueMap.java
 *
 * Created on August 7, 2005, 2:53 PM
 *
 */
package org2.invade.agents

import org2.invade.model.Territory
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class TerritoryValueMap {
    var values: MutableMap<Territory, Double> = HashMap()
    fun clear() {
        values.clear()
    }

    operator fun set(territory: Territory, value: Double) {
        values[territory] = value
    }

    fun addValue(territory: Territory, addend: Double) {
        values[territory] = get(territory) + addend
    }

    operator fun get(territory: Territory): Double {
        val value = values[territory]
        return value ?: 0.0
    }

    // Sorted from highest to lowest
    val territories: List<Territory>
        get() {
            val result: List<Territory> = ArrayList(values.keys)
            Collections.sort(result) { first, second ->
                Math.signum(
                    values[second]!! - values[first]!!
                ).toInt()
            }
            return result
        }
}