/*
 * MapCanvas.java
 *
 * Created on June 20, 2005, 1:09 PM
 *
 */
package org2.invade.gui

import org2.invade.model.*
import org2.invade.resources.ResourceAnchor
import java.awt.*
import java.awt.event.MouseEvent
import java.awt.geom.AffineTransform
import java.awt.geom.Ellipse2D
import java.awt.image.AffineTransformOp
import java.awt.image.BufferedImageOp
import java.io.IOException
import java.util.*
import javax.imageio.ImageIO
import javax.swing.JPanel
import javax.swing.Timer
import javax.swing.ToolTipManager

class MapCanvas : JPanel() {
    private var board: Board? = null
    private val highlighted: MutableList<Territory> = mutableListOf()
    private var zoomFactor = 0.62
    var isShowShapes = false
    var isShowNames = false
    var isShowHighlight = true
    var isShowCenter = false
    var isShowLandingSites = false
    var isShowTerritoryTypes = false
    var isShowContinents = true
    var isShowBorders = true
    var isShowBordersOverImage = false
    var isShowUnits = true
    var isShowSpecialIcons = true
    var isShowOwnerCircle = true
    var isIncludeSpecialUnitsInCount = false
    var isScrollToHighlighted = true
    var showEdgeTypes = EnumSet.noneOf(EdgeType::class.java)
    var textColor = Color.WHITE
    var borderColor = Color.WHITE
    var highlightColor = Color.YELLOW
    var centerColor = Color.WHITE
    var backgroundColor = Color.BLACK
    var plagueColor = Color(0, 96, 0)
    private val ownerCircleSize = 32
    private val ownerSelectedCircleSize = 48
    private val centerSize = 12
    private val landingSiteSize = centerSize + 7
    private val borderStroke: Stroke = BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
    private val highlightStroke: Stroke = BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
    private val normalStroke: Stroke = BasicStroke(1.0f)
    private val nameFont = Font("Arial", Font.PLAIN, 12)
    private val unitsFont = Font("Arial", Font.BOLD, 24)
    var backgroundImage: Image? = null
    private val timer: Timer? = null
    private val blink = 0
    public override fun paintComponent(graphics: Graphics) {
        if (board == null) {
            updateSize()
            return
        }
        graphics.color = backgroundColor
        graphics.fillRect(0, 0, width, height)
        if (backgroundImage != null) {
            graphics.drawImage(
                backgroundImage, 0, 0, width, height,
                backgroundColor, this
            )
        }
        val page = graphics as Graphics2D
        val old = page.transform
        page.transform(AffineTransform.getScaleInstance(zoomFactor, zoomFactor))

        //this bufferedimageop is used to display the playerImage BufferedImages...(the player Territory icons)
        var biop: BufferedImageOp? = null
        val at = AffineTransform()
        at.scale(1.0, 1.0)
        biop = AffineTransformOp(
            at,
            AffineTransformOp.TYPE_BILINEAR
        )
        if (getBoard() != null) {
            page.stroke = borderStroke
            for (territory in getBoard()!!.territories) {
                if (isShowShapes) {
                    if (territory.shape.npoints > 0) {
                        page.color = territory.owner.color
                        if (isShowTerritoryTypes) {
                            page.color = territory.type.color
                        }
                        if (isShowContinents
                            && territory.continent != null
                            && territory.continent!!.color != null
                        ) {
                            page.color = territory.continent!!.color
                        }
                        page.fillPolygon(territory.shape)
                    }
                }
            }
            if (backgroundImage == null || isShowBordersOverImage) {
                for (territory in getBoard()!!.territories) {
                    if (territory.shape.npoints > 0) {
                        if (isShowBorders) {
                            page.color = borderColor
                            page.drawPolygon(territory.shape)
                        }
                    }
                }
            }
            for (territory in getBoard()!!.territories) {
                val needCenter = (isShowCenter
                        || territory.isLandingSite && isShowLandingSites)
                if (needCenter) {
                    page.color = centerColor
                    page.fillOval(
                        territory.center.x - centerSize / 2,
                        territory.center.y - centerSize / 2,
                        centerSize, centerSize
                    )
                    if (territory.isLandingSite && isShowLandingSites) {
                        page.stroke = normalStroke
                        page.drawOval(
                            territory.center.x - 1 - landingSiteSize / 2,
                            territory.center.y - 1 - landingSiteSize / 2,
                            landingSiteSize, landingSiteSize
                        )
                    }
                }
                if (territory.isDevastated) {
                    val devastationIcon = board!!.rules.devastatedIcon
                    devastationIcon!!.paintIcon(
                        this, page,
                        territory.center.x - devastationIcon.iconWidth / 2,
                        territory.center.y - devastationIcon.iconHeight / 2
                    )
                }
                if (isShowUnits && !territory.isDevastated) {
                    if (isShowOwnerCircle) {
                        page.color = territory.owner.color
                        page.stroke = borderStroke

                        //first, draw any icons for hte territory
                        if (board!!.turnMode == TurnMode.CLAIM_TERRITORIES) {
                            //just highlight the attacking territory
                            if (territory == board!!.attackingTerritory) {
                                MapIcon.FLAG.paintIcon(
                                    this, page,
                                    territory.center.x + 7, territory.center.y - 19
                                )
                            }
                        } else {
                            if (getHighlighted().contains(territory)
                                && territory.shape.npoints > 0
                            ) {
                                /*
                                int alpha;
                                if( blink == 0 ) {
                                    alpha = 60;
                                } else {
                                    alpha = 25;
                                }
                                page.setColor(new Color(255, 255, 255, alpha));
                                page.fillPolygon(territory.getShape());
                                 */
                                if (territory == board!!.defendingTerritory) {
                                    MapIcon.DEFENSE.paintIcon(
                                        this, page,
                                        territory.center.x + 15, territory.center.y - 12
                                    )
                                } else {
                                    MapIcon.ATTACK.paintIcon(
                                        this, page,
                                        territory.center.x + 5, territory.center.y - 23
                                    )
                                }
                            }
                        }
                        if (territory.isPlague) {
                            MapIcon.PLAGUE.paintIcon(
                                this, page,
                                territory.center.x - 37, territory.center.y - 42
                            )
                        }

                        //then, draw the player territory icon and determine text color
                        //set the text color depending on the brightness of the player's color
                        //Brightness = ((Red value X 299) + (Green value X 587) + (Blue value X 114)) / 1000
                        val playercolor = territory.owner.color
                        val brightness =
                            ((playercolor.red * 299 + playercolor.green * 587 + playercolor.blue * 114) / 1000).toDouble()
                        textColor = if (brightness > 125) {
                            Color.black
                        } else {
                            Color.white
                        }
                        if (territory.owner !== Player.NEUTRAL) {
                            page.drawImage(
                                territory.owner.getPlayerImage(), biop,
                                territory.center.x - territory.owner.getPlayerImage()!!.width / 2,
                                territory.center.y - territory.owner.getPlayerImage()!!.height / 2
                            )
                        } else {
                            MapIcon.DARK_GRAY.paintIcon(
                                this, page,
                                territory.center.x - 2 - MapIcon.DARK_GRAY.iconWidth / 2,
                                territory.center.y + 2 - MapIcon.DARK_GRAY.iconHeight / 2
                            )
                        }
                    }
                    page.color = textColor
                    page.font = unitsFont
                    val string =
                        Integer.toString(if (isIncludeSpecialUnitsInCount) territory.force.mobileIndependentSize else territory.force.getRegularUnits())
                    if (!territory.force.specialUnits.isEmpty()) {
                        if (isShowSpecialIcons) {
                            page.stroke = normalStroke
                            drawUnitIcons(
                                page,
                                territory.center.x,
                                territory.center.y - 32 - if (needCenter) 16 else 0,
                                territory.force
                            )
                        }
                    }
                    drawCenteredString(
                        string, page, territory.center,
                        if (needCenter) -0.4 else 0.3
                    )
                }
                if (isShowNames) {
                    page.color = textColor
                    page.font = nameFont
                    drawCenteredString(territory.name, page, territory.center, 1.5)
                }
                if (backgroundImage == null || isShowBordersOverImage) {
                    if (isShowHighlight) {
                        if (getHighlighted().contains(territory)) {
                            if (territory.shape.npoints > 0) {
                                page.stroke = highlightStroke
                                page.color = highlightColor
                                page.drawPolygon(territory.shape)
                            }
                        }
                    }
                }
                for (adjacent in territory.adjacent) {
                    val type = territory.getEdgeType(adjacent)
                    if (type != null) {
                        if (showEdgeTypes.contains(type)) {
                            page.color = type.color
                            page.stroke = type.stroke
                            val fromX = territory.center.x
                            val fromY = territory.center.y
                            var toX = adjacent.center.x
                            val toY = adjacent.center.y
                            if (type.isWrapHorizontal) {
                                if (toX > fromX) {
                                    toX -= getBoard()!!.size.width
                                } else if (toX < fromX) {
                                    toX += getBoard()!!.size.width
                                }
                                page.drawLine(fromX, fromY, toX, toY)
                            } else if (fromX < toX || fromX == toX && fromY < toY) {
                                page.drawLine(fromX, fromY, toX, toY)
                            }
                        }
                        if (type === EdgeType.MAELSTROM) {
                            //draw a sunk icon 
                            val xloc =
                                territory.center.x - (territory.center.x - adjacent.center.x) / 2 - MapIcon.SUNK_MARKER.iconWidth / 2
                            val yloc =
                                territory.center.y - (territory.center.y - adjacent.center.y) / 2 - MapIcon.SUNK_MARKER.iconHeight / 2
                            MapIcon.SUNK_MARKER.paintIcon(
                                this, page,
                                xloc, yloc
                            )
                        }
                    }
                }
                if (isIconsEnabled) {
                    val status = territory.territoryStatus
                    if (status !== Territory.Status.NONE) {
                        if (System.currentTimeMillis() - territory.iconPlacedTime >
                            status.displayTime
                        ) {
                            territory.territoryStatus = Territory.Status.NONE

                            //you have to flush the image in order to get the application to stop repainting!
                            status.image!!.flush()
                        } else if (status.image != null) {
                            page.drawImage(
                                status.image,
                                territory.center.x + status.offsetX,
                                territory.center.y + status.offsetY, this
                            )
                        }
                    }
                }
            }
        }
        page.transform = old
    }

