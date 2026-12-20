plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.1-neoforge" /* [SC] DO NOT EDIT */

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Makes version- and loader-specific properties apply from `stonecutter.properties.toml`.
    properties {
        tags(version, loader)
    }

    // Adds loader constants for Stonecutter comments, such as `//? if fabric {`.
    constants {
        match(loader, "fabric", "neoforge")
    }
}
