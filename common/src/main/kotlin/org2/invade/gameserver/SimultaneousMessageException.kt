/*
 * SimultaneousMessageException.java
 *
 * Created on April 3, 2007, 7:35 PM
 *
 */
package org2.invade.gameserver

import java.lang.Exception

/**
 *
 * @author Jonathan Crosmer
 */
class SimultaneousMessageException : Exception {
    /**
     * Creates a new instance of `SimultaneousMessageException` without detail message.
     */
    constructor() {}

    /**
     * Constructs an instance of `SimultaneousMessageException` with the specified detail message.
     * @param msg the detail message.
     */
    constructor(msg: String?) : super(msg) {}
}