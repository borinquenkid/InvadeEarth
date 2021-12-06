/*
 * PlayersDialog.java
 *
 * Created on July 16, 2005, 2:39 PM
 */
package org2.invade.gui

import com.retrogui.dualrpc.common.CallException
import org.jdom.Document
import org2.invade.agents.Agent
import org2.invade.agents.BetaAgent
import org2.invade.agents.LocalHumanAgent
import org2.invade.gui.CustomizerDialog.Companion.showDialog
import org2.invade.gui.WindowCenteringUtility.center
import org2.invade.model.*
import org2.invade.model.Player.Companion.getDefaultColor
import org2.invade.model.XMLHandler.createPlayerListDocument
import org2.invade.model.XMLHandler.parseOnlyPlayerList
import org2.invade.model.XMLHandler.readDocument
import org2.invade.model.XMLHandler.writeDocument
import java.awt.*
import java.awt.event.*
import java.util.*
import javax.swing.*
import javax.swing.event.ListSelectionEvent
import javax.swing.event.ListSelectionListener

/**
 * @author Jonathan Crosmer
 */
class PlayersDialog(parent: Frame?) : JDialog(parent), ConnectionListener {
    private val fileChooser = JFileChooser()
    private var model: DefaultListModel<Player>? = null
    private var board: Board? = null
    private var requiredNumber = 0
    private var clientHolder: HasClient? = null
    private val basicTitle: String

    /* These are not used by PlayersDialog, but they will be needed to
     * start the game, so they are passed in.  Not the greatest design;
     * it's here so we do not have to re-write this entire class. */
    private var gameLoader: GameLoader? = null
    private var newGame = false
    private var replay = false
    private var customizeRules = false
    private var document: Document? = null
    private var connectionListener: ConnectionListener? = null
    private var result: Color? = null
    fun showDialog(
        board: Board, clientHolder: HasClient?,
        gameLoader: GameLoader?, newGame: Boolean, replay: Boolean,
        customizeRules: Boolean, document: Document?, connectionListener: ConnectionListener?
    ) {
        this.gameLoader = gameLoader
        this.newGame = newGame
        this.replay = replay
        this.customizeRules = customizeRules
        this.document = document
        this.board = board
        this.clientHolder = clientHolder
        this.connectionListener = connectionListener
        connectPanel!!.clientHolder= clientHolder
        connectPanel!!.connectionListener = this
        requiredNumber = board.players.size
        title = if (requiredNumber > 0) {
            "$basicTitle (need $requiredNumber)"
        } else {
            basicTitle
        }
        model = DefaultListModel<Player>()
        playersList!!.setModel(model!!)
        if (requiredNumber > 1) {
            for (player in board.players) {
                model!!.addElement(player)
            }
        } else {
            addButton!!.doClick()
            addButton!!.doClick()
        }
        resetAgents()
        updateAgentBox()
        playersList!!.selectedIndex = 0
        center(this)
        updateDisplay()
        isVisible = true
    }

    fun updateDisplay() {

        removeButton!!.isEnabled = model!!.size() > 2
        if (playersList.selectedValue != null) {
            val player = playersList.selectedValue as Player
            playerLabel!!.text = player.name
            playersList!!.repaint() //since a players name has changed, make sure the playersList also displays the change
            playerLabel!!.foreground = player.color
            moveUpButton!!.isEnabled = model!!.indexOf(player) > 0
            moveDownButton!!.isEnabled = model!!.indexOf(player) < model!!.size() - 1
            agentBox!!.isEnabled = true
            customizeAgentButton!!.isEnabled = player.agent.isAI
            selectAgentFor(player)
        } else {
            moveUpButton!!.isEnabled = false
            moveDownButton!!.isEnabled = false
            removeButton!!.isEnabled = false
            agentBox!!.setEnabled(false)
        }
        startButton!!.isEnabled = requiredNumber <= 0 || model!!.size() == requiredNumber
    }

