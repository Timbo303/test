package app.template.patches.shared

import app.morphe.patcher.patch.Compatibility

val COMPATIBILITY_ADTH_TV = Compatibility(
    name = "ADTH TV",
    packageName = "com.adth.tv_viewer",
    versions = setOf("YOUR_APK_VERSION_NAME"), // Or leave empty only if testing via CLI
)
