package patches.adthtv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

private const val PACKAGE = "com.adth.tv_viewer"

internal val COMPAT = Compatibility(
    name = "ADTH TV",
    packageName = PACKAGE,
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x1E88E5,
    formFactor = FormFactor.TV,
    targets = listOf(
        AppTarget(version = "1.0.21"), // Or use version = null with Expert mode enabled
    ),
)
