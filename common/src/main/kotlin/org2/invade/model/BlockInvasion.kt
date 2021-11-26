/*
 * BlockInvasions.java
 *
 * Created on July 22, 2005, 2:52 PM
 *
 */
package org2.invade.model

/* When a card that implements this interface is active, blocks() must be
   invoked to determine if a territory may be invaded. */
interface BlockInvasion {
    fun blocks(from: Territory, to: Territory): Boolean
}