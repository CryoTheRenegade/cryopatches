package app.cryopatches.patches.soundconnect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val MUSIC_PACKAGE_NAME = "com.google.android.apps.youtube.music"

// shortcut: Morphe's default package name only, add a patch option if a custom "Clone app" name must work.
private const val MORPHE_MUSIC_PACKAGE_NAME = "app.morphe.android.apps.youtube.music"

@Suppress("unused")
val morpheMusicQuickAccessPatch = patch(
    name = "Morphe YouTube Music Quick Access",
    description = "Makes Quick Access and Scene-based Listening use YouTube Music patched with Morphe " +
            "instead of the original YouTube Music app.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Sony | Sound Connect",
            packageName = "com.sony.songpal.mdr",
            apkFileType = ApkFileType.APKM,
            targets = listOf(
                AppTarget(version = null, isExperimental = true),
                AppTarget(version = "13.3.0", minSdk = 30),
                AppTarget(version = "12.4.2", minSdk = 29),
            )
        )
    )

    execute {
        // The Quick Access package name comes from Sony's server, so it can only be replaced at runtime.
        // The leading quote limits this to JSON values that start with the package name, including the
        // nested and escaped externalAppLaunchParam, and leaves the store download link unchanged.
        ParseServiceSpecFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                const-string v1, "\"$MUSIC_PACKAGE_NAME"
                const-string v2, "\"$MORPHE_MUSIC_PACKAGE_NAME"
                invoke-virtual { v0, v1, v2 }, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
                move-result-object v0
                move-object/from16 p0, v0
            """
        )

        MusicPackageFingerprint.matchAll().forEach { match ->
            val index = match.instructionMatches.first().index
            val register = match.method.getInstruction<OneRegisterInstruction>(index).registerA

            match.method.replaceInstruction(index, "const-string v$register, \"$MORPHE_MUSIC_PACKAGE_NAME\"")
        }
    }
}