    /* Draws string on page at (point.x, point.y + h * heightFactor),
     * where h is the height of string, and the string is anchored at
     * approximately the center of the baseline. */
    fun drawCenteredString(
        string: String?, page: Graphics, point: Point,
        heightFactor: Double
    ) {
        val bounds = page.fontMetrics.getStringBounds(
            string, page
        )
        page.drawString(
            string,
            (point.x - bounds.width / 2).toInt() + 1,
            (point.y + bounds.height * heightFactor).toInt()
        )
    }

    /* Draw the unit icons at height y, centering them horizontally around x */
    fun drawUnitIcons(page: Graphics?, x: Int, y: Int, force: Force) {
        var width = 0
        for (unit in force.specialUnits) {
            val icon = if (zoomFactor < 1.0) unit.plainIcon else unit.icon
            if (icon != null) {
                width += icon.iconWidth
            }
        }
        var currentX = x - width / 2
        for (unit in force.specialUnits) {
            val icon = if (zoomFactor < 1.0) unit.plainIcon else unit.icon
            if (icon != null) {
                icon.paintIcon(this, page, currentX, y)
                currentX += icon.iconWidth
            }
        }
    }

    fun getBoard(): Board? {
        return board
    }

    fun setBoard(board: Board?) {
        this.board = board
        updateImage()
        updateSize()
    }

