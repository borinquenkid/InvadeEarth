/*
 * CustomizerDialog.java
 *
 * Created on July 30, 2005, 8:59 AM
 */
package org2.invade.gui

import org2.invade.model.SuppressedProperty
import java.awt.*
import javax.swing.JDialog
import javax.swing.table.DefaultTableModel
import java.lang.IllegalAccessException
import java.lang.reflect.InvocationTargetException
import java.lang.NumberFormatException
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTable
import javax.swing.JButton
import javax.swing.JComboBox
import java.awt.event.*
import java.lang.InstantiationException
import java.lang.StringBuilder
import java.util.ArrayList

/**
 *
 * @author  Jonathan Crosmer
 */
class CustomizerDialog private constructor(
    parent: Frame, initialObject: Any,
    availableClasses: Iterable<Class<*>>?
) : JDialog(parent) {
    private var currentObject: Any
    private val propertyTypes: MutableList<Class<*>>
    var comboBoxReady: Boolean
    private var availableObjects: MutableList<Any>? = null

    private constructor(
        parent: Frame, modifiableObject: Any,
        editable: Boolean
    ) : this(parent, modifiableObject, null) {
        classComboBox!!.isEnabled = false
        if (!editable) {
            propertyTable!!.isEnabled = false
            resetButton!!.isEnabled = false
            applyButton!!.isEnabled = false
        }
    }

    fun updateClassComboBox() {
        comboBoxReady = false
        classComboBox!!.removeAllItems()
        if (availableObjects == null) {
            classComboBox!!.isEnabled = false
            classComboBox!!.addItem(currentObject)
        } else {
            classComboBox!!.setEnabled(true)
            for (availableObject in availableObjects!!) {
                if (availableObject.javaClass == currentObject.javaClass) {
                    classComboBox!!.addItem(currentObject)
                    classComboBox!!.setSelectedItem(currentObject)
                } else {
                    classComboBox!!.addItem(availableObject)
                }
            }
        }
        comboBoxReady = true
    }

    fun updatePropertyTable() {
        val model = propertyTable!!.model as DefaultTableModel
        model.rowCount = 0
        propertyTypes.clear()
        val methods = currentObject.javaClass.methods
        for (method in methods) {
            try {
                if (method.isAnnotationPresent(SuppressedProperty::class.java)
                    && method.getAnnotation(SuppressedProperty::class.java).value
                ) {
                    continue
                }
                var propertyName: String? = null
                if (method.name.startsWith("get")) {
                    propertyName = method.name.substring(3)
                } else if (method.name.startsWith("is")) {
                    propertyName = method.name.substring(2)
                }
                if (propertyName != null) {
                    if (method.returnType == Int::class.javaPrimitiveType || method.returnType == Boolean::class.javaPrimitiveType || method.returnType == Double::class.javaPrimitiveType || method.returnType == String::class.java) {
                        model.addRow(arrayOf(propertyName, method.invoke(currentObject)))
                    } else if (method.returnType == IntArray::class.java) {
                        model.addRow(arrayOf<Any>(propertyName, toString(method.invoke(currentObject) as IntArray)))
                    } else if (method.returnType == Array<IntArray>::class.java) {
                        model.addRow(
                            arrayOf<Any>(
                                propertyName,
                                toString(method.invoke(currentObject) as Array<IntArray>)
                            )
                        )
                    } else {
                        continue
                    }
                    propertyTypes.add(method.returnType)
                }
            } catch (e: IllegalAccessException) {
            } catch (e: InvocationTargetException) {
            }
        }
        pack()
    }

    fun save() {
        val model = propertyTable!!.model as DefaultTableModel
        val methods = currentObject.javaClass.methods
        for (i in 0 until model.rowCount) {
            val propertyName = model.getValueAt(i, 0) as String
            for (method in methods) {
                try {
                    if (method.name == "set$propertyName") {
                        val value = propertyTable!!.getValueAt(i, 1).toString()
                        val type = propertyTypes[i]
                        if (type == Int::class.javaPrimitiveType) {
                            method.invoke(currentObject, value.toInt())
                        } else if (type == Boolean::class.javaPrimitiveType) {
                            method.invoke(currentObject, java.lang.Boolean.parseBoolean(value))
                        } else if (type == Double::class.javaPrimitiveType) {
                            method.invoke(currentObject, value.toDouble())
                        } else if (type == String::class.java) {
                            method.invoke(currentObject, value)
                        } else if (type == IntArray::class.java) {
                            val parseIntArray: IntArray = parseIntArray(value)
                            method.invoke(currentObject, parseIntArray)
                        } else if (type == Array<IntArray>::class.java) {
                            method.invoke(currentObject, parseIntArray2D(value) as Any)
                        }
                    }
                } catch (e: IllegalAccessException) {
                } catch (e: InvocationTargetException) {
                } catch (e: NumberFormatException) {
                }
            }
        }
    }

    fun toString(values: IntArray): String {
        if (values.size == 0) {
            return ""
        }
        val result = StringBuilder(Integer.toString(values[0]))
        for (i in 1 until values.size) {
            result.append(", ").append(values[i])
        }
        return result.toString()
    }

//    fun parseIntArray(string: String): Array<out Any>? {
//        val values = string.split(",".toRegex()).toTypedArray()
//        val integers: MutableList<Int> = ArrayList()
//        for (value in values) {
//            integers.add(value.trim { it <= ' ' }.toInt())
//        }
//        val result = IntArray(integers.size)
//        for (i in result.indices) {
//            result[i] = integers[i]
//        }
//        return result
//    }

    fun parseIntArray(string: String): IntArray {
        val values = string.split(",".toRegex()).toTypedArray()
        val integers: MutableList<Int> = ArrayList()
        for (value in values) {
            integers.add(value.trim { it <= ' ' }.toInt())
        }
        val result = IntArray(integers.size)
        for (i in result.indices) {
            result[i] = integers[i]
        }
        return result
    }

    fun toString(values: Array<IntArray>): String {
        if (values.size == 0) {
            return ""
        }
        val result = StringBuilder(toString(values[0]))
        for (i in 1 until values.size) {
            result.append("; ").append(toString(values[i]))
        }
        return result.toString()
    }

    fun parseIntArray2D(string: String): Array<IntArray?> {
        val values = string.split(";".toRegex()).toTypedArray()
        val arrays: MutableList<IntArray> = ArrayList()
        for (value in values) {
            arrays.add(parseIntArray(value.trim { it <= ' ' }))
        }
        val result = arrayOfNulls<IntArray>(arrays.size)
        for (i in result.indices) {
            result[i] = arrays[i]
        }
        return result
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private fun initComponents() {
        var gridBagConstraints: GridBagConstraints
        jPanel1 = JPanel()
        jScrollPane1 = JScrollPane()
        propertyTable = JTable()
        okButton = JButton()
        applyButton = JButton()
        classComboBox = JComboBox<Any>()
        resetButton = JButton()
        spacingPanel = JPanel()
        contentPane.layout = GridBagLayout()
        defaultCloseOperation = DO_NOTHING_ON_CLOSE
        title = "Rules"
        isModal = true
        addWindowListener(object : WindowAdapter() {
            override fun windowClosing(evt: WindowEvent) {
                formWindowClosing(evt)
            }
        })
        jScrollPane1!!.preferredSize = Dimension(250, 300)
        propertyTable!!.model = object : DefaultTableModel(
            arrayOf(), arrayOf(
                "Property", "Value"
            )
        ) {
            var types = arrayOf<Class<*>>(
                String::class.java, String::class.java
            )
            var canEdit = booleanArrayOf(
                false, true
            )

            override fun getColumnClass(columnIndex: Int): Class<*> {
                return types[columnIndex]
            }

            override fun isCellEditable(rowIndex: Int, columnIndex: Int): Boolean {
                return canEdit[columnIndex]
            }
        }
        jScrollPane1!!.setViewportView(propertyTable)
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 1
        gridBagConstraints.gridwidth = GridBagConstraints.REMAINDER
        gridBagConstraints.fill = GridBagConstraints.BOTH
        gridBagConstraints.weightx = 1.0
        gridBagConstraints.weighty = 1.0
        contentPane.add(jScrollPane1, gridBagConstraints)
        okButton!!.text = "Close"
        okButton!!.addActionListener { evt -> okButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 1
        gridBagConstraints.gridy = 2
        gridBagConstraints.anchor = GridBagConstraints.EAST
        gridBagConstraints.insets = Insets(4, 4, 4, 4)
        contentPane.add(okButton, gridBagConstraints)
        applyButton!!.text = "Check"
        applyButton!!.addActionListener { evt -> applyButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 2
        gridBagConstraints.gridy = 2
        gridBagConstraints.anchor = GridBagConstraints.EAST
        gridBagConstraints.insets = Insets(4, 4, 4, 4)
        contentPane.add(applyButton, gridBagConstraints)
        classComboBox!!.setMinimumSize(Dimension(196, 22))
        classComboBox!!.setPreferredSize(Dimension(196, 22))
        classComboBox!!.addItemListener(ItemListener { evt -> classComboBoxItemStateChanged(evt) })
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 0
        gridBagConstraints.gridwidth = GridBagConstraints.REMAINDER
        gridBagConstraints.anchor = GridBagConstraints.WEST
        gridBagConstraints.weightx = 1.0
        gridBagConstraints.insets = Insets(4, 4, 4, 4)
        contentPane.add(classComboBox, gridBagConstraints)
        resetButton!!.text = "Reset"
        resetButton!!.addActionListener { evt -> resetButtonActionPerformed(evt) }
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 3
        gridBagConstraints.gridy = 2
        gridBagConstraints.anchor = GridBagConstraints.WEST
        gridBagConstraints.insets = Insets(4, 4, 4, 4)
        contentPane.add(resetButton, gridBagConstraints)
        gridBagConstraints = GridBagConstraints()
        gridBagConstraints.gridx = 0
        gridBagConstraints.gridy = 2
        gridBagConstraints.weightx = 1.0
        contentPane.add(spacingPanel, gridBagConstraints)
        pack()
    }

    // </editor-fold>//GEN-END:initComponents
    private fun formWindowClosing(evt: WindowEvent) { //GEN-FIRST:event_formWindowClosing
        save()
        dispose()
    } //GEN-LAST:event_formWindowClosing

    private fun resetButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_resetButtonActionPerformed
        try {
            currentObject = currentObject.javaClass.newInstance()
            updatePropertyTable()
        } catch (e: InstantiationException) {
        } catch (e: IllegalAccessException) {
        }
    } //GEN-LAST:event_resetButtonActionPerformed

    private fun classComboBoxItemStateChanged(evt: ItemEvent) { //GEN-FIRST:event_classComboBoxItemStateChanged
        if (comboBoxReady) {
            val selected = classComboBox!!.selectedItem
            if (selected.javaClass != currentObject.javaClass) {
                currentObject = selected
                updatePropertyTable()
            }
        }
    } //GEN-LAST:event_classComboBoxItemStateChanged

    private fun applyButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_applyButtonActionPerformed
        save()
        updatePropertyTable()
    } //GEN-LAST:event_applyButtonActionPerformed

    private fun okButtonActionPerformed(evt: ActionEvent) { //GEN-FIRST:event_okButtonActionPerformed
        save()
        dispose()
    } //GEN-LAST:event_okButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private var applyButton: JButton? = null
    private var classComboBox: JComboBox<Any>? = null
    private var jPanel1: JPanel? = null
    private var jScrollPane1: JScrollPane? = null
    private var okButton: JButton? = null
    private var propertyTable: JTable? = null
    private var resetButton: JButton? = null
    private var spacingPanel: JPanel? = null // End of variables declaration//GEN-END:variables

    companion object {
        @JvmStatic
        fun showDialog(
            parent: Frame, initialObject: Any,
            availableClasses: Iterable<Class<*>>?
        ): Any {
            val dialog = CustomizerDialog(parent, initialObject, availableClasses)
            dialog.isVisible = true
            return dialog.currentObject
        }

        @JvmStatic
        fun showDialog(parent: Frame, modifiableObject: Any, editable: Boolean) {
            val dialog = CustomizerDialog(parent, modifiableObject, editable)
            dialog.isVisible = true
        }
    }

    /**
     * Creates new form CustomizerDialog
     */
    init {
        initComponents()
        if (availableClasses != null) {
            availableObjects = ArrayList()
            for (availableClass in availableClasses) {
                try {
                    availableObjects!!.add(availableClass.newInstance())
                } catch (e: InstantiationException) {
                } catch (e: IllegalAccessException) {
                }
            }
        }
        currentObject = initialObject
        comboBoxReady = false
        propertyTypes = ArrayList()
        propertyTable!!.columnModel.getColumn(0).minWidth = 128
        updateClassComboBox()
        updatePropertyTable()
        WindowCenteringUtility.center(this)
    }
}