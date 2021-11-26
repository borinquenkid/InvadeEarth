/*
 * IncludedResources.java
 *
 * Created on August 5, 2005, 1:31 PM
 *
 */
package org2.invade.model

import org2.invade.agents.*
import org2.invade.rules.*
import java.util.ArrayList

object IncludedResources {
    @JvmField
    val RULES: MutableList<Class<*>> = ArrayList()
    @JvmField
    val AGENTS: MutableList<Class<*>> = ArrayList()
    @JvmField
    val MAP_NAMES = arrayOf(
        "Invade Earth A.D. 2210",
        "Amoeba Invasion",
        "Mars",
        "Classic",
        "Secret Mission",
        "Pantheon (Beta)"
    )
    @JvmField
    val MAPS = arrayOf(
        "maps/world.xml",
        "maps/amoebaInvasion.xml",
        "maps/mars.xml",
        "maps/worldClassic.xml",
        "maps/worldSecretMission.xml",
        "maps/godstorm.xml"
    )
    @JvmField
    val MAP_IMAGES = arrayOf(
        "(No image)",
        "world.jpg",
        "worldClassic.jpg",
        "mars.jpg",
        "godstorm.jpg"
    )

    init {
        RULES.add(DefaultRules::class.java)
        RULES.add(ClassicRules::class.java)
        RULES.add(SecretMissionRules::class.java)
        RULES.add(AmoebaRules::class.java)
        RULES.add(GodstormRules::class.java)
    }

    init {
        AGENTS.add(LazyRandomAgent::class.java)
        AGENTS.add(RandomAgent::class.java)
        AGENTS.add(AlphaAgent::class.java)
        AGENTS.add(BetaAgent::class.java)
        AGENTS.add(VigilanteAgent::class.java)
    }
}