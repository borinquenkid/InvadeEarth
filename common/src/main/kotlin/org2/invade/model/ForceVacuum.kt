/*
 * ForceVacuum.java
 *
 * Created on July 28, 2005, 1:45 PM
 *
 */
package org2.invade.model

import java.util.ArrayList

/* This class can be used to insure that a player never receives reinforcements.
 * This class will eat any attempts
 * to modify the current values of its members, always returning data
 * consistent with an empty Force object.
 */
class ForceVacuum : Force() {
    override fun getRegularUnits(): Int {
        return 0
    }

    override val specialUnits: MutableList<SpecialUnit>
        get() = ArrayList()

    override fun setRegularUnits(regularUnits: Int) {}
    override fun addRegularUnits(regularUnits: Int) {}
    override fun add(addend: Force) {}
    override fun subtract(subtrahend: Force) {}
}