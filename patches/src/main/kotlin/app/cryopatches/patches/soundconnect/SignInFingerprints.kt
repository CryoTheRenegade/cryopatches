package app.cryopatches.patches.soundconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val BACKUP_PACKAGE = "Lcom/sony/songpal/mdr/j2objc/application/settingstakeover/"
private const val BACKUP_CONTROLLER_CLASS = "${BACKUP_PACKAGE}StoController;"
private const val AUTO_SYNC_TYPE_CLASS =
    "${BACKUP_PACKAGE}StoController\$SignInAndRecommendAutoSyncType;"
private const val APPLICATION_CLASS = "Lcom/sony/songpal/mdr/vim/MdrApplication;"

/**
 * The sign-in callbacks for a successful sign-in, which continue by recommending the cloud backup.
 */
internal object SignInSuccessFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = BACKUP_CONTROLLER_CLASS, parameters = listOf(AUTO_SYNC_TYPE_CLASS, "L"))),
    custom = { _, classDef -> classDef.interfaces.size == 1 }
)

internal fun signInCallbackType() =
    SignInSuccessFingerprint.matchAll().map { it.originalClassDef.interfaces.single() }.distinct().single()

/**
 * Starts the sign-in.
 */
internal object SignInFingerprint : Fingerprint(
    returnType = "V",
    parameters = { listOf(signInCallbackType()) },
    custom = { method, _ -> method.name != "<init>" && method.implementation != null }
)

internal object IsSignedInFingerprint : Fingerprint(
    classFingerprint = SignInFingerprint,
    name = "isSignedIn",
    returnType = "Z",
    parameters = listOf()
)

/**
 * If the Discover tab shows the user activity, or an introduction to turn it on.
 */
internal object DiscoverIsSignedInFingerprint : Fingerprint(
    name = "isSignedIn",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = APPLICATION_CLASS, returnType = "Z", parameters = listOf()))
)

/**
 * Shows the cloud backup recommendation.
 */
internal object RecommendBackupFingerprint : Fingerprint(
    definingClass = BACKUP_CONTROLLER_CLASS,
    returnType = "V",
    parameters = listOf(AUTO_SYNC_TYPE_CLASS, "L")
)

/**
 * The user declined the cloud backup recommendation.
 */
internal object RecommendBackupDeclinedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(fieldAccess(name = "ACCOUNT_SETTINGS_RECOMMEND_AUTO_SYNC_CANCEL", opcode = Opcode.SGET_OBJECT))
)

/**
 * Shows the sign-in screen after the first device is added, unless the user is signed in.
 */
internal object FirstRunSignInFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("startStepByStepWithAccountRegistration() fromDeviceRegistration: "),
        methodCall(definingClass = BACKUP_CONTROLLER_CLASS, returnType = "Z", parameters = listOf()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    )
)

/**
 * Asks to sign in before Adaptive Sound Control is turned on, unless the user is signed in.
 */
internal object AdaptiveSoundControlSignInFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = BACKUP_CONTROLLER_CLASS, returnType = "Z", parameters = listOf()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(name = "ASC_CONFIRMATION_SIGN_IN", opcode = Opcode.SGET_OBJECT),
    )
)

internal object SignInAndStartLabelFingerprint : Fingerprint(
    filters = listOf(resourceLiteral(ResourceType.STRING, "Actvty_InitialSetup_TurnOn_With_Signin"))
)

/**
 * Creates the "Account" menu item.
 */
internal object AccountMenuItemFingerprint : Fingerprint(
    parameters = listOf(),
    returnType = "Lcom/sony/songpal/mdr/j2objc/platform/menu/",
    filters = listOf(resourceLiteral(ResourceType.STRING, "Account_Title"))
)

/**
 * Creates the "Backup and restore settings and data" menu item.
 */
internal object BackupMenuItemFingerprint : Fingerprint(
    classFingerprint = AccountMenuItemFingerprint,
    parameters = listOf(),
    filters = listOf(resourceLiteral(ResourceType.STRING, "SettingsTakeOver_List_Title"))
)

/**
 * Creates the "About this app" menu item.
 */
internal object AboutMenuItemFingerprint : Fingerprint(
    classFingerprint = AccountMenuItemFingerprint,
    parameters = listOf(),
    filters = listOf(resourceLiteral(ResourceType.STRING, "STRING_REMOTE_TEXT_ABOUT_APP"))
)

/**
 * Uses of a menu item created by [menuItem], which are calls to the abstract menu class.
 * Only call this while patching.
 */
internal fun menuItemUses(menuItem: Fingerprint, definingClass: String? = null) = Fingerprint(
    definingClass = definingClass,
    filters = listOf(
        methodCall(
            definingClass = menuItem.originalClassDef.superclass!!,
            name = menuItem.originalMethod.name,
            parameters = listOf()
        )
    )
)

/**
 * The tip that recommends the cloud backup.
 */
internal object BackupTipFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(),
    filters = listOf(fieldAccess(name = "STO_RECOMMEND_BACKUP", opcode = Opcode.SGET_OBJECT))
)

internal object AddBackupTipFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(newInstance({ BackupTipFingerprint.originalClassDef }))
)

/**
 * If settings are automatically uploaded to the Sony account.
 */
internal object IsAutoSyncEnabledFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("AUTO_SYNC"))
)

/**
 * Refreshes the token of an account that was signed in before patching.
 */
internal object RefreshTokenFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    returnType = "V",
    filters = listOf(string("Force token refresh skipped: another refresh sequence is already in progress."))
)

/**
 * Asks Sony if the connected model can be registered, to add a tip to register it with an account.
 */
internal object ProductRegistrationFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("Return. Recently checked and URL not exist."))
)
