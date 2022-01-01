/*
 * ClientHandler.java
 *
 * Created on April 3, 2007, 12:53 PM
 */

package org2.invade.gameserver;

import com.retrogui.dualrpc.client.AbstractClientRpcHandler;
import com.retrogui.dualrpc.client.DualRpcClient;
import com.retrogui.dualrpc.client.NotConnectedException;
import com.retrogui.dualrpc.common.CallException;
import org.apache.log4j.PropertyConfigurator;
import org.invade.InvadeEarthServer;
import org.invade.NetworkMessageListener;
import org.invade.gameserver.Client;
import org.invade.gameserver.Common;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * @author Jonathan Crosmer
 */
public class ClientHandler extends AbstractClientRpcHandler {


    private NetworkMessageListener listener;


    // Keep track of our last processed timestamp in a synchronized variable.
    private int lastTimestamp = 0;
    private DualRpcClient rpcClient;


    public NetworkMessageListener getListener() {
        return listener;
    }

    public void setListener(NetworkMessageListener listener) {
        this.listener = listener;
    }


    public synchronized int getLastTimestamp() {
        return lastTimestamp;
    }

    private synchronized void incrementLastTimestamp() {
        lastTimestamp++;
    }

    private synchronized void setLastTimeStamp(int lastTimestamp) {
        this.lastTimestamp = lastTimestamp;
    }

    /* Called from the server to indicate that a game message (move or
     * new game) with timestamp has been sent.  A timestamp of 0 means
     * that message order is unimportant (for example, chat messages) while
     * a positive timestamp means we should check to make sure
     * we have all the previous messages before applying this one.  If we don't,
     * we can call getDataSince(our last timestamp) on the server.
     * If the message list timestamp is <= our last timestamp, we can
     * ignore the message.
     */
    public synchronized void receiveMessage(String string, Integer ts) {
        int timestamp = ts;  //unbox
        if (timestamp == 0) {
            process(string);
        } else if (timestamp == getLastTimestamp() + 1) {
            incrementLastTimestamp();
            process(string);
        } else if (timestamp > getLastTimestamp() + 1) {
            update();
        } else {
            // else ignore, we've already processed it
        }
    }

    /* Called from the server to update this client with a list of old messages.
     * The timestamp argument is the timestamp associated with string[0] from
     * the server.
     * If the timestamp is > our last
     * one, we should process all of the messages and update our timestamp---
     * this may include a new game message.
     */
    public synchronized void receiveMessageList(List<String> strings, Integer ts) {
        int timestamp = ts;  //unbox
        if (timestamp > getLastTimestamp()) {
            setLastTimeStamp(timestamp - 1);
        }
        for (int i = 0; i < strings.size(); ++i) {
            String string = strings.get(i);
            receiveMessage(string, timestamp + i);
        }
    }

    public synchronized void update() {
        try {
            rpcClient.callAsync(Common.SERVER_HANDLER_CLASS_NAME, "getDataSince", getLastTimestamp());
        } catch (CallException ex) {
            ex.printStackTrace();
        }
    }

    private void process(String string) {
        if (listener != null) {
            listener.receiveNetworkMessage(string);
        }
    }

    private String host;
    private int port =  InvadeEarthServer.DEFAULT_PORT;

    private String name = "Client";
    private long connectionID = 0L;


    public void connect(String host, int port, String name)
            throws UnknownHostException, GeneralSecurityException, IOException, CallException {

        configureLog4j();

        // Create a DualRpcClient client object
        rpcClient = new DualRpcClient(host, port);
        rpcClient.registerClientSideHandler(this);

        rpcClient.connect();
        setName(name);

        connectionID = (Long) rpcClient.call(Common.SERVER_HANDLER_CLASS_NAME,
                "getConnectionID");

        update();
        this.port = port;
        this.host = host;
        this.name = name;

    }

    public void configureLog4j() {
        // configure log4j. In production you should use a configuration file
        Properties props = new Properties();

        // define which level and appenders to use
        props.setProperty("log4j.rootLogger", "ERROR, stdout");

        // stdout appender, with ISO 8601 date format
        props.setProperty("log4j.appender.stdout",
                "org.apache.log4j.ConsoleAppender");
        props.setProperty("log4j.appender.stdout.layout",
                "org.apache.log4j.PatternLayout");
        props.setProperty("log4j.appender.stdout.layout.ConversionPattern",
                "%d [%t] %-5p %c - %m%n");

        PropertyConfigurator.configure(props);
    }

    public void disconnect() throws NotConnectedException {
        this.connectionID = 0;
        rpcClient.disconnect();

    }

    public String getHost() {
        if (host == null) {
            try {
                host = InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                host = "localhost";
            }
        }
        return host;
    }

    public int getPort() {
        return port;
    }

    public void setName(String name) throws CallException {
        this.name = name;
        rpcClient.callAsync(Common.SERVER_HANDLER_CLASS_NAME,
                "setName", name);
    }

    public String getName() {
        return name;
    }

    public void sendAsynchronizedMessage(String message) throws CallException {
        rpcClient.callAsync(Common.SERVER_HANDLER_CLASS_NAME,
                "sendAsynchronizedMessage", message);
    }

    public void sendMove(String message) throws CallException {
        rpcClient.callAsync(Common.SERVER_HANDLER_CLASS_NAME,
                "sendMove", message, getLastTimestamp());
    }

    public void sendNewGame(String message) throws CallException {
        rpcClient.callAsync(Common.SERVER_HANDLER_CLASS_NAME,
                "sendNewGame", message, getLastTimestamp());
    }

    public Map<Long, String> getAllConnected() throws CallException {
        return (Map<Long, String>) rpcClient.call(Common.SERVER_HANDLER_CLASS_NAME,
                "getAllConnected");
    }

    public long getConnectionID() {
        return connectionID;
    }

    public void setMessageListener(NetworkMessageListener listener) {
        this.setListener(listener);
    }

    public boolean isConnected() {
        return connectionID > 0;
    }

}
