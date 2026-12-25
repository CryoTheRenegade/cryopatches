package app.cryopatches.patches.soundconnect

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * For patches that rely on code that does not exist or is too different in 12.4.2.
 */
internal val COMPATIBILITY_SOUND_CONNECT_13 = Compatibility(
    name = "Sony | Sound Connect",
    packageName = "com.sony.songpal.mdr",
    apkFileType = ApkFileType.APKM,
    targets = listOf(
        AppTarget(version = null, isExperimental = true),
        AppTarget(version = "13.3.0", minSdk = 30),
    )
)
