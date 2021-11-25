/*
 * AbstractMoveVerifier.java
 *
 * Created on August 3, 2005, 4:43 PM
 *
 */
package org2.invade.model

import org2.invade.IllegalMoveException
import org2.invade.MoveVerifier
import org2.invade.SpecialMove

abstract class AbstractMoveVerifier : MoveVerifier {
    @Throws(IllegalMoveException::class)
    override fun verify(board: Board, move: Any?) {
        try {
            verifyWithAssumptions(board, move)
        } catch (e: ClassCastException) {
            throw IllegalMoveException("Wrong data type:  " + move.toString())
        }
    }

    override fun isLegal(board: Board, move: Any?): Boolean {
        try {
            verify(board, move)
            return true
        } catch (e: IllegalMoveException) {
        }
        return false
    }

    /* Performs verification, but assumes that moves[] contains the correct
     * number and type of objects.  May throw a ClassCastException or
     * ArrayIndexOutOfBoundsException if these conditions are violated. */
    @Throws(IllegalMoveException::class)
    abstract fun verifyWithAssumptions(board: Board, move: Any?)

    companion object {
        /* A convenience method to assert a condition. */
        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verify(condition: Boolean, message: String) {
            if (!condition) {
                throw IllegalMoveException(message)
            }
        }

        /* Returns true if move is a sentinel or false if move is not
     * an instance of SpecialMove.  Otherwise, an exception is thrown. */
        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun checkForSentinel(sentinel: SpecialMove, move: Any): Boolean {
            if (move is SpecialMove) {
                verify(
                    move == sentinel,
                    "Wrong sentinel object:  $move"
                )
                return true
            }
            return false
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifySentinel(sentinel: SpecialMove, move: Any): SpecialMove {
            checkForSentinel(sentinel, move)
            // return the value to make sure a zealous optimizer doesn't 
            // erase the preceeding cast check; we want any ClassCastException
            // to happen here
            return move as SpecialMove
        }
    }
}