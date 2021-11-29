/*
 * ServerListHandler.java
 *
 * Created on February 10, 2006, 9:12 AM
 *
 */
package org2.invade.gameserver

import org.jdom.Element
import org.jdom.Namespace
import org2.invade.gui.InvadeEarth
import org2.invade.model.XMLHandler.parseDocument
import java.math.BigInteger
import java.io.OutputStreamWriter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.UnsupportedEncodingException
import java.net.MalformedURLException
import java.io.IOException
import java.lang.NumberFormatException
import java.lang.StringBuilder
import java.net.URL
import java.net.URLEncoder
import java.util.ArrayList
import kotlin.Throws

object ServerListHandler {
    val POST_SERVER_LIST_URL = createURL("http://www.smileygames.net/invade/serverlist/serverlist.php")
    val RETRIEVE_SERVER_LIST_URL = createURL("http://www.smileygames.net/invade/serverlist/serverlist.php?rss=yes")

    // Keys for POST
    const val ACTION_KEY = "action"
    const val USE_PASSWORD_KEY = "usepass"
    const val MAX_PLAYERS_KEY = "maxplayers"
    const val RULE_SET_KEY = "ruleset"
    const val MAP_KEY = "map"
    const val DESCRIPTION_KEY = "desc"
    const val ID_KEY = "id"
    const val PORT_KEY = "port"

    // RSS elements
    const val USE_PASSWORD_ELEMENT = "usepass"
    const val MAX_PLAYERS_ELEMENT = "maxplayers"
    const val RULE_SET_ELEMENT = "ruleset"
    const val MAP_ELEMENT = "map"
    const val DESCRIPTION_ELEMENT = "description"
    const val IP_ELEMENT = "ip"
    const val PORT_ELEMENT = "port"

    // Values for POST
    const val NEW_GAME_VALUE = "new"
    const val UPDATE_GAME_VALUE = "update"
    const val REMOVE_GAME_VALUE = "remove"
    const val UNUSED_VALUE = "0"
    const val EMPTY_VALUE = "(empty)"
    const val START_ID = "[id]"
    const val END_ID = "[/id]"
    const val TEXT_ENCODING = "UTF-8"
    const val RSS_NAMESPACE = "http://www.smileygames.net/invade/serverlist/"
    const val RSS_PREFIX = "ies"
    const val maxValueLength = 256

    // Non-positive ID returned from POST indicates error
    @JvmField
    val UKNOWN_ERROR = BigInteger.valueOf(0)
    @JvmField
    val WRONG_IP = BigInteger.valueOf(-1)
    @JvmField
    val UNKNOWN_ID = BigInteger.valueOf(-2)
    @JvmField
    val MALFORMED_POST = BigInteger.valueOf(-3)
    @JvmField
    val REJECTED_IP = BigInteger.valueOf(-4) // Flood control
    fun post(url: URL?, data: String?): BigInteger? {
        var result: BigInteger? = null
        try {
            // Send data
            val connection = url!!.openConnection()
            connection.setRequestProperty("User-Agent", "Invade Earth/" + InvadeEarth.VERSION)
            connection.doOutput = true
            val wr = OutputStreamWriter(connection.getOutputStream())
            wr.write(data)
            wr.flush()

            // Get the response
            val rd = BufferedReader(InputStreamReader(connection.getInputStream()))
            var line: String
            while (rd.readLine().also { line = it } != null) {
                var startIndex = line.indexOf(START_ID)
                if (startIndex >= 0) {
                    startIndex += START_ID.length
                    var endIndex = line.indexOf(END_ID)
                    if (endIndex < 0) {
                        endIndex = line.length
                    }
                    result = BigInteger(line.substring(startIndex, endIndex))
                }
            }
            wr.close()
            rd.close()

            // Any errors caught here are program or server bugs; we return null
        } catch (ex: UnsupportedEncodingException) {
            ex.printStackTrace()
        } catch (ex: MalformedURLException) {
            ex.printStackTrace()
        } catch (ex: IOException) {
            ex.printStackTrace()
        } catch (ex: NumberFormatException) {
            ex.printStackTrace()
        }
        return result
    }

