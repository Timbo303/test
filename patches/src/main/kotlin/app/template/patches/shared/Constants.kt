package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_ADTH_TV = Compatibility(
    name = "ADTH TV",
    packageName = "com.adth.tv_viewer",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1E88E5,
    formFactor = FormFactor.TV,
    targets = listOf(
        AppTarget(version = "null"), // Or use version = null with Expert mode enabled
    ),
)