    fun updateAgentBox() {
        agentBox!!.removeAllItems()
        if (clientHolder!!.getClient() != null
            && clientHolder!!.getClient()!!.isConnected
        ) {
            try {
                val map: Map<Long, String> = clientHolder!!.getClient()!!.getAllConnected()
                for ((key, value) in map) {
                    agentBox!!.addItem(NetworkPlayerItem(key!!, value!!))
                }
            } catch (ex: CallException) {
                ex.printStackTrace()
            }
        } else {
            agentBox!!.addItem(LocalHumanAgent())
        }
        for (availableClass in IncludedResources.AGENTS) {
            try {
                agentBox!!.addItem(availableClass.newInstance() as Agent)
            } catch (e: InstantiationException) {
                e.printStackTrace()
            } catch (e: IllegalAccessException) {
                e.printStackTrace()
            }
        }
    }

    private fun getSessionID(`object`: Any): Long {
        return if (`object` is NetworkPlayerItem) {
            `object`.sessionID
        } else 0L
    }

    private fun selectAgentFor(player: Player) {
        val agent = player.agent
        val id = player.sessionID
        var found = false
        var i = 0
        while (i < agentBox!!.itemCount && !found) {
            if ((agent is LocalHumanAgent
                        && getSessionID(agentBox!!.getItemAt(i)) == id)
                || agentBox!!.getItemAt(i).javaClass == agent.javaClass
            ) {
                agentBox!!.selectedIndex = i
                found = true
            }
            ++i
        }
        if (!found) {
            agentBox!!.selectedIndex = 0
            player.sessionID = 0
            player.agent = LocalHumanAgent()
        }
    }

    fun resetAgents() {
        for (player in board!!.players) {
            player.agent = BetaAgent()
            player.sessionID = 0
        }
    }

    fun bindUnassignedPlayersToLocalAgents() {
        if (clientHolder!!.getClient() != null
            && clientHolder!!.getClient()!!.isConnected
        ) {
            for (i in 0 until playersList!!.model.size) {
                val player = playersList!!.model.getElementAt(i) as Player
                if (player.sessionID == 0L) {
                    player.sessionID = clientHolder!!.getClient()!!.connectionID
                }
            }
        }
    }

    override fun connectionMade() {
        updateAgentBox()
        updateDisplay()
        resetAgents()
        connectionListener!!.connectionMade()
    }

    fun close(acceptChoices: Boolean) {
        if (isVisible) {
            connectPanel!!.disposeServerListDialog()
            if (acceptChoices) {
                bindUnassignedPlayersToLocalAgents()
                board!!.players.clear()
                for (i in 0 until model!!.size()) {
                    board!!.players.add((model!![i] as Player))
                }
                gameLoader!!.loadFile(newGame, replay, customizeRules, document)
            } else {
                gameLoader!!.clearGame()
            }
            isVisible = false
        }
    }

