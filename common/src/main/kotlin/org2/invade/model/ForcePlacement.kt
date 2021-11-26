/*
 * ForcePlacement.java
 *
 * Created on August 4, 2005, 3:42 PM
 *
 */
package org2.invade.model

class ForcePlacement(territory: Territory?, force: Force?) {
    var territory: Territory? = null
    var force: Force? = null
    override fun toString(): String {
        return "(" + territory!!.name + ", " + force + ")"
    }

    init {
        this.territory = territory
        this.force = force
    }
}