package app.template.patches.shared

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_ADTH_TV = Compatibility(
    name = "ADTH TV",
    packageName = "com.adth.tv_viewer",
    appIconColor = 0x1E88E5,
    formFactor = FormFactor.TV,
    targets = emptyList(), // Empty list matches any version of the ADTH TV APK
)
