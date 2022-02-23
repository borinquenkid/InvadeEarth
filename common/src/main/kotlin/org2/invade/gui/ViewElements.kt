package org2.invade.gui

import org.invade.*
import org2.invade.model.SpecialMove
import java.awt.GridBagLayout
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import javax.swing.*

class ShowWarningsItem() : JCheckBoxMenuItem() {
    init {
        this.isSelected = GameThread.isShowWarnings()
        this.text = "Show Warnings (Debug)"
        this.addActionListener { evt ->
            GameThread.setShowWarnings(this.isSelected)
        }
    }
}

class SkipAcknowledgeInvasionEnemyItem() : JCheckBoxMenuItem() {
    init {
        this.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F9, InputEvent.CTRL_MASK)
        this.isSelected = true
        this.text = "Skip Invasion Acknowledgement (Opponents)"
    }
}
class SkipAcknowledgeInvasionSelfItem() : JCheckBoxMenuItem() {
    init {
        this.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F8, InputEvent.CTRL_MASK)
        this.text = "Skip Invasion Acknowledgement (Self)"
    }
}
class SkipDiceItem() : JCheckBoxMenuItem() {
    init {
        this.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F7, InputEvent.CTRL_MASK)
        this.text = "Skip Dice"
    }
}

class SkipEndConfirmationItem(): JCheckBoxMenuItem() {
    init {
        this.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F10, InputEvent.CTRL_MASK)
        this.text = "Skip Confirmation"
    }
}

class SoundsItem() : JCheckBoxMenuItem() {
    init {
        this.isSelected = true
        this.text = "Play Sounds"
        this.addActionListener {
            SoundDriver.setSoundEnabled(this.isSelected)
        }
    }
}

class UseDefaultAttackItem : JCheckBoxMenuItem() {
    init {
        this.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F5, InputEvent.CTRL_MASK)
        this.text = "Use Default Attack Force"
    }
}

class UseDefaultBattleLossesItem(invadeEarth: InvadeEarth) : JCheckBoxMenuItem() {
    init {
        accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F11, InputEvent.CTRL_MASK)
        isSelected = true
        text = "Use Default Battle Losses"
    }
}

class UseDefaultDefenseItem(invadeEarth: InvadeEarth) : JCheckBoxMenuItem() {
    init {
        isSelected = true
        accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F6, InputEvent.CTRL_MASK)
        text = "Use Default Defense Force"
    }
}

class ViewActiveCardsButton(invadeEarth: InvadeEarth) : JButton() {
    init {
        text = "Active"
        addActionListener { evt ->
            ActiveCardDisplay(invadeEarth, invadeEarth.board, invadeEarth.mapCanvas).isVisible = true
        }
    }
}

class ViewCardButton(invadeEarth: InvadeEarth) : JButton() {
    init {
        text = "View"
        addActionListener {
            invadeEarth.board?.let { board ->
                if (invadeEarth.playerCardsComboBox.selectedItem == board.currentPlayer) {
                    invadeEarth.cardsList.selectedValue?.let {
                        (it as Card).displayCard(invadeEarth, invadeEarth.mapCanvas)
                    }
                }
            }
        }
    }
}

class ViewResultsButton(invadeEarth: InvadeEarth) : JButton() {
    init {
        text = "View Results"
        addActionListener {
            GameOverDialog(invadeEarth, invadeEarth.board).isVisible = true
        }
    }
}

class YearLabel : JLabel() {
    init {
        text = "Year"
    }
}

class YesNoPanel : JPanel() {
    init {
        layout = GridBagLayout()
        name = "yesNoPanel"
    }
}

class YesButton(invadeEarth: InvadeEarth) : JButton() {
    init {
        text = "Yes"
        addActionListener { evt -> invadeEarth.put(SpecialMove.YES) }
    }
}

class WaitingPanel : JPanel() {
    init {
        name = "waitingPanel"
    }
}

class WaitingLabel : JLabel() {
    init {
        text = "Waiting for move . . ."
        alignmentX = 0.5f
    }
}