    fun getHighlighted(): MutableList<Territory> {
        return highlighted
    }

    fun setHighlighted(single: Territory?) {
        highlighted.clear()
        addHighlighted(single)
    }

    fun setHighlighted(first: Territory?, second: Territory?) {
        highlighted.clear()
        addHighlighted(first)
        addHighlighted(second)
    }

    private fun addHighlighted(territory: Territory?) {
        if (territory != null) {
            highlighted.add(territory)
        }
    }

    fun getCenterEllipse(territory: Territory): Ellipse2D {
        return Ellipse2D.Double(
            (territory.center.x - centerSize / 2).toDouble(),
            (territory.center.y - centerSize / 2).toDouble(),
            centerSize.toDouble(), centerSize.toDouble()
        )
    }

    fun getZoomFactor(): Double {
        return zoomFactor
    }

    fun setZoomFactor(zoomFactor: Double) {
        this.zoomFactor = zoomFactor
        updateSize()
    }

    fun resolveZoom(point: Point): Point {
        return Point((point.x / zoomFactor).toInt(), (point.y / zoomFactor).toInt())
    }

    fun updateImage() {
        if (board == null || board!!.mapImage == null) {
            backgroundImage = null
        } else {
            val url = ResourceAnchor::class.java.getResource("maps/images/" + board!!.mapImage)
            if (url != null) {
                try {
                    backgroundImage = ImageIO.read(url)
                } catch (ex: IOException) {
                    ex.printStackTrace()
                }
            } else {
                backgroundImage = null
            }
        }
        repaint()
    }

