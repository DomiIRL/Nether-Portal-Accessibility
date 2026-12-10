plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    val loader = current.project.substringAfterLast('-')

    properties {
        tags(current.version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    replacements {
        // The method that closes screens in a portal changed its name twice. Exactly one spec is active per node and
        // maps every spelling to that node's; the other arm matches nothing.
        val portalMethods = "\\bhandle(?:NetherPortalClient|ConfusionTransitionEffect|PortalTransitionEffect)\\b"
        val never = "(?!)"
        regex(current.parsed < "1.21") { replace(portalMethods, "handleNetherPortalClient", never, "unused") }
        regex(current.parsed >= "1.21" && current.parsed < "1.21.5") { replace(portalMethods, "handleConfusionTransitionEffect", never, "unused") }
        regex(current.parsed >= "1.21.5") { replace(portalMethods, "handlePortalTransitionEffect", never, "unused") }
    }
}