    /**
     * This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private fun initComponents() {
        var gridBagConstraints: GridBagConstraints
        jPanel1 = JPanel()
        jButton1 = JButton()
        playersPanel = JPanel()
        jScrollPane1 = JScrollPane()
        addButton = JButton()
        removeButton = JButton()
        moveUpButton = JButton()
        moveDownButton = JButton()
        playerLabel = JLabel()
        agentBox = JComboBox<Agent>()
        renameButton = JButton()
        colorButton = JButton()
        refreshButton = JButton()
        customizeAgentButton = JButton()
        jPanel2 = JPanel()
        saveSetupButton = JButton()
        loadSetupButton = JButton()
        networkPanel = JPanel()
        connectPanel = ConnectPanel()
        closePanel = JPanel()
        startButton = JButton()
        cancelButton = JButton()
        jButton1!!.text = "jButton1"
        contentPane.layout = BoxLayout(contentPane, BoxLayout.Y_AXIS)
        defaultCloseOperation = DO_NOTHING_ON_CLOSE
        title = "Players"
        isResizable = false
        addWindowListener(object : WindowAdapter() {
            override fun windowClosing(evt: WindowEvent) {
                formWindowClosing(evt)
            }
        })
        playersPanel!!.layout = GridBagLayout()
        playersPanel!!.border = BorderFactory.createEmptyBorder(6, 6, 6, 6)
        jScrollPane1!!.minimumSize = Dimension(258, 130)
        playersList!!.setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        playersList!!.addListSelectionListener(ListSelectionListener { evt -> playersListValueChanged(evt) })
        jScrollPane1!!.setViewportView(playersList)
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 1
        gridBagConstraints.gridwidth = GridBagConstraints.REMAINDER
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(jScrollPane1, gridBagConstraints)
        addButton!!.text = "Add"
        addButton!!.addActionListener { evt -> addButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 2
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(addButton, gridBagConstraints)
        removeButton!!.text = "Remove"
        removeButton!!.addActionListener { evt -> removeButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 1
        gridBagConstraints.gridy = 2
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(removeButton, gridBagConstraints)
        moveUpButton!!.text = "Move Up"
        moveUpButton!!.addActionListener { evt -> moveUpButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 2
        gridBagConstraints.gridy = 2
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(moveUpButton, gridBagConstraints)
        moveDownButton!!.text = "Move Down"
        moveDownButton!!.addActionListener { evt -> moveDownButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 3
        gridBagConstraints.gridy = 2
        gridBagConstraints.anchor = GridBagConstraints.EAST
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(moveDownButton, gridBagConstraints)
        playerLabel!!.text = "Player Name"
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 3
        gridBagConstraints.gridwidth = 2
        gridBagConstraints.insets = Insets(6, 8, 6, 6)
        playersPanel!!.add(playerLabel, gridBagConstraints)
        agentBox!!.setMaximumSize(Dimension(27, 22))
        agentBox!!.setMinimumSize(Dimension(27, 22))
        agentBox!!.addItemListener(ItemListener { evt -> agentBoxItemStateChanged(evt) })
        agentBox!!.addActionListener(ActionListener { evt -> agentBoxActionPerformed(evt) })
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 4
        gridBagConstraints.gridwidth = 2
        gridBagConstraints.fill = GridBagConstraints.HORIZONTAL
        gridBagConstraints.anchor = GridBagConstraints.WEST
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(agentBox, gridBagConstraints)
        renameButton!!.text = "Rename..."
        renameButton!!.addActionListener { evt -> renameButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 2
        gridBagConstraints.gridy = 3
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(renameButton, gridBagConstraints)
        colorButton!!.text = "Set Color..."
        colorButton!!.addActionListener { evt -> colorButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 3
        gridBagConstraints.gridy = 3
        gridBagConstraints.anchor = GridBagConstraints.EAST
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(colorButton, gridBagConstraints)
        refreshButton!!.text = "Refresh"
        refreshButton!!.addActionListener { evt -> refreshButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 2
        gridBagConstraints.gridy = 4
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(refreshButton, gridBagConstraints)
        customizeAgentButton!!.text = "Customize..."
        customizeAgentButton!!.addActionListener { evt -> customizeAgentButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 3
        gridBagConstraints.gridy = 4
        gridBagConstraints.anchor = GridBagConstraints.EAST
        gridBagConstraints.insets = Insets(6, 6, 6, 6)
        playersPanel!!.add(customizeAgentButton, gridBagConstraints)
        saveSetupButton!!.text = "Save..."
        saveSetupButton!!.addActionListener { evt -> saveSetupButtonActionPerformed(evt) }
        jPanel2!!.add(saveSetupButton)
        loadSetupButton!!.text = "Load..."
        loadSetupButton!!.addActionListener { evt -> loadSetupButtonActionPerformed(evt) }
        jPanel2!!.add(loadSetupButton)
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 0
        gridBagConstraints.gridwidth = GridBagConstraints.REMAINDER
        gridBagConstraints.fill = GridBagConstraints.BOTH
        playersPanel!!.add(jPanel2, gridBagConstraints)
        contentPane.add(playersPanel)
        networkPanel!!.border = BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(6, 6, 6, 6),
            BorderFactory.createTitledBorder("Network")
        )
        networkPanel!!.add(connectPanel)
        contentPane.add(networkPanel)
        startButton!!.text = "Start"
        startButton!!.alignmentX = 0.5f
        startButton!!.addActionListener { evt -> startButtonActionPerformed(evt) }
        closePanel!!.add(startButton)
        cancelButton!!.text = "Cancel"
        cancelButton!!.addActionListener { evt -> cancelButtonActionPerformed(evt) }
        closePanel!!.add(cancelButton)
        contentPane.add(closePanel)
        pack()
    } // </editor-fold>//GEN-END:initComponents

    private fun agentBoxActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_agentBoxActionPerformed
    } //GEN-LAST:event_agentBoxActionPerformed

    private fun formWindowClosing(evt: WindowEvent) { //GEN-FIRST:event_formWindowClosing
        close(false)
    } //GEN-LAST:event_formWindowClosing

    private fun cancelButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_cancelButtonActionPerformed
        close(false)
    } //GEN-LAST:event_cancelButtonActionPerformed

    private fun loadSetupButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_loadSetupButtonActionPerformed
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            val document = readDocument(fileChooser.selectedFile)
            if (document == null) {
                JOptionPane.showMessageDialog(
                    this, "Could not open file",
                    "Error", JOptionPane.ERROR_MESSAGE, null
                )
                return
            }
            try {
                parseOnlyPlayerList(document, board!!)
                if (board!!.players.size > 1) {
                    val newModel: DefaultListModel<Player> = DefaultListModel<Player>()
                    newModel.removeAllElements()
                    for (player in board!!.players) {
                        player.sessionID = 0
                        newModel.addElement(player)
                    }
                    model = newModel
                    playersList!!.setModel(model)
                    updateDisplay()
                }
            } catch (e: InvalidXMLException) {
                JOptionPane.showMessageDialog(
                    this, "Player list data is invalid",
                    "Error", JOptionPane.ERROR_MESSAGE, null
                )
            }
        }
    } //GEN-LAST:event_loadSetupButtonActionPerformed

    private fun saveSetupButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_saveSetupButtonActionPerformed
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            val players: MutableList<Player> = ArrayList()
            for (i in 0 until model!!.size()) {
                players.add(model!![i] as Player)
            }
            if (!writeDocument(
                    fileChooser.selectedFile,
                    createPlayerListDocument(players)
                )
            ) {
                JOptionPane.showMessageDialog(
                    this, "Could not write to file",
                    "Error", JOptionPane.ERROR_MESSAGE, null
                )
            }
        }
    } //GEN-LAST:event_saveSetupButtonActionPerformed

    private fun customizeAgentButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_customizeAgentButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        showDialog((parent as Frame), player.agent, true)
    } //GEN-LAST:event_customizeAgentButtonActionPerformed

    private fun refreshButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_refreshButtonActionPerformed
        updateAgentBox()
    } //GEN-LAST:event_refreshButtonActionPerformed

    private fun agentBoxItemStateChanged(evt: ItemEvent) { //GEN-FIRST:event_agentBoxItemStateChanged
        val index = playersList!!.selectedIndex

        if (playersList!!.selectedValue != null) {
            val player = playersList!!.selectedValue as Player
            val selected = agentBox!!.selectedItem
            if (selected != null) {
                if (selected is Agent) {
                    try {
                        player.agent = (selected.javaClass.newInstance() as Agent)
                    } catch (e: InstantiationException) {
                        e.printStackTrace()
                    } catch (e: IllegalAccessException) {
                        e.printStackTrace()
                    }
                    //                    if( clientHolder.getClient() != null
//                            && clientHolder.getClient().isConnected() ) {
//                        player.setSessionID(clientHolder.getClient().getConnectionID());
//                    } else {
                    player.sessionID = 0
                    //                    }
                } else {
                    // Agents will be handled later for network games
                    player.sessionID = getSessionID(selected)
                    player.agent = LocalHumanAgent()
                }
                if (getSessionID(selected) > 0) {
                    player.name = (selected as NetworkPlayerItem).name
                    playersList!!.repaint()
                }
            }
            customizeAgentButton!!.isEnabled = player.agent.isAI
        }
    } //GEN-LAST:event_agentBoxItemStateChanged

    /**
     * @param evt
     */
    private fun colorButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_colorButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        if (player != null) {
            //this code displays the colorChooser that only has 10 icons in it to choose from
            /*
            final JColorChooser chooser = new JColorChooser();
             
            chooser.setPreviewPanel(new JPanel());
            ColorChooserPanel colorChooserPanel = new ColorChooserPanel();
            colorChooserPanel.setColor(player.getColor());
            AbstractColorChooserPanel panels[] = { colorChooserPanel };
            chooser.setChooserPanels(panels);
             
            JDialog dialog = JColorChooser.createDialog(this,
                    "Choose Player Color", true, chooser, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    result = chooser.getColor();
                }
            }, null);
            dialog.setVisible(true);
             */
            result = JColorChooser.showDialog(this, "Choose Player Color", player.color)
            if (result != null) {
                player.color = result!!
                updateDisplay()
            }
        }
    } //GEN-LAST:event_colorButtonActionPerformed

    private fun renameButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_renameButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        if (player != null) {
            val result = JOptionPane.showInputDialog(
                this, "New name", "Rename",
                JOptionPane.QUESTION_MESSAGE, null, null, player.name
            ) as String
            if (result != null) {
                player.name = result
                updateDisplay()
            }
        }
    } //GEN-LAST:event_renameButtonActionPerformed

    private fun startButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_startButtonActionPerformed
        close(true)
    } //GEN-LAST:event_startButtonActionPerformed

    private fun addButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_addButtonActionPerformed
        val player = Player(
            "Player " + (model!!.size() + 1), getDefaultColor(
                model!!.size()
            )
        )
        player.agent = BetaAgent()
        model!!.addElement(player)
        updateDisplay()
    } //GEN-LAST:event_addButtonActionPerformed

    private fun removeButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_removeButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        if (player != null) {
            val index = model!!.indexOf(player)
            model!!.remove(index)
            if (model!!.size() > index) {
                playersList!!.setSelectedIndex(index)
            } else {
                playersList!!.setSelectedIndex(index - 1)
            }
        }
        updateDisplay()
    } //GEN-LAST:event_removeButtonActionPerformed

    private fun moveUpButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_moveUpButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        if (player != null) {
            val index = model!!.indexOf(player)
            model!!.add(index, model!!.remove(index - 1))
        }
        updateDisplay()
    } //GEN-LAST:event_moveUpButtonActionPerformed

    private fun moveDownButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_moveDownButtonActionPerformed
        val player = playersList!!.selectedValue as Player
        if (player != null) {
            val index = model!!.indexOf(player)
            model!!.add(index, model!!.remove(index + 1))
        }
        updateDisplay()
    } //GEN-LAST:event_moveDownButtonActionPerformed

    private fun playersListValueChanged(evt: ListSelectionEvent) { //GEN-FIRST:event_playersListValueChanged
        updateDisplay()
    } //GEN-LAST:event_playersListValueChanged

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private var addButton: JButton? = null
    private var agentBox: JComboBox<Agent>? = null
    private var cancelButton: JButton? = null
    private var closePanel: JPanel? = null
    private var colorButton: JButton? = null
    private var connectPanel: ConnectPanel? = null
    private var customizeAgentButton: JButton? = null
    private var jButton1: JButton? = null
    private var jPanel1: JPanel? = null
    private var jPanel2: JPanel? = null
    private var jScrollPane1: JScrollPane? = null
    private var loadSetupButton: JButton? = null
    private var moveDownButton: JButton? = null
    private var moveUpButton: JButton? = null
    private var networkPanel: JPanel? = null
    private var playerLabel: JLabel? = null
    private val playersList = JList<Player>()
    private var playersPanel: JPanel? = null
    private var refreshButton: JButton? = null
    private var removeButton: JButton? = null
    private var renameButton: JButton? = null
    private var saveSetupButton: JButton? = null
    private var startButton: JButton? = null // End of variables declaration//GEN-END:variables

    /**
     * Creates new form PlayersDialog
     */
    init {
        initComponents()
        basicTitle = title
    }
}