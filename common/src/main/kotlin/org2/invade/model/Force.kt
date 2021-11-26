/*
 * Force.java
 *
 * Created on June 24, 2005, 10:32 AM
 *
 */
package org2.invade.model


import java.util.ArrayList

open class Force : Cloneable {
    private var regularUnits = 0
    open val specialUnits: MutableList<SpecialUnit> = ArrayList()
    fun clear() {
        regularUnits = 0
        specialUnits.clear()
    }

    open fun getRegularUnits(): Int {
        return regularUnits
    }

    open fun setRegularUnits(regularUnits: Int) {
        this.regularUnits = regularUnits
    }

    open fun addRegularUnits(regularUnits: Int) {
        this.regularUnits += regularUnits
    }

    val isEmpty: Boolean
        get() = regularUnits <= 0 && specialUnits.isEmpty()

    open fun add(addend: Force) {
        regularUnits += addend.regularUnits
        specialUnits.addAll(addend.specialUnits)
    }

    open fun subtract(subtrahend: Force) {
        regularUnits -= subtrahend.regularUnits
        for (special in subtrahend.specialUnits) {
            specialUnits.remove(special)
        }
    }

    val mobileForce: Force
        get() {
            val result = Force()
            result.regularUnits = regularUnits
            for (special in specialUnits) {
                if (special.isMobile && !special.isNeutral) {
                    result.specialUnits.add(special)
                }
            }
            return result
        }
    val mobileIndependentForce: Force
        get() {
            val result = Force()
            result.regularUnits = regularUnits
            for (special in specialUnits) {
                if (special.isMobile && !special.isNeutral && special.isIndependentUnit) {
                    result.specialUnits.add(special)
                }
            }
            return result
        }
    val mobileIndependentSize: Int
        get() {
            var result = regularUnits
            for (special in specialUnits) {
                if (special.isMobile && special.isIndependentUnit && !special.isNeutral) {
                    result++
                }
            }
            return result
        }
    val size: Int
        get() = regularUnits + specialUnits.size

    fun getDefaultAttack(rules: Rules): Force {
        val result = Force()
        for (special in specialUnits) {
            if (special.isMobile) {
                result.specialUnits.add(special)
            }
        }
        if (regularUnits < 1 && result.specialUnits.size > 0) {
            result.specialUnits.removeAt(0)
            return result
        }
        result.regularUnits += Math.min(
            Math.max(0, rules.maxAttackDice - result.mobileIndependentSize),
            Math.max(0, regularUnits - 1)
        )
        return result
    }

    fun getDefaultDefense(rules: Rules): Force {
        val result = Force()
        result.specialUnits.addAll(specialUnits)
        result.regularUnits += Math.min(Math.max(0, rules.maxDefenseDice - result.mobileIndependentSize), regularUnits)
        return result
    }

    fun getDefaultDestroyed(number: Int): Force {
        val result = Force()
        result.regularUnits += Math.min(number, regularUnits)
        for (special in specialUnits) {
            if (result.mobileIndependentSize >= number) {
                break
            }
            if (special.isMobile && special.isIndependentUnit) {
                result.specialUnits.add(special)
            }
        }
        return result
    }

    val defaultFreeMove: Force
        get() {
            val maxUnits = mobileIndependentSize - 1
            val result = Force()
            for (special in specialUnits) {
                if (special.isMobile) {
                    result.specialUnits.add(special)
                    if (result.specialUnits.size >= maxUnits) {
                        return result
                    }
                }
            }
            result.regularUnits += Math.min(maxUnits - result.mobileIndependentSize, Math.max(regularUnits - 1, 0))
            return result
        }

    fun getDefaultPlace(number: Int): Force {
        val result = Force()
        result.regularUnits += Math.min(number, regularUnits)
        for (special in specialUnits) {
            if (result.size >= number) {
                break
            }
            result.specialUnits.add(special)
        }
        return result
    }

    val oneUnit: Force
        get() {
            val result = Force()
            if (specialUnits.isEmpty()) {
                result.addRegularUnits(1)
            } else {
                result.specialUnits.add(specialUnits[0])
            }
            return result
        }
    val oneMobileIndependentUnit: Force
        get() {
            val result = Force()
            if (specialUnits.isEmpty()) {
                result.addRegularUnits(1)
            } else {
                for (unit in specialUnits) {
                    if (unit.isMobile && unit.isIndependentUnit) {
                        result.specialUnits.add(unit)
                        break
                    }
                }
            }
            return result
        }

    public override fun clone(): Any {
        val result = Force()
        result.setRegularUnits(getRegularUnits())
        result.specialUnits.addAll(specialUnits)
        return result
    }

    override fun toString(): String {
        return "(" + getRegularUnits() + ", " + specialUnits + ")"
    }
}