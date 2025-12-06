plugins {
    id("net.neoforged.moddev") version "2.0.121"
    id("net.octyl.level-headered") version "0.1.1"
}

levelHeadered {
    headerTemplate(file("HEADER.txt"))
}

val minecraftVersionValue = "1.21.1"
val nextMajorMinecraftVersion: String = minecraftVersionValue.split('.').let { (useless, major) ->
    "$useless.${major.toInt() + 1}"
}
val modId = "dracony_fix"

neoForge {
    version = "21.1.213"

    parchment {
        minecraftVersion = minecraftVersionValue
        mappingsVersion = "2024.11.17"
    }

    validateAccessTransformers = true

    runs {
        register("client") {
            client()
        }
        register("data") {
            data()
        }
        register("server") {
            server()
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
        }
    }
}


tasks.processResources {
    val props = mapOf(
        "modVersion" to project.version,
        "modId" to modId,
        "minecraftVersion" to minecraftVersionValue,
        "nextMajorMinecraftVersion" to nextMajorMinecraftVersion,
        "neoVersion" to neoForge.version,
    )
    inputs.properties(props)
    expand(props)
}
