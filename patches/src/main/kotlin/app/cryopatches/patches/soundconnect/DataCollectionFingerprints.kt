package app.cryopatches.patches.soundconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val PRIVACY_CENTER_REPOSITORY_CLASS =
    "Lcom/sony/songpal/mdr/kmp/feature/privacycenter/PrivacyCenterRepository;"
private const val AD_REQUEST_MODE_CLASS = "Lcom/sony/songpal/adsdkfunctions/common/AdRequestMode;"

/**
 * Creates the Sony usage and personal data loggers. Every event needs one of these loggers to be sent.
 */
internal object StartTrackingFingerprint : Fingerprint(
    name = "startTracking",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("getSelectedIsoCountryCode(...)"))
)

/**
 * Opts in or out of the Sony loggers, Firebase Analytics, Remote Config and Crashlytics.
 */
internal object EnableLogFingerprint : Fingerprint(
    definingClass = "Ljp/co/sony/vim/framework/core/analytic/AnalyticsWrapper;",
    name = "enableLog",
    parameters = listOf("Z")
)

internal object EnablePersonalDataLogFingerprint : Fingerprint(
    definingClass = "Ljp/co/sony/vim/framework/core/analytic/AnalyticsWrapper;",
    name = "enablePersonalDataLog",
    parameters = listOf("Z")
)

/**
 * Creates the request for the "Information to users" ads and hands it to the ad controller.
 */
internal object CreateAdRequestFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(AD_REQUEST_MODE_CLASS, "L", "Landroid/content/Context;", "Ljava/util/List;", "I"),
    filters = listOf(string("Illegal state opting manager."))
)

/**
 * Runs on the main thread, and starts [CreateAdRequestFingerprint] on a background thread.
 */
internal object StartAdRequestFingerprint : Fingerprint(
    classFingerprint = CreateAdRequestFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", AD_REQUEST_MODE_CLASS, "L", "I")
)

/**
 * Registers, updates and unregisters the push token, along with the device and advertising id.
 */
internal object PushDeviceRegisterFingerprint : Fingerprint(
    definingClass = "Lcom/sony/prc/sdk/push/PushDeviceRegister;",
    returnType = "V",
    parameters = listOf("Lcom/sony/prc/sdk/push/PushDeviceRegister$")
)

/**
 * Asks Sony if the user must consent to the privacy policy, using the logger, account and advertising id.
 */
internal object ResolvePrivacyConsentFingerprint : Fingerprint(
    definingClass = "Lcom/sony/songpal/mdr/feature/privacycenter/PrivacyCenterAccessHelper;",
    returnType = "V",
    filters = listOf(
        string("countryCode"),
        string("onReconsent"),
        string("onNoReconsent"),
        string("onError"),
    )
)

/**
 * The two checks that show the privacy consent screen when the app is opened.
 */
internal object LaunchPrivacyConsentFingerprint : Fingerprint(
    definingClass = "Lcom/sony/songpal/mdr/vim/activity/MdrMainActivity;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = PRIVACY_CENTER_REPOSITORY_CLASS))
)

/**
 * Adds the "Listening History" card to the Discover tab, with activity turned on and turned off.
 */
internal object ListeningHistoryCardFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            returnType = "Lcom/sony/songpal/mdr/j2objc/application/discover/listeninghistory/card/",
            parameters = listOf()
        )
    )
)

/**
 * Adds the items of the "About this app" screen.
 */
internal object AboutThisAppItemsFingerprint : Fingerprint(
    definingClass = "Ljp/co/sony/vim/framework/ui/appsettings/aboutthisapp/AboutThisAppPresenter;",
    filters = listOf(
        methodCall(name = "createPushNotification"),
        methodCall(name = "createPrivacyCenter"),
    )
)
