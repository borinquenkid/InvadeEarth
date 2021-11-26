/*
 * TerritoryDuple.java
 *
 * Created on August 4, 2005, 3:40 PM
 *
 */
package org2.invade.model


class TerritoryDuple(val first: Territory?, val second: Territory?) {
    override fun toString(): String {
        return "(" + first!!.name + ", " + second!!.name + ")"
    }
}