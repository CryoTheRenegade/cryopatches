package app.cryopatches.patches.soundconnect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val DEFAULT_MENU_CLASS =
    "Ljp/co/sony/vim/framework/platform/android/ui/bottomsheet/BottomSheetMenuHolderFragment;"

@Suppress("unused")
val removeSignInPatch = patch(
    name = "Remove Sony account sign-in",
    description = "Removes signing in to a Sony account, the cloud backup that needs it and product registration. " +
            "Features that ask to sign in are turned on without an account.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SOUND_CONNECT_13)

    execute {
        // region Turn on features that ask to sign in, without signing in.

        val signInSuccess = SignInSuccessFingerprint.matchAll().map { it.originalMethod.name }.distinct().single()
        SignInFingerprint.method.addInstructions(
            0,
            """
                invoke-interface { p1 }, ${signInCallbackType()}->$signInSuccess()V
                return-void
            """
        )

        // After signing in, features only wait for the user to accept or decline the cloud backup.
        val declineBackup = RecommendBackupDeclinedFingerprint.method.instructions.last {
            it.opcode == Opcode.INVOKE_INTERFACE
        }.let { (it as ReferenceInstruction).reference }
        RecommendBackupFingerprint.method.addInstructions(
            0,
            """
                invoke-interface { p2 }, $declineBackup
                return-void
            """
        )

        // Activity is recorded on the device and works without an account, but is only shown if signed in.
        DiscoverIsSignedInFingerprint.method.returnEarly(true)

        // endregion

        // region Skip sign-in screens, dialogs, menu items and tips.

        // The app does not show these if the user is signed in.
        listOf(FirstRunSignInFingerprint, AdaptiveSoundControlSignInFingerprint).forEach {
            val index = it.instructionMatches.first { match ->
                match.instruction.opcode == Opcode.MOVE_RESULT
            }.index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            it.method.addInstructions(index + 1, "const/4 v$register, 0x1")
        }

        // "Sign in and Start" to "Get Started".
        val startLabel = resourceId(ResourceType.STRING, "Actvty_InitialSetup_TurnOn")
        SignInAndStartLabelFingerprint.matchAll().forEach { match ->
            val index = match.instructionMatches.first().index
            val register = match.method.getInstruction<OneRegisterInstruction>(index).registerA
            match.method.replaceInstruction(index, "const v$register, $startLabel")
        }

        // "Account" can be the only item of the default menu.
        // Replace it with "About this app", otherwise the menu button does nothing.
        menuItemUses(AccountMenuItemFingerprint, DEFAULT_MENU_CLASS).let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<FiveRegisterInstruction>(index).registerC
            val aboutItem = AboutMenuItemFingerprint.originalMethod
            val menu = AboutMenuItemFingerprint.originalClassDef.superclass
            it.method.replaceInstruction(
                index,
                "invoke-virtual { v$register }, $menu->${aboutItem.name}()${aboutItem.returnType}"
            )
        }

        listOf(AccountMenuItemFingerprint, BackupMenuItemFingerprint).forEach { menuItem ->
            menuItemUses(menuItem).matchAll(2..2).forEach {
                it.method.removeNextListAdd(it.instructionMatches.first().index)
            }
        }

        AddBackupTipFingerprint.method.returnEarly()
        ProductRegistrationFingerprint.method.returnEarly()

        // endregion

        // region Stop using an account that was signed in before patching.

        IsSignedInFingerprint.method.returnEarly(false)
        IsAutoSyncEnabledFingerprint.method.returnEarly(false)
        RefreshTokenFingerprint.method.returnEarly()

        // endregion
    }
}
