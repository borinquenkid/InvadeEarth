package org2.invade.gui

import org2.invade.model.EdgeType
import org2.invade.model.Player
import java.awt.Color
import java.awt.Component
import java.awt.Toolkit
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.lang.reflect.InvocationTargetException
import java.util.*
import javax.swing.*

class ViewMenu(private val window: Component, private val mapCanvas: MapCanvas) : JMenu("View"), ActionListener {
    private val setZoom: JMenuItem
    private val zoomIn: JMenuItem
    private val zoomOut: JMenuItem
    private val zoom100Percent: JMenuItem
    private val showEdgeTypesMenu: JMenu
    private val showNoEdges: JMenuItem
    private val showAllEdges: JMenuItem
    private val neutralColor: JMenuItem
    private val setBackgroundImage: JMenuItem
    private val setNoBackgroundImage: JMenuItem
    private val fileChooser: JFileChooser
    override fun actionPerformed(actionEvent: ActionEvent) {
        if (actionEvent.source === setZoom) {
            val result = JOptionPane.showInputDialog(
                window, "Zoom factor", "Set Zoom", 3, null, null, java.lang.Double.valueOf(
                    mapCanvas.getZoomFactor()
                )
            )
            if (result != null) {
                try {
                    mapCanvas.setZoomFactor(Math.max(0.015625, Math.min(16.0, result.toString().toDouble())))
                } catch (e: NumberFormatException) {
                } // Ignore bad user input; keep previous value
            }
        } else if (actionEvent.source === zoomIn) {
            mapCanvas.setZoomFactor(Math.min(16.0, mapCanvas.getZoomFactor() * 1.5))
        } else if (actionEvent.source === zoomOut) {
            mapCanvas.setZoomFactor(Math.max(0.015625, mapCanvas.getZoomFactor() / 1.5))
        } else if (actionEvent.source === zoom100Percent) {
            mapCanvas.setZoomFactor(1.0)
        } else if (actionEvent.source === showNoEdges) {
            mapCanvas.showEdgeTypes = EnumSet.noneOf(EdgeType::class.java)
            for (i in 0 until showEdgeTypesMenu.itemCount) {
                showEdgeTypesMenu.getItem(i).isSelected = false
            }
        } else if (actionEvent.source === showAllEdges) {
            mapCanvas.showEdgeTypes = EnumSet.allOf(EdgeType::class.java)
            for (i in 0 until showEdgeTypesMenu.itemCount) {
                showEdgeTypesMenu.getItem(i).isSelected = true
            }
        } else if (actionEvent.source === neutralColor) {
            Player.NEUTRAL.color = chooseColor(Player.NEUTRAL.color)
        } else if (actionEvent.source === setBackgroundImage) {
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                mapCanvas.backgroundImage = Toolkit.getDefaultToolkit()
                    .createImage(fileChooser.selectedFile.toString())
                setNoBackgroundImage.isEnabled = true
            }
        } else if (actionEvent.source === setNoBackgroundImage) {
            mapCanvas.backgroundImage = null
            setNoBackgroundImage.isEnabled = false
        }
        mapCanvas.repaint()
    }

    fun chooseColor(initial: Color): Color {
        val result = JColorChooser.showDialog(window, "Select Color", initial)
        return result ?: initial
    }

    fun updateShowEdgeTypes(edgeType: EdgeType?, show: Boolean) {
        if (show) {
            mapCanvas.showEdgeTypes.add(edgeType)
        } else {
            mapCanvas.showEdgeTypes.remove(edgeType)
        }
        mapCanvas.repaint()
    }

    /* Adds a JCheckBoxMenuItem to toggle a boolean value using "get" and "is"
     * prefixed methods from mapCanvas.  Note that memberName should begin
     * with a capital letter, since the prefixes will be the first "words"
     * in the method names. */
    fun addBooleanItem(menuName: String?, memberName: String) {
        val isMethodName = "is$memberName"
        val setMethodName = "set$memberName"
        for (method in mapCanvas.javaClass.methods) {
            if (method.name == isMethodName) {
                try {
                    val finalMethod = method
                    val item = JCheckBoxMenuItem(
                        menuName,
                        (method.invoke(mapCanvas, *arrayOf()) as Boolean)
                    )
                    item.addActionListener { actionEvent ->
                        if (actionEvent.source === item) {
                            try {
                                val setMethod = mapCanvas.javaClass.getMethod(
                                    setMethodName, java.lang.Boolean.TYPE
                                )
                                setMethod.invoke(mapCanvas, item.isSelected)
                                mapCanvas.repaint()
                            } catch (e: NoSuchMethodException) { // Should never happen
                            } catch (e: IllegalAccessException) { // Should never happen
                            } catch (e: InvocationTargetException) { // Should never happen
                            }
                        }
                    }
                    add(item)
                } catch (e: IllegalAccessException) { // Should never happen
                } catch (e: InvocationTargetException) { // Should never happen
                }
            }
        }
    }

    /* Adds a JMenuItem with a color icon to let the user set a particular
     * color value using "get" and "set" prefixed methods from mapCanvas.
     * Note that memberName should begin with a capital letter, since the
     * prefixes will be the first "words" in the method names. */
    fun addColorItem(menuName: String?, memberName: String) {
        val getMethodName = "get$memberName"
        val setMethodName = "set$memberName"
        for (method in mapCanvas.javaClass.methods) {
            if (method.name == getMethodName) {
                val item = JMenuItem(menuName)
                item.icon = object : ColorIcon() {
                    // Should never happen
                    // Should never happen
                    override val color: Color?
                        get() {
                            try {
                                return method.invoke(mapCanvas, *arrayOf()) as Color
                            } catch (e: IllegalAccessException) { // Should never happen
                            } catch (e: InvocationTargetException) { // Should never happen
                            }
                            return null
                        }
                }
                item.addActionListener { actionEvent ->
                    if (actionEvent.source === item) {
                        try {
                            val setMethod = mapCanvas.javaClass.getMethod(
                                setMethodName, Color::class.java
                            )
                            val old = method.invoke(mapCanvas, *arrayOf()) as Color
                            setMethod.invoke(mapCanvas, chooseColor(old))
                            mapCanvas.repaint()
                        } catch (e: NoSuchMethodException) { // Should never happen
                        } catch (e: IllegalAccessException) { // Should never happen
                        } catch (e: InvocationTargetException) { // Should never happen
                        }
                    }
                }
                add(item)
            }
        }
    }

    companion object {
        const val MIN_ZOOM = 0.015625
        const val MAX_ZOOM = 16.0
        const val ZOOM_FACTOR = 1.5
    }

    init {
        fileChooser = JFileChooser()
        setZoom = JMenuItem("Set Zoom...")
        setZoom.addActionListener(this)
        //        setZoom.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_ASTERISK,
//                InputEvent.CTRL_MASK));
        add(setZoom)
        zoomIn = JMenuItem("Zoom In")
        zoomIn.addActionListener(this)
        //        zoomIn.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_PLUS,
//                InputEvent.CTRL_MASK));
        add(zoomIn)
        zoomOut = JMenuItem("Zoom Out")
        zoomOut.addActionListener(this)
        //        zoomOut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS,
//                InputEvent.CTRL_MASK));
        add(zoomOut)
        zoom100Percent = JMenuItem("Zoom to 100%")
        zoom100Percent.addActionListener(this)
        //        zoom100Percent.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_ASTERISK,
//                InputEvent.CTRL_MASK));
        add(zoom100Percent)
        addSeparator()
        addBooleanItem("Show Borders", "ShowBorders")
        addBooleanItem("Highlight Selected Territory", "ShowHighlight")
        addBooleanItem("Draw Borders Over Image", "ShowBordersOverImage")
        addSeparator()
        addBooleanItem("Fill Territories", "ShowShapes")
        addBooleanItem("Show Continents", "ShowContinents")
        addBooleanItem("Show Territory Types", "ShowTerritoryTypes")
        addSeparator()
        addBooleanItem("Show Territory Names", "ShowNames")
        addBooleanItem("Show Center", "ShowCenter")
        addBooleanItem("Show Landing Sites", "ShowLandingSites")
        addSeparator()
        addBooleanItem("Indicate Owner", "ShowOwnerCircle")
        addBooleanItem("Show Number of Units", "ShowUnits")
        addBooleanItem("Show Special Unit Icons", "ShowSpecialIcons")
        addBooleanItem("Count All Mobile Units", "IncludeSpecialUnitsInCount")
        addSeparator()
        addBooleanItem("Show Territory Status", "IconsEnabled")
        addBooleanItem("Scroll to Selected Territory", "ScrollToHighlighted")
        addSeparator()
        showEdgeTypesMenu = JMenu("Show Edges")
        for (type in EdgeType.values()) {
            val item: JMenuItem = JCheckBoxMenuItem()
            item.text = type.toString()
            item.isSelected = mapCanvas.showEdgeTypes.contains(type)
            item.addActionListener { updateShowEdgeTypes(type, item.isSelected) }
            showEdgeTypesMenu.add(item)
        }
        add(showEdgeTypesMenu)
        showNoEdges = JMenuItem("Show No Edges")
        showNoEdges.addActionListener(this)
        add(showNoEdges)
        showAllEdges = JMenuItem("Show All Edges")
        showAllEdges.addActionListener(this)
        add(showAllEdges)
        addSeparator()
        addColorItem("Set Text Color...", "TextColor")
        addColorItem("Set Border Color...", "BorderColor")
        addColorItem("Set Highlight Color...", "HighlightColor")
        addColorItem("Set Center Color...", "CenterColor")
        addColorItem("Set Background Color...", "BackgroundColor")
        addColorItem("Set Plague Color...", "PlagueColor")
        neutralColor = JMenuItem("Set Neutral Color...")
        neutralColor.icon = object : ColorIcon() {
            override val color: Color
                get() = Player.NEUTRAL.color
        }
        neutralColor.addActionListener(this)
        add(neutralColor)
        addSeparator()
        setBackgroundImage = JMenuItem("Set Background Image...")
        setBackgroundImage.addActionListener(this)
        add(setBackgroundImage)
        setNoBackgroundImage = JMenuItem("Clear Background")
        setNoBackgroundImage.addActionListener(this)
        setNoBackgroundImage.isEnabled = false
        add(setNoBackgroundImage)
    }
}