    fun encode(key: String?, value: String?): String {
        var value = value
        if (value == null || value == "") {
            value = EMPTY_VALUE
        } else if (value.length > maxValueLength) {
            value = value.substring(0, maxValueLength)
        }
        return try {
            URLEncoder.encode(key, TEXT_ENCODING) + "=" + URLEncoder.encode(value, TEXT_ENCODING)
        } catch (ex: UnsupportedEncodingException) {
            ex.printStackTrace()
            ""
        }
    }

    @JvmStatic
    fun postNewGame(
        port: Int, ruleSet: String?, map: String?,
        maxPlayers: String?, description: String?
    ): BigInteger? {
        var data = encode(ACTION_KEY, NEW_GAME_VALUE)
        data += "&" + encode(RULE_SET_KEY, ruleSet)
        data += "&" + encode(MAP_KEY, map)
        data += "&" + encode(MAX_PLAYERS_KEY, maxPlayers)
        data += "&" + encode(DESCRIPTION_KEY, description)
        data += "&" + encode(USE_PASSWORD_KEY, UNUSED_VALUE)
        data += "&" + encode(PORT_KEY, port.toString())
        return post(POST_SERVER_LIST_URL, data)
    }

    @JvmStatic
    fun postUpdateGame(
        gameID: BigInteger, port: Int,
        ruleSet: String?, map: String?, maxPlayers: String?, description: String?
    ): BigInteger? {
        var data = encode(ACTION_KEY, UPDATE_GAME_VALUE)
        data += "&" + encode(ID_KEY, gameID.toString())
        data += "&" + encode(RULE_SET_KEY, ruleSet)
        data += "&" + encode(MAP_KEY, map)
        data += "&" + encode(MAX_PLAYERS_KEY, maxPlayers)
        data += "&" + encode(DESCRIPTION_KEY, description)
        data += "&" + encode(USE_PASSWORD_KEY, UNUSED_VALUE)
        data += "&" + encode(PORT_KEY, port.toString())
        return post(POST_SERVER_LIST_URL, data)
    }

    @JvmStatic
    fun postRemoveGame(gameID: BigInteger): BigInteger? {
        var data = encode(ACTION_KEY, REMOVE_GAME_VALUE)
        data += "&" + encode(ID_KEY, gameID.toString())
        return post(POST_SERVER_LIST_URL, data)
    }

    @JvmStatic
    @get:Throws(IOException::class)
    val serverList: List<List<String>>
        get() {
            val `in` = BufferedReader(
                InputStreamReader(
                    RETRIEVE_SERVER_LIST_URL!!.openStream()
                )
            )
            val rssFeed = StringBuilder()
            var line: String?
            while (`in`.readLine().also { line = it } != null) {
                rssFeed.append(line)
            }
            `in`.close()
            var string = rssFeed.toString()
            string = string.substring(string.indexOf("<?xml"))
            return parseServerRSS(string)
        }

    fun parseServerRSS(rss: String?): List<List<String>> {
        val result: MutableList<List<String>> = ArrayList()
        val document = parseDocument(rss)
        val root = document!!.rootElement
        val namespace = Namespace.getNamespace(RSS_PREFIX, RSS_NAMESPACE)
        for (child in root.getChild("channel").getChildren("item")) {
            val item = child as Element?
            val row: MutableList<String> = ArrayList()
            row.add(item!!.getChild(IP_ELEMENT, namespace).text)
            row.add(item.getChild(PORT_ELEMENT, namespace).text)
            row.add(item.getChild(RULE_SET_ELEMENT, namespace).text)
            row.add(item.getChild(MAP_ELEMENT, namespace).text)
            row.add(item.getChild(MAX_PLAYERS_ELEMENT, namespace).text)
            row.add(item.getChild(DESCRIPTION_ELEMENT).text)
            if (row[0] != "-1") {
                result.add(row)
            }
        }
        return result
    }

    fun createURL(url: String?): URL? {
        return try {
            URL(url)
        } catch (ex: MalformedURLException) {
            ex.printStackTrace()
            null
        }
    }
}