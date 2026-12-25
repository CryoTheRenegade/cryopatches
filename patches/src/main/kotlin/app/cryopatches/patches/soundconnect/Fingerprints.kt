package app.cryopatches.patches.soundconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Parses the service spec JSON that lists every Quick Access service. Both the spec downloaded
 * from Sony and the locally cached copy go through this method.
 */
internal object ParseServiceSpecFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("appSpecList"),
        string("pkgName"),
        string("externalAppLaunchParam"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) }
)

/**
 * Hard coded uses of the YouTube Music package: the installed check, the app launch
 * and the Bluetooth permission request.
 */
internal object MusicPackageFingerprint : Fingerprint(
    filters = listOf(string(MUSIC_PACKAGE_NAME))
)
