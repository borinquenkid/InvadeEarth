/*
 * BackgroundEventThread.java
 *
 * Created on August 12, 2005, 1:43 PM
 *
 */
package org2.invade.thread

import java.util.concurrent.BlockingQueue
import java.lang.Runnable
import java.util.concurrent.LinkedBlockingQueue
import java.lang.InterruptedException

class BackgroundEventThread : Thread("BackgroundEventThread") {
    private val events: BlockingQueue<Runnable> = LinkedBlockingQueue()
    override fun run() {
        while (true) {
            try {
                val event = events.take()
                if (event === END_THREAD) {
                    return
                } else {
                    event.run()
                }
            } catch (ex: InterruptedException) {
            }
        }
    }

    fun invokeLater(runnable: Runnable) {
        try {
            events.put(runnable)
        } catch (ex: InterruptedException) {
        }
    }

    companion object {
        @JvmField
        val END_THREAD = Runnable { }
    }
}