/*
 * BoardMessageListener.java
 *
 * Created on July 24, 2005, 9:47 AM
 *
 */
package org2.invade.rules

/**
 *
 * @author Jonathan Crosmer
 */
interface BoardMessageListener {
    fun receiveBoardMessage(message: String)
}