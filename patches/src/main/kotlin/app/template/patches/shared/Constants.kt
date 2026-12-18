package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_ADTH_TV = Compatibility(
    name = "ADTH TV",
    packageName = "com.adth.tv_viewer",
    description = "ADTH NextGen TV Launcher",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF000000.toInt(),
    signatures = emptySet(),
    targets = setOf(
        AppTarget(version = null), // Matches any version of the ADTH TV APK
    ),
    formFactor = FormFactor.TV,
    isLegacy = false,
)
