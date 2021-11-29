package org2.invade.gui

import org2.invade.model.SpecialUnit
import java.awt.Component
import javax.swing.JList
import javax.swing.DefaultListCellRenderer
import javax.swing.ListCellRenderer

class ListCellRenderer : ListCellRenderer<SpecialUnit>{
    override fun getListCellRendererComponent(
        list: JList<out SpecialUnit>?,
        value: SpecialUnit?,
        index: Int,
        isSelected: Boolean,
        cellHasFocus: Boolean
    ): Component {
        if (value == null) {
            return DefaultListCellRenderer()
        }
        val component: Component = (value as SpecialUnit).listCellRendererComponent
        if (isSelected) {
            component.background = list!!.selectionBackground
            component.foreground = list!!.selectionForeground
        } else {
            component.background = list!!.background
            component.foreground = list!!.foreground
        }
        return component
    }


}