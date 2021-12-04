/*
 * GameThread.java
 *
 * Created on July 8, 2005, 1:31 PM
 *
 */
package org2.invade.thread

import org2.invade.model.*
import java.awt.Component
import java.awt.EventQueue
import java.util.concurrent.BlockingQueue
import java.lang.ClassCastException
import kotlin.jvm.Synchronized
import java.lang.InterruptedException
import kotlin.Throws
import java.lang.Runnable
import java.util.ArrayList
import javax.swing.JOptionPane
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class GameThread() : Thread("Game Thread") {
    var gameAlgorithm: GameAlgorithm?
        private set
    private var board: Board?
    private val log: MutableList<Any>
    private val queue: BlockingQueue<Any>
    private var processingEvents: Boolean

    private val lock = ReentrantLock()
    private val condition = lock.newCondition()

    override fun run() {
        warned = false
        if (board == null) {
            return
        }
        try {
            board!!.random.setSeed((take() as Long))
            gameAlgorithm!!.startGame(board!!, this)
        } catch (e: EndGameException) {  // Might happen if user quits game
            board!!.turnMode = TurnMode.GAME_OVER
        } catch (e: ClassCastException) {  // Some illegal move data might cause this
            e.printStackTrace()
        }
        lock.withLock {
            processingEvents = false
            condition.signalAll()
        }

    }

    /* Enqueues the response object and waits for the thread to finish
     * processing the response.  If the thread is not alive, either before or
     * after the response is enqueued, this method will return. */
    @Synchronized
    fun put(response: Any) {
        if (isAlive) {
            try {
                processingEvents = true
                queue.put(response)
                while (processingEvents && isAlive) {
                    lock.withLock {
                        condition.await()
                    }
                }
            } catch (ex: InterruptedException) {
                ex.printStackTrace()
                currentThread().interrupt()
            }
        }
    }

    @Throws(EndGameException::class)
    fun take(): Any {
        lock.withLock {
            if (queue.isEmpty()) {
                processingEvents = false
                condition.signalAll()
            }
        }
        try {
            val result = queue.take()
            if ((result == END_THREAD)) {
                throw EndGameException()
            }
            board!!.moveVerifier.verify((board)!!, result)
            log.add(result)
            return result
        } catch (ex: InterruptedException) {
            ex.printStackTrace()
            currentThread().interrupt()
        } catch (ex: IllegalMoveException) {
            EventQueue.invokeLater(Runnable { //                    StringBuilder errorMessage = new StringBuilder(ex.getMessage() + "\n");
//                    for( StackTraceElement element : ex.getStackTrace() ) {
//                        errorMessage.append(element).append("\n");
//                    }
                if (isShowWarnings && !warned) {
                    warned = true
                    JOptionPane.showMessageDialog(
                        errorMessageParent,
                        ("Ignoring illegal move\n" +
                                "This indicates a possible program bug, but the game should continue normally\n" +
                                "Warnings can be suppressed from the Options menu\n\n"
                                + ex.message), "Warning",
                        JOptionPane.WARNING_MESSAGE, null
                    )
                }
                println(ex.message)
            })
        }
        return take()
    }

    fun getLog(): List<Any> {
        return log
    }

    val logSize: Int
        get() = log.size

    fun start(board: Board): GameThread {
        this.board = board
        gameAlgorithm = board.rules.createGameAlgorithm()
        start()
        return this
    }

    companion object {
        val END_THREAD = Any()
        var errorMessageParent: Component? = null
        var isShowWarnings = true
        private var warned = false
    }

    init {
        log = ArrayList()
        queue = LinkedBlockingQueue()
        processingEvents = false
        board = null
        gameAlgorithm = null
    }
}