    fun updateSize() {
        if (getBoard() != null) {
            preferredSize = Dimension(
                (getBoard()!!.size.width * getZoomFactor()).toInt(),
                (getBoard()!!.size.height * getZoomFactor()).toInt()
            )
            revalidate()
            repaint()
        } else {
            preferredSize = Dimension(0, 0)
            revalidate()
        }
    }

    /* Tries getBoard().getTerritoryAt(point), but also checks
     * "centers" of territories */
    fun getTerritoryAt(point: Point?): Territory? {
        var result = getBoard()!!.getTerritoryAt(point)
        if (result == null) {
            for (territory in getBoard()!!.territories) {
                if (getCenterEllipse(territory).contains(point)) {
                    result = territory
                }
            }
        }
        return result
    }

    override fun getToolTipText(event: MouseEvent): String {
        val territory = getTerritoryAt(resolveZoom(event.point))
        if (territory != null) {
            val toolTip = StringBuilder("<html><b>")
            toolTip.append(territory.name).append("</b><br>")
            if (territory.continent != null) {
                if (territory.continent!!.color != null) {
                    toolTip.append("<font color=#")
                    toolTip.append(colorToHex(territory.continent!!.color))
                    toolTip.append(">")
                }
                toolTip.append(" (").append(territory.continent!!.name)
                toolTip.append(", Bonus: " + territory.continent!!.bonus)
                toolTip.append(")<br>")
                if (territory.continent!!.color != null) {
                    toolTip.append("</font>")
                }
            }
            toolTip.append("<font color=#")
            toolTip.append(colorToHex(territory.owner.color))
            toolTip.append(">").append(territory.owner.name)
            toolTip.append("</font>").append("<br>").append("Units:  ")
            toolTip.append(territory.force.getRegularUnits())
            for (special in territory.force.specialUnits) {
                toolTip.append("<br><font color=#")
                toolTip.append(colorToHex(special.color)).append(">")
                toolTip.append(special.toString())
                toolTip.append("</font>")
            }
            toolTip.append("</html>")
            return toolTip.toString()
        }
        return ""
    }

    companion object {
        @get:Synchronized
        @set:Synchronized
        var isIconsEnabled = true
        fun colorToHex(color: Color): String {
            val red = Integer.toString(color.red, 16)
            val green = Integer.toString(color.green, 16)
            val blue = Integer.toString(color.blue, 16)
            return (if (red.length == 1) "0$red" else red) +
                    (if (green.length == 1) "0$green" else green) +
                    if (blue.length == 1) "0$blue" else blue
        }
    }

    init {
        ToolTipManager.sharedInstance().registerComponent(this)

        //make the gui refresh itself every half second
        /*
        timer = new Timer(500, new ActionListener() {
              public void actionPerformed(ActionEvent e) {
                  if( blink == 0 ) {
                      blink = 1;
                  } else {
                      blink = 0;
                  }
                  repaint();
              }
           });
        timer.start();
         */
    }
}