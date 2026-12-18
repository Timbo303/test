package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.compatibility

val COMPATIBILITY_ADTH_TV = compatibility {
    name("ADTH TV")
    packageName("com.adth.tv_viewer")
    description("ADTH NextGen TV Launcher")
    apkFileType(ApkFileType.APK)
    appIconColor(0xFF000000.toInt())
    signatures(emptySet())
    targets(
        listOf(
            AppTarget(version = null),
        )
    )
    formFactor(FormFactor.TV)
}
