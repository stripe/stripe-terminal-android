# CHANGELOG

This document details changes made to the SDK by version. The current status
of each release can be found in the [Support Lifecycle](SUPPORT.md).

## 6.2.0 - 2026-12-11

### Core

#### New
- Added support for specifying line items in `AmountDetailsParameters` when creating a PaymentIntent.
  Read line items from `PaymentIntent.amountDetails.lineItems` in the response from `createPaymentIntent` or `retrievePaymentIntent`.
- Added simulated reader support for surcharge consent on Stripe Reader S700, WisePOS E, and WisePad 3. Set `SimulatorConfiguration.simulatedSurchargeConsentResult` to simulate the cardholder accepting, declining, or timing out. See [simulated readers](https://docs.stripe.com/terminal/references/testing?terminal-sdk-platform=android#simulated-reader).
- Preview: Alipay+ support is now available in private preview.
- Private preview: Added support for specifying money services details when creating a PaymentIntent, including
  account funding and debt repayment transaction types, sender details, and beneficiary details.
  * To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).
- Private preview: Added support for `Terminal.confirmRefund(ConfirmRefundParameters, RefundCallback)` in Apps on
  Devices. This creates a Refund for a PaymentIntent without collecting a payment method and is subject to change.
  - To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).
- `InternetReaderListener` now extends `ReaderListenable`. On smart readers, `onReportReaderEvent` reports
  `ReaderEvent.CARD_INSERTED` and `ReaderEvent.CARD_REMOVED`. This requires reader software version `2.48` or later.
  Events report changes to the card slot during a connection: an empty card slot at connect reports nothing, and the
  SDK re-establishing its connection to the reader reports only a change made in the meantime.

#### Updates
- When the Stripe API returns an error without a message, `TerminalException.errorMessage` now includes the HTTP
  status code and the request ID instead of being empty. The error code and `apiError` are unchanged.
- Errors that a smart reader reports while collecting surcharge consent, such as `CARD_REMOVED`, now keep the
  reader's error code instead of returning `UNEXPECTED_SDK_ERROR`, matching mobile readers.

#### Fixes
- Fixed an issue where `cancelSetupIntent` failed with `STRIPE_API_RESPONSE_DECODING_ERROR` if the SetupIntent had a previous setup attempt (for example, after a declined `confirmSetupIntent`), even though the SetupIntent was canceled.
- Fixed an issue where smart readers returned `CANCELED` instead of `CARD_READ_TIMED_OUT` when surcharge consent timed out.

### Tap to Pay

#### Updates
- Simulated Tap to Pay shows `surchargeNotice` on the collect screen and the surcharge consent screen on confirm.
- The surcharge consent screen now slides up from the bottom when it appears and slides down when it closes.

#### Fixes
- Fixed an issue where canceling [`confirmPaymentIntent`](https://stripe.dev/stripe-terminal-android/core/com.stripe.stripeterminal/-terminal/confirm-payment-intent.html) while surcharge consent was displayed left the consent screen open. Canceling now dismisses the consent screen.

## 6.1.0 - 2026-12-01

### Core

#### Fixes
- Fixes a bug causing WisePad 3 readers to crash if `collectPaymentMethod` is called with a card
  inserted from the previous transaction when tipping is enabled.

## 6.0.0 - 2026-10-07

### Core

#### New
- Private preview: Added `ConfirmRefundParameters` and `RefundReason` for creating Refunds without collecting a payment
  method. This feature is subject to change.
- Private preview: Added `Refund.nextAction`, including typed display and email details for Refunds that require
  additional action. This feature is subject to change.
- Private preview: Added `Terminal.confirmRefund(ConfirmRefundParameters, RefundCallback)` for mobile readers, Tap to
  Pay, and Internet readers. This creates a Refund for a PaymentIntent without collecting a payment method and is
  subject to change.
- Mobile readers: Added `ReaderPaymentInteractionListener`, a new interface for handling payment flow interactions that require UI from your app, such as displaying a QR code or selecting a payment method. Pass it during reader connection alongside `MobileReaderListener` when connecting to your mobile reader.
  - **Breaking:** `onQrCodeDisplayRequired` and `onPaymentMethodSelectionRequired` have been removed from `MobileReaderListener`. Implement `ReaderPaymentInteractionListener`, pass it during reader connection, and handle `onInteractionRequired` by inspecting the concrete `PaymentInteraction` type and invoking its callback.
- Added `TerminalErrorCode.CANCELED_BY_READER`, returned when a payment flow is canceled on the reader, including
  through its touchscreen or a physical cancel button. Programmatic cancellations initiated through the SDK continue
  to return `TerminalErrorCode.CANCELED`.
- Added `paymentMethodDetails.card.authorizationCode` field for MOTO transactions.
  - _Note for smart reader integrations, this feature requires reader software version `2.45` or later to be installed on your smart reader._

#### Updates
- **Breaking:** `Refund.id` is now nullable. Check for a value before using it.
- **Breaking:** Renamed `RefundParameters` to `ProcessRefundParameters`, including its `ByChargeId` and
  `ByPaymentIntentId` builders. `processRefund` behavior is unchanged.
- **Breaking:** Removed `PaymentIntent.getCharges()`. Use `PaymentIntent.latestCharge` for the expanded most recent Charge and `PaymentIntent.latestChargeId` for its ID.
- **Breaking:** Removed `PaymentIntent.invoice`. Retrieve the PaymentIntent's invoice relationship through the Stripe API from your server.
- **Breaking:** Renamed `SetupIntentPaymentMethodDetails` to `SetupAttemptPaymentMethodDetails` and
  `SetupIntentCardPresentDetails` to `SetupAttemptCardPresentDetails` to reflect that these models describe a
  `SetupAttempt`. `SetupAttempt.paymentMethodDetails` now returns `SetupAttemptPaymentMethodDetails`, whose `type`
  property is now public.
- **Breaking:** Split the former `CardPresentDetails` model into object-specific card-present models:
  - `PaymentMethod.cardPresentDetails` and `PaymentMethod.interacPresentDetails` now return
    `PaymentMethod.CardPresent`. This model contains reusable payment-method fields, keeps the
    PaymentMethod-only `networks` field, adds `brandProduct`, and makes `expMonth` and `expYear`
    nullable. Charge-only transaction fields are no longer exposed on expanded PaymentMethods.
  - `Charge.paymentMethodDetails.cardPresentDetails` and
    `Charge.paymentMethodDetails.interacPresentDetails` now return `Charge.CardPresent`. This model
    contains the transaction snapshot, including receipt and authorization lifecycle fields, and no
    longer exposes the PaymentMethod-only `networks` field.
  - The top-level `CardPresentDetails` type has been removed. Use `PaymentMethod.CardPresent` or
    `Charge.CardPresent`, depending on the parent object.
- **Breaking:** Exceptions reported in `ReaderSupportResult.NotSupported` will now only be of type `TerminalException`.
- Replaced `TerminalErrorCode.PRINTER_LOW_BATTERY` with the more general `TerminalErrorCode.READER_BATTERY_LOW`, returned when a reader remains connected but cannot complete an operation, such as printing, because its battery is too low.
- `PaymentIntentParameters.Builder` now defaults `captureMethod` to `CaptureMethod.AutomaticAsync` instead of
  `CaptureMethod.Manual`. Integrations that require separate capture, including those using on-receipt tipping,
  incremental authorization, or extended authorization, must explicitly set `CaptureMethod.Manual`.
- Removed deprecated APIs:
  - `Terminal.collectRefundPaymentMethod` and `Terminal.confirmRefund`. Use `Terminal.processRefund` instead.
  - The `Terminal.init` overload without `LocaleConfig`. Pass a `LocaleConfig` when initializing the SDK.
  - The `TapToPayConnectionConfiguration` constructor that accepts a location ID. Pass `TapUseCase.Pay` instead.
  - `SimulatorConfiguration.update` and the obsolete `SimulateReaderUpdate` enum. Set `testReaderUpdate` using `TestReaderUpdate` on `BluetoothConnectionConfiguration` or `UsbConnectionConfiguration` instead.
- Moved `allowRedisplay` into `CollectSetupIntentConfiguration` for `collectSetupIntentPaymentMethod` and `processSetupIntent`.
- SDKs have been updated to depend on [Kotlin 2.3.21](https://github.com/JetBrains/kotlin/releases/tag/v2.3.21).
- SDKs have been updated to require integrations to have a `compileSdkVersion` set to 35 (Android 15) or above.
- Consumer Proguard files have been updated to remove unnecessarily broad keep rules. Fixes [issue 739](https://github.com/stripe/stripe-terminal-android/issues/739) and [issue 748](https://github.com/stripe/stripe-terminal-android/issues/748).

### Tap to Pay

#### New
- [`MODIFY_AUDIO_SETTINGS`](https://developer.android.com/reference/android/Manifest.permission#MODIFY_AUDIO_SETTINGS) permission is now required for Tap to Pay to ensure that the volume is not muted during a payment.
- Added [`TapToPayReaderListener.onUpdateRequirementsAvailable`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.callable/-tap-to-pay-reader-listener/on-update-requirements-available.html), which reports upcoming Tap to Pay on Android update requirements. Each requirement carries the earliest version the device should upgrade to, along with the timestamp at which enforcement begins.

#### Updates
- [`TapToPayUxConfiguration`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-tap-to-pay-ux-configuration/index.html) and its associated data models are no longer Parcelable.
- `TapToPayUxConfiguration.DarkMode` has been renamed to `TapToPayUxConfiguration.Theme`.
- `TapToPayUxConfiguration::colors` has been renamed to `TapToPayUxConfiguration::colorScheme`.
- `TapToPayUxConfiguration::darkMode` has been renamed to `TapToPayUxConfiguration::theme`.
- `TapToPayUxConfiguration.Builder::colors` has been renamed to `TapToPayUxConfiguration.Builder::colorScheme`.
- `TapToPayUxConfiguration.Builder::darkMode` has been renamed to `TapToPayUxConfiguration.Builder::theme`.
- The default `Theme` when using `TapToPayUxConfiguration.Builder` has been updated from `LIGHT` to `SYSTEM`.
- An expired session token resulting in an attestation failure during `Terminal.connectReader` now returns `TerminalErrorCode.SESSION_EXPIRED`, instead of `TerminalErrorCode.STRIPE_API_CONNECTION_ERROR`.

#### Fixes
- Returns an appropriate error code for events that cause payment collection to be canceled. Fixes [issue 750](https://github.com/stripe/stripe-terminal-android/issues/750).

## 5.8.2 - 2026-10-02

### Tap to Pay

#### Fixes

- Fixed an issue that caused payment failures for China UnionPay cards.

## 5.8.1 - 2026-09-14

### Tap to Pay

#### New

- Added China UnionPay payment method support in Hong Kong for Tap to Pay on Android.

## 5.8.0 - 2026-08-17

### Core

#### New
- Added `TerminalErrorCode.PRINTER_LOW_BATTERY` error code. This error is returned when the reader's battery is too low to complete a print operation.
- Added support for reading and setting the buzzer volume on supported readers via `Terminal.getReaderSettings` and `Terminal.setReaderSettings`. Pass `ReaderSettingsParameters.BuzzerVolumeParameters` with a `BuzzerVolumeLevel` of `Low`, `High`, or `Exact(volume)`. The current and maximum volume are reported through `ReaderSettings.readerBuzzerVolume`.

#### Updates
- `ACCESS_COARSE_LOCATION` is now sufficient for the SDK's location reporting. Apps that previously relied on the SDK to declare `ACCESS_FINE_LOCATION` in their merged manifest should add it explicitly if their app requires precise location for other purposes. The SDK will still use GPS when `ACCESS_FINE_LOCATION` is granted, falling back to the network provider otherwise.
- The SDK now declares the Bluetooth permissions required for reader discovery. On Android 12 and later, `BLUETOOTH_SCAN` is declared with `neverForLocation` because the SDK does not derive physical location from Bluetooth scan results. On Android 11 and earlier, `ACCESS_FINE_LOCATION` is declared with `maxSdkVersion="30"` because those Android versions require it for BLE scanning.

  If your app derives physical location from Bluetooth scan results, replace the SDK declarations in your app's manifest and request fine location at runtime:

  ```xml
  <manifest xmlns:android="http://schemas.android.com/apk/res/android"
      xmlns:tools="http://schemas.android.com/tools">

      <uses-permission
          android:name="android.permission.BLUETOOTH_SCAN"
          tools:node="replace" />
      <uses-permission
          android:name="android.permission.ACCESS_FINE_LOCATION"
          tools:node="replace" />
  </manifest>
  ```

#### Fixes
- Fixed a crash during `Terminal.init()` on devices with unsupported Android Keystore implementations. Fixes [issue 726](https://github.com/stripe/stripe-terminal-android/issues/726).
- Fixed mobile reader software updates timing out on slow network connections.

### Tap to Pay

#### New
- Added JCB payment method support in Japan, Canada, Australia, and New Zealand for Tap to Pay on Android.

#### Fixes
- Fixed an issue causing PIN collections to fail on Tap to Pay on Android for certain device models. Fixes [issue 722](https://github.com/stripe/stripe-terminal-android/issues/722).

## 5.7.0 - 2026-07-13

### Core

#### New
- Added `CardPresentDetails.overcaptureStatus` to indicate whether overcapture is supported for a card present transaction.
  - For smart reader integrations, this feature requires reader software version `2.43` or later.

#### Fixes
- Fixed `collectPaymentMethod()` to correctly populate `PaymentIntent.paymentMethod` for non-card payment methods (e.g. Affirm) when `updatePaymentIntent` is enabled.
- Fixed a data-loss bug introduced in 5.6.0 where the offline database migration could permanently delete stored offline payments when upgrading from SDK version 4.1.0 or earlier. Fixes [issue 731](https://github.com/stripe/stripe-terminal-android/issues/731).

### Tap to Pay

#### New
- Preview: Surcharging - Added support for collecting surcharges on Tap to Pay on Android readers.
  - To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).

#### Updates
- Tap to Pay readers that have already been registered to a location will have a valid `location` property set during discovery. This `Location` can be passed directly to `connectReader` to avoid a separate lookup.

#### Fixes
- Fixed an issue that could cause devices to fail to connect when Keystore certificates registered to the device had expired.
- Fixed a bug affecting SDK versions 5.4.0 through 5.6.0 where the `generated_card` field was not populated after processing a PaymentIntent. Fixes [issue 717](https://github.com/stripe/stripe-terminal-android/issues/717).
- Fixed a crash that occurred when initiating payment collection in portrait orientation while the app was running in landscape orientation. Fixes [issue 1116](https://github.com/stripe/stripe-terminal-react-native/issues/1116).
- Fixed a bug where the SDK could encounter attribute resource name collisions with certain third-party libraries. Fixes [issue 721](https://github.com/stripe/stripe-terminal-android/issues/721).

### Apps on Devices: Handoff mode

#### Fixes
- Fixed `collectPaymentMethod()` to correctly populate `PaymentIntent.paymentMethod` for non-card payment methods (e.g. Affirm) when `updatePaymentIntent` is enabled.

## 5.6.0 - 2026-06-08

### Core

#### New
- Added [`LocaleConfig`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-locale-config/index.html) parameter to `Terminal.init()` to configure localization of API error messages. Pass `LocaleConfig.CardLanguagePreferenceIfAvailable` to localize messages to the cardholder's preferred language when available (falling back to the device locale), or `LocaleConfig.HardcodedLocale` for a fixed locale.

#### Updates
- The `Terminal.init()` overload without a `LocaleConfig` parameter is now deprecated. Use the new overload and pass a `LocaleConfig` to configure API error message localization.
- `MobileReaderListener.onBatteryLevelUpdate` now only fires when the battery level, status, or charging state changes from the last reported value. Previously it fired on every battery poll from the reader firmware (~every 10 minutes), regardless of whether the value changed.

#### Fixes
- `OfflineListener.onPaymentIntentForwarded` and `OfflineListener.onSetupIntentForwarded` now receive the up-to-date intent returned by the Stripe API (when present in the error) rather than the stale locally-stored snapshot.
- Fixed a race condition where calling `Cancelable.cancel()` within milliseconds of `collectPaymentMethod()` (or other cancelable operations) could cause the original operation callback's `onFailure` to never fire, leaving callers hanging indefinitely or causing `UNEXPECTED_SDK_ERROR` on the next operation.
- Fixed a race condition where calling `Terminal.cancelPaymentIntent()` or `Terminal.cancelSetupIntent()` while `collectPaymentMethod` was in-flight on an internet reader could cause an unexpected disconnect (`onDisconnect` with reason `UNKNOWN`) after a 45-second timeout.
- When programmatically canceling a payment on a smart reader using the SDK, the `TerminalException.message` in the collect callback's `onFailure` is now `"Transaction is cancelled by the user."` instead of `"Job was canceled"`. The `errorCode` remains `CANCELED`.

#### Known Issues
- **Offline mode data loss**: There is a database migration bug in this release that can permanently delete stored offline payments when upgrading from SDK version 4.1.0 or earlier. If you use offline mode and your users may have stored offline payments from an SDK version at or before 4.1.0, we strongly recommend upgrading directly to 5.7.0. This issue is fixed in 5.7.0.

### Tap to Pay

#### Updates
- API error messages from Tap to Pay attestation now default to English (`en-US`) instead of the application locale. Pass `LocaleConfig.CardLanguagePreferenceIfAvailable` to `Terminal.init()` to localize by the application locale, matching the previous behavior.

#### Fixes
- Fixed an issue where the immersive mode system overlay could cause the Tap to Pay collection screen to prematurely close. Fixes [issue 1120](https://github.com/stripe/stripe-terminal-react-native/issues/1120).

#### Known Issues
- **Missing `generated_card` field**: SDK versions 5.4.0 through 5.6.0 contain a bug where the `generated_card` field is not populated after processing a PaymentIntent. This issue is fixed in 5.7.0.

## 5.5.1 - 2026-05-22

### Tap to Pay

#### Fixes
- Fixed an issue that caused transactions to fail if the amount was above the regional PIN limit. The bug was introduced in SDK version 5.4.0.


## 5.5.0 - 2026-05-06

### Core

#### New
- Preview: Surcharging - Refactored the surcharge API surface.
  - Added new `AmountDetails.SurchargeDetails` class with `amount`, `maximumAmount`, and `status` on `amountDetails.surchargeDetails`.
  - **Breaking:** `CardPresentOptions.Surcharge` has been removed. Use `AmountDetails.SurchargeDetails` for `maximumAmount` and `status`. `status` is now a `SurchargeStatus` enum instead of `String`.
  - **Breaking:** Top-level `amountSurcharge` on `PaymentIntent` has been removed. Use `amountDetails.surchargeDetails.amount` instead.
  - _Note for smart reader integrations, this feature requires reader software version `2.42` or later to be installed on your smart reader._
  - To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).
- Added support for [simulating software update scenarios](https://docs.stripe.com/terminal/references/testing#simulated-reader-updates) on physical mobile readers in test mode.
  - Added [`TestReaderUpdate`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-test-reader-update/index.html) and [`TestReaderUpdateType`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-test-reader-update/-test-reader-update-type/index.html) with scenarios: available, required, required-for-offline, and low battery.
  - Set `testReaderUpdate` on [`BluetoothConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-connection-configuration/-bluetooth-connection-configuration/index.html) or [`UsbConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-connection-configuration/-usb-connection-configuration/index.html) before connecting.
  - `SimulatorConfiguration.update` is deprecated in favor of this new per-connection API.

#### Updates
- When offline mode is enabled, the SDK now falls back to offline processing faster when the device can't reach Stripe. Previously, the SDK waited up to 15 seconds before falling back. Now, timeouts are optimized per request type, reducing wait times for common operations like payment creation.

### Tap to Pay

#### Updates
- The simulated payment collection screen UI was updated to match the livemode UI and can now be customized with [`TapToPayUxConfiguration`](https://docs.stripe.com/terminal/payments/setup-reader/tap-to-pay?terminal-sdk-platform=android#user-interface).
  - Pressing the screen simulates a successful payment; long pressing simulates a failed payment collection.

#### Known Issues
- **Missing `generated_card` field**: SDK versions 5.4.0 through 5.6.0 contain a bug where the `generated_card` field is not populated after processing a PaymentIntent. This issue is fixed in 5.7.0.

### Apps on Devices: Handoff mode

#### New
- `AppsOnDevicesConnectionConfiguration` now accepts an optional `appTransitionAnimation` parameter of type `AppTransitionAnimation`. Use `AppTransitionAnimation.Preset` with an `AppTransitionPreset` (e.g. `SLIDE_FROM_BOTTOM`) for a built-in transition, or `AppTransitionAnimation.Custom(enterAnim, exitAnim)` with your own `@AnimRes` resource IDs for full control over the animation. Pass `0` for either resource to disable that direction. Defaults to `AppTransitionAnimation.SystemDefault`, which is a slide from the right.

## 5.4.1 - 2026-04-13

### Tap to Pay

#### Fixes
- Fixed an issue with memory allocation causing connections to Tap to Pay on Android readers to fail. Fixes [issue 691](https://github.com/stripe/stripe-terminal-android/issues/691).
- Fixed an issue where Tap to Pay connections failed with a [`TAP_TO_PAY_INSECURE_ENVIRONMENT`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-t-a-p_-t-o_-p-a-y_-i-n-s-e-c-u-r-e_-e-n-v-i-r-o-n-m-e-n-t/index.html) error on certain devices even when developer options were not enabled.

## 5.4.0 - 2026-03-30

### Core

#### New
- Preview: **Terminal Donations**
  - Added support to skip donations flow per transaction by adding a `skipDonation` parameter to the `CollectPaymentIntentConfiguration` model.
  - To request access to this private preview, please contact [Stripe Support](https://support.stripe.com/).
- Preview: **Multi Capture**
  - Added `requestMulticapture` to [`CardPresentParameters`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-card-present-parameters/index.html) for requesting multicapture support when creating card-present PaymentIntents.
  - If you are interested in joining this preview, please email [stripe-terminal-betas@stripe.com](mailto:stripe-terminal-betas@stripe.com).
- Preview: **Reauthorizations**
  - Added support to authorize a `PaymentIntent` again after its capture window has lapsed.
  - Added a new field `requestReauthorization` to [`CardPresentOptions`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-card-present-options/index.html).
  - Added new fields `reauthorization.status` and `reauthorizeBefore` to [`CardPresentDetails`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-card-present-details/index.html).
  - Added a new enum value `REQUIRES_REAUTHORIZATION` to [`PaymentIntentStatus`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-payment-intent-status/index.html).
  - If you are interested in joining this preview, please email [stripe-terminal-betas@stripe.com](mailto:stripe-terminal-betas@stripe.com).
- Added `captureBefore` to [`CardPresentDetails`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-card-present-details/index.html).
  - Previously only available via the server-side API.

#### Updates
- [`TerminalException`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-terminal-exception/index.html) now exposes a `refund` field, when the exception is from a declined refund attempt.
- [`ApiError`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.api/-api-error/index.html) now exposes `request_log_url`, `advice_code`, `network_advice_code` and `network_decline_code` to provide more details about Stripe API errors.
- [`SetupError`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-setup-error/index.html) now exposes `advice_code`, `network_advice_code` and `network_decline_code` to provide more details about SetupIntent errors from `Terminal.retrieveSetupIntent`.
- Reduced offline fallback timeout during Bluetooth & USB reader discovery when discovering offline-enabled readers, resulting in faster falling back to offline if network connectivity is not available. Timeout reduced from 30s to 15s.

#### Fixes
- Fix: Resolved an issue where Bluetooth/USB auto-reconnection for a mobile reader could hang indefinitely, requiring a restart.

### Tap to Pay

#### Updates
- The payment collection screen UI has been updated with improved designs.

#### Fixes
- Fixed issue where tap zone would change size on tablets, depending on the device being in portrait or landscape.
- Fixed `SecurityException` when user taps and removes a card quickly. Fixes [issue 689](https://github.com/stripe/stripe-terminal-android/issues/689).

#### Known Issues
- **Missing `generated_card` field**: SDK versions 5.4.0 through 5.6.0 contain a bug where the `generated_card` field is not populated after processing a PaymentIntent. This issue is fixed in 5.7.0.

## 5.3.0 - 2026-03-03

### Core

#### Fixes
- Fixes an issue where calling discoverReaders() while a reader is already connected incorrectly resets the internal connection status, causing subsequent operations to fail with a "You did not provide an API key" error. 
  - Fixes [issue 1053 in stripe/stripe-terminal-react-native](https://github.com/stripe/stripe-terminal-react-native/issues/1053).

## 5.2.0 - 2026-01-30

### Core

#### New
- [Tip-eligible amounts](https://docs.stripe.com/terminal/features/collecting-tips/on-reader#tip-eligible) are supported on WisePad 3 devices, allowing configuration of the portion of a transaction amount on which tips are calculated.

#### Updates
- [Mail order / telephone order (MOTO)](https://docs.stripe.com/terminal/features/mail-telephone-orders/overview) support is now generally available. Once access is granted, it no longer requires opt-in annotation.
    - To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).
- `Reader::toString` no longer includes the reader’s `label` property in its output.

#### Fixes
- Fixed stale network connectivity state in offline mode caused by multiple failed health checks polluting the connection pool. Fixes [issue 640](https://github.com/stripe/stripe-terminal-android/issues/640).

### Tap to Pay

#### New
- Devices are required to have installed an Android security patch update from the last 12 months in order to use Tap to Pay. Devices that have an outdated security patch version will fail to connect to the Tap to Pay reader.
    - You can find a device's Android version number and security update status in the system Settings app. Update schedules may vary by manufacturer, device, and mobile carrier; check [support guides](https://support.google.com/android/answer/7680439) for more details.
- Added Cartes Bancaires payment method support in France for Tap to Pay on Android.
- Added support for additional payment methods using a QR code for Tap to Pay on Android (Public Preview). See [docs](https://docs.stripe.com/terminal/payments/additional-payment-methods) for more details.

#### Updates
- Removed support for the SUNMI D3 PRO. This device has been classified as a non-standard form factor and can no longer be used for Tap to Pay on Android payments. SUNMI is aware of this issue and may provide a solution in the future to re-enable support for this device.
- The cancel button on the payment collection screen has been moved to the top-left corner. If the NFC tap indicator is positioned on the left, the cancel button appears in the top-right corner instead.
- The PIN screen has been redesigned with an updated PIN pad and confirm button. Minor positioning and size adjustments have also been made.
- The PIN screen now displays the brand of the card application (e.g. Visa Debit) above the amount text, if available.

### Fixes
- Changed names of internal layout files to prevent conflicts when using both Tap to Pay and the Stripe SDK. Fixes [issue 662](https://github.com/stripe/stripe-terminal-android/issues/662).

## 5.1.1 - 2025-12-16

### Tap to Pay

#### Updates
- Updated list of root certificates for Stripe domains based on the latest updates to Stripe's policy on pinning [TLS Certificates](https://docs.stripe.com/tls-certificates). This supports the root certificate chain migration for api.stripe.com and other Stripe domains. See the [announcement](https://groups.google.com/a/lists.stripe.com/g/api-announce/c/YPBJzWSvTTA) for more details.

## 5.1.0 - 2025-12-03

### Core

#### New
- Added simulated reader support for Mail Order / Telephone Order payments.
  - To request access to this feature, please contact [Stripe Support](https://support.stripe.com/).
- Added QR payment support for mobile readers.

### Tap to Pay

#### Fixes
- Added missing `-dontwarn` rules for Tap to Pay Proguard configuration. Fixes [issue 590](https://github.com/stripe/stripe-terminal-android/issues/590).
- Prevent unexpected reader disconnects when a card cannot be properly read. Fixes [issue 649](https://github.com/stripe/stripe-terminal-android/issues/649).
- Resolved issue preventing usage of simulated Tap to Pay reader. Fixes [issue 652](https://github.com/stripe/stripe-terminal-android/issues/652).

## 5.0.0 - 2025-11-03
5.0.0 includes breaking changes in both APIs and behavior. See the [migration guide](https://stripe.com/docs/terminal/references/sdk-migration-guide?terminal-sdk-platform=android) for more details.
#### ⚠️ Breaking changes required

### New Features and Previews
#### New
- **Simplified payment integration** - Added `Terminal.processPaymentIntent`, `Terminal.processSetupIntent` and `Terminal.processRefund`. These new methods combine the `collect` and `confirm` steps into a single operation.
- **Coroutine support for Kotlin** - A new optional module, `com.stripe:stripeterminal-ktx:5.0.0` is now available. This module provides suspend function wrappers for asynchronous `Terminal` APIs, allowing you to write simple, sequential code instead of nesting callbacks.
- **Streamlined Connection flow** - For Tap to Pay, smart readers, and Apps on Devices integrations, you can now use `Terminal.easyConnect` which combines the discovery and connection steps into a single method call.
- **`RECONNECTING` status** - Added a new enum value `RECONNECTING` to [`ConnectionStatus`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-connection-status/index.html). This new status is used specifically when an auto-reconnect operation is in progress.

#### Preview
- **Collect [NFC](https://docs.stripe.com/terminal/features/collect-nfc-data) and [swiped data](https://docs.stripe.com/terminal/features/collect-data)** - The SDK now returns new, specific subclasses for this data: `CollectData.Magstripe` and `CollectData.NfcUid`.
  - If you are interested in joining this preview, please email [terminal-collect-data@stripe.com](mailto:terminal-collect-data@stripe.com).
- **Mail Order / Telephone Order (MOTO) Payments** - The `moto` booleans on `CollectConfiguration` and `SetupIntentConfiguration` have been removed. To enable MOTO payments, you must now pass a non-null `MotoConfiguration` object to your collect configuration.
  - As past of this change, `MotoConfiguration::skipCvv` has been renamed to `MotoConfiguration::skipCvc`.
  - To request access to the this private preview, please contact [Stripe Support](https://support.stripe.com/).

### Platform & Initialization
 - `Terminal.init` has replaced `Terminal.initTerminal`. The new method now requires a nullable `OfflineListener` parameter.
 - Consolidated `Reader` serial number fields. Please use `serialNumber` across all reader types. The duplicative `serial` and `rawSerialNumber` fields have been removed.
 - `Terminal::clearCachedCredentials` now requires that no reader is connected. It now returns a `ClearCachedCredentialsResult` object, and will fail with an `UNEXPECTED_OPERATION` error if called while connected to a reader.

### Reader Discovery & Connection
- Internet reader discovery now supports filtering by `Reader::id` or `Reader::serialNumber`. You can set the new `discoveryFilter` property on the `InternetDiscoveryConfiguration` to discover a specific reader.
- The `InternetConnectionConfiguration` constructor parameters have been reordered, moving the required `internetReaderListener` parameter first to better support optional parameters.
- The `Terminal.connectedReader` property will now remain `null` until the connection completes successfully. Previously, the property would be populated while the connection was still in progress.

### Payment & Data Collection
- [Customer-initiated cancellation](https://docs.stripe.com/terminal/payments/collect-card-payment?terminal-sdk-platform=android#customer-initiated-cancellation) is now enabled by default on Smart readers during all relevant flows: payment collection, setup intents, refunds, and data collection flows. This feature can be disabled by setting `customerCancellation` to `DISABLE_IF_AVAILABLE` in the relevant collect configuration.
- The `PaymentStatus` logic has been refined. After `collectPaymentMethod` succeeds, the status will transition to `READY`. However, if you call `confirmPaymentIntent` immediately from within the `onSuccess` callback of the collect, the status will skip `READY` and transition directly to `PROCESSING`.
- The `Cancelable::onSuccess` callback is now guaranteed to be invoked after the operation being cancelled has failed, providing a single, reliable signal that the cancellation operation is complete.
- Key configuration classes have been renamed to better reflect their purposes:
  - `ConfirmConfiguration` -> `ConfirmPaymentIntentConfiguration`
  - `CollectConfiguration` -> `CollectPaymentIntentConfiguration`
  - `SetupIntentConfiguration` -> `CollectSetupIntentConfiguration`
  - `RefundConfiguration` -> `CollectRefundConfiguration`

### Tap to Pay
- Increased the minimum OS version requirement to 33 (Android 13).
- Tap to Pay on Android 5.0.0 requires that your Android device's KeyStore supports hardware-backed key agreements. This is checked automatically for you by [Terminal.supportsReadersOfType()](https://stripe.dev/stripe-terminal-android/core/com.stripe.stripeterminal/-terminal/supports-readers-of-type.html), but can also be verified by checking that your device's [FEATURE_HARDWARE_KEYSTORE](https://developer.android.com/reference/android/content/pm/PackageManager#FEATURE_HARDWARE_KEYSTORE) version is >= 100. This may not be supported if your device was released with Android 12 or lower, even if it has been upgraded to meet the Android 13 runtime requirement.
- For production environments, reader discovery will now fail with a [`TAP_TO_PAY_INSECURE_ENVIRONMENT`](https://stripe.dev/stripe-terminal-android/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-t-a-p_-t-o_-p-a-y_-i-n-s-e-c-u-r-e_-e-n-v-i-r-o-n-m-e-n-t/index.html) error if developer options, USB/Wi-Fi debugging, or other debug options are enabled on the device.
  - This does not apply to usage of the simulated Tap to Pay reader.
- The `TapToPayUxConfiguration.TapZone` class has been refactored. The `indicator` and `position` fields have been replaced by a single `TapZone` object. You can now position the tap zone to the left or right side of the screen using `TapZone.Left` and `TapZone.Right`. The `TapZone.Above` and `TapZone.Below` options now also respect the horizontal bias value.
- Added Discover payment method support for Tap to Pay on Android.

### Apps on Devices
- The Maven coordinates for this feature has changed to `com.stripe:stripterminal-appsondevices:5.0.0`. Please update your build dependencies.
- "Handoff" has been renamed to "Apps on Devices" to better reflect the feature's functionality. The following classes have been renamed:
  - `HandoffReaderListener` -> `AppsOnDevicesReaderListener`
  - `HandoffConnectConfiguration` -> `AppsOnDevicesConnectionConfiguration`
  - `HandoffDiscoveryConfiguration` -> `AppsOnDevicesDiscoveryConfiguration`
  - `HandoffConnectionTokenProvider` -> `AppsOnDevicesConnectionTokenProvider`

### Removal & Deprecation
- Support for Stripe Reader P400 has been removed.
- `Terminal.collectRefundPaymentMethod` and `Terminal.confirmRefund` are now deprecated. Please use the new `Terminal.processRefund` method instead.

## 4.7.6 - 2025-12-03

### Core

#### Fixes
- Addresses an issue where Tap & Chip devices may return a truncated device info, causing random firmware updates. This issue only takes place when connecting with an external USB channel.

## 4.7.5 - 2025-11-04

### Core

#### Fixes
- Fixes a duplicate class issue with kotlinx.datetime. Fixes [issue 644](https://github.com/stripe/stripe-terminal-android/issues/644).

## 4.7.4 - 2025-10-29

### Core

#### Fixes
- Resolves compatibility issues with kotlinx.datetime 0.7.0+. Fixes [issue 611](https://github.com/stripe/stripe-terminal-android/issues/611).

## 4.7.3 - 2025-09-25

### Tap to Pay

#### New
- Added Interac payment method support in Canada for Tap to Pay on Android.

#### Fixes
- Addresses issues where a device may erroneously report as not being compatible with Tap to Pay on Android, or fail during the Tap to Pay on Android connection process with a `KEY_ERROR`. Fixes [issue 629](https://github.com/stripe/stripe-terminal-android/issues/629).

## 4.7.2 - 2025-09-23

### Core

#### Fixes
- Fixes an issue that caused the "Application Not Responding" (ANR) error that occurred during Terminal SDK initialization on certain Android devices.

## 4.7.1 - 2025-09-10

### Tap to Pay

#### Fixes

- Addresses 16KB page alignment issue. Fixes [issue 577](https://github.com/stripe/stripe-terminal-android/issues/577#issuecomment-3265823092).

## 4.7.0 - 2025-09-05

### Core

#### New

- Improved visibility into mobile reader disconnects by exposing new disconnect reasons: [`DisconnectReason.BLUETOOTH_PEER_REMOVED_PAIRING_INFORMATION`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-disconnect-reason/-b-l-u-e-t-o-o-t-h_-p-e-e-r_-r-e-m-o-v-e-d_-p-a-i-r-i-n-g_-i-n-f-o-r-m-a-t-i-o-n/index.html)

#### Fixes

- Fixed an issue where the SDK fails to forward [offline payments](https://docs.stripe.com/terminal/features/operate-offline/overview) due to expired connection tokens. The SDK will now automatically refresh the connection token when it expires, allowing offline payments to be forwarded without interruption.

## 4.6.0 - 2025-08-01

### Tap to Pay

#### Updates

- For tablets, the payment collection screen now respects the device's orientation, and is no longer restricted to landscape. For phones, the orientation will still be locked to portrait. Fixes [issue 565](https://github.com/stripe/stripe-terminal-android/issues/565).

#### Fixes

- Resolved a KeyStore issue that would result in an _"Error setting key entry during secure import"_ message when attempting to connect to the Tap to Pay reader on certain devices. Fixes [issue 561](https://github.com/stripe/stripe-terminal-android/issues/561).
- Resolved a network connectivity callback registration leak that could result in `TooManyRequestsException` after a long period of use. Fixes [issue 576](https://github.com/stripe/stripe-terminal-android/issues/576).

### Apps on Devices: Handoff mode

#### Updates

- Operations that require a connected reader will fail with `NOT_CONNECTED_TO_READER` when the application is no longer connected to the reader.
- The SDK will automatically disconnect from the reader when a command results in a `READER_COMMUNICATION_ERROR`.

#### Fixes

- Fixed spurious error logs `Handoff client received Legacy callback`. Fixes [issue 481](https://github.com/stripe/stripe-terminal-android/issues/481).

## 4.5.1 - 2025-07-09

### Tap to Pay

#### Fixes

- Addresses an issue that resulted in significantly reduced authorization rates for payments made with Tap to Pay on Android. Stripe **highly discourages** using Tap to Pay on Android 4.5.0 in any production environments. Fixes [issue 596](https://github.com/stripe/stripe-terminal-android/issues/596).

## 4.5.0 - 2025-06-10

### Core

#### New

- Preview: Added [`ConfirmConfiguration.surcharge`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-confirm-configuration/surcharge.html) and [`SurchargeConfiguration`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-surcharge-configuration/index.html) to configure surcharging on [`confirmPaymentIntent`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/confirm-payment-intent.html).
  - If you are interested in joining this preview, please contact [Stripe support](https://support.stripe.com/).

#### Updates

- The [`Terminal.collectInputs`](https://stripe.com/docs/terminal/features/collect-inputs) method to display forms and collect information from customers is now generally available, and it no longer requires an opt-in annotation.
- Preview: The `ConfirmConfiguration.amountSurcharge` field has been renamed to `ConfirmConfiguration.surcharge.amount`.
  - If you are interested in joining this preview, please contact [Stripe support](https://support.stripe.com/).

### Tap to Pay

#### Updates

- Improved messaging for Play Integrity API failures during the reader connection process. Fixes [issue 580](https://github.com/stripe/stripe-terminal-android/issues/580).

## 4.4.0 - 2025-05-13

### Core

#### New

- Improved visibility into mobile reader disconnects by exposing new disconnect reasons: [`DisconnectReason.USB_DISCONNECTED`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-disconnect-reason/-u-s-b_-d-i-s-c-o-n-n-e-c-t-e-d/index.html), and [`DisconnectReason.IDLE_POWER_DOWN`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-disconnect-reason/-i-d-l-e_-p-o-w-e-r_-d-o-w-n/index.html).
- Preview: Added a `print` method to enable printing images on the Verifone V660p reader.
  - If you are interested in joining the preview, please contact [Stripe support](https://support.stripe.com/).

#### Fixes

- Terminal operations that require a connected reader (e.g. `collectPaymentMethod`) will now fail with `TerminalErrorCode.NOT_CONNECTED_TO_READER` when no reader is connected.

### Tap to Pay

#### New

- Added a [`TapToPay.isInTapToPayProcess()`](https://stripe.dev/stripe-terminal-android/v4/cots/com.stripe.stripeterminal.taptopay/-tap-to-pay/-companion/is-in-tap-to-pay-process.html) method to help determine if the current process is the dedicated Tap to Pay process.

#### Fixes

- Gracefully handle device-to-device restore for apps that use the `android:allowBackup="true"` manifest tag. Fixes [issue 513](https://github.com/stripe/stripe-terminal-android/issues/513).
- [`Terminal.supportsReadersOfType()`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/supports-readers-of-type.html) will now return `false` when checking Tap to Pay on Android compatibility for host devices that do not support certain hardware-backed KeyStore operations. Fixes [issue 553](https://github.com/stripe/stripe-terminal-android/issues/553).
- Prevent Tap to Pay reader connections from failing on devices without an accelerometer. Fixes [issue 562](https://github.com/stripe/stripe-terminal-android/issues/562).

## 4.3.1 - 2025-04-08

### Core

- Fix: Prevent crashes in applications using newer versions of Sentry. Fixes [issue 566](https://github.com/stripe/stripe-terminal-android/issues/566).

## 4.3.0 - 2025-03-21

### Core

- New: Added simulated internet reader support for [collecting on-screen inputs](https://docs.stripe.com/terminal/features/collect-inputs). See the updated `SimulatorConfiguration` for usage.
- Preview: Added field `requestPartialAuthorization` to [`CardPresentOptions`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-card-present-options/index.html).
  - If you are interested in joining this preview, please email [stripe-terminal-betas@stripe.com](mailto:stripe-terminal-betas@stripe.com).
- New: Added field `cardDetails` to [`PaymentMethodDetails`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-payment-method-details/index.html).
  - Note this requires [reader software version](https://docs.corp.stripe.com/terminal/readers/stripe-reader-s700#reader-software-changelog) `2.31` or later to be installed on your internet reader.
- Update: Added a new `id` parameter to collect input's `SelectionButton` to uniquely identify the button.

### Tap to Pay

- New: On-screen PIN entry is now generally available on Tap to Pay Android.
- Breaking: When Tap to Pay Android PIN throws a `TerminalException` due to an insecure condition the exception will have a correct errorCode of `TAP_TO_PAY_INSECURE_ENVIRONMENT` instead of `TAP_TO_PAY_DEVICE_TAMPERED`.
- Fix: Prevent a `StringIndexOutOfBoundsException` crash on certain device models prior to showing the Tap to Pay payment screen. Fixes [issue 533](https://github.com/stripe/stripe-terminal-android/issues/533).
- Update: Improved error messaging when Tap to Pay on Android PIN fails due to an insecure condition.

## 4.2.0 - 2025-02-24

### Core

- New: Added error code [`READER_TAMPERED`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-r-e-a-d-e-r_-t-a-m-p-e-r-e-d/index.html) for detecting if a mobile reader is tampered on connection.
- Fix: Addressed an issue where readers lose optional software updates after auto-reconnecting.

### Tap to Pay

- New: [`HIDE_OVERLAY_WINDOW`](https://developer.android.com/security/fraud-prevention/activities#hide_overlay_windows) permission is now required for Tap to Pay to ensure a secure environment while operating.
- Fix: Allow the Tap to Pay reader to connect from applications that have enabled installer checks in Google Play. Fixes [issue 866](https://github.com/stripe/stripe-terminal-react-native/issues/866).
- Fix: Localization issues for Tap to Pay on Android PIN preview.

## 4.1.0 - 2024-11-18

### Core
- Preview: Affirm support for smart readers is now available in private preview.
  - If you are interested in joining this preview, please email [stripe-terminal-betas@stripe.com](mailto:stripe-terminal-betas@stripe.com).
- New: Added a `returnUrl` parameter to `ConfirmConfiguration` to specify a desired URL to redirect to upon completion of a redirect payment method (such as Affirm).
- Update: Added support for operating offline with simulated Bluetooth and USB readers.
- Preview: Added a new enum value `Manual` to [`CardPresentCaptureMethod`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-card-present-capture-method/-companion/index.html) which will override the top level [`captureMethod`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-payment-intent-parameters/index.html?query=class%20PaymentIntentParameters) set on the Paymentintent specifically for `card_present` transactions.
  - If you are interested in joining this preview, please email [stripe-terminal-betas@stripe.com](mailto:stripe-terminal-betas@stripe.com).
- Preview: [`Terminal::collectData`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/collect-data.html) will be supported on Smart readers.
  - _Note: [This feature](https://docs.stripe.com/terminal/features/collect-data) requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.28` or later to be installed on your smart reader._
  - If you are interested in joining this preview, please email [terminal-collect-data@stripe.com](mailto:terminal-collect-data@stripe.com).
- Fix: Fixed an issue where, if the SDK was initialized offline and a user immediately attempts to pair a reader offline, the first attempt fails with "The selected reader requires a software update", despite the reader being up-to-date.

### Tap to Pay

- New: Added error code [`TAP_TO_PAY_INSECURE_ENVIRONMENT`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-t-a-p_-t-o_-p-a-y_-i-n-s-e-c-u-r-e_-e-n-v-i-r-o-n-m-e-n-t/index.html) for cases when payment collection is attempted in an insecure environment.

## 4.0.0 - 2024-10-31
4.0.0 includes breaking changes in both APIs and behavior. See the [migration guide](https://stripe.com/docs/terminal/references/sdk-v4-migration-guide?terminal-sdk-platform=android) for more details.

### Core

Add support for apps built with `targetSdkVersion = 35` targeting Android 15 devices.
  - Note: This update includes support for Tap to Pay on Android. Users who were previously advised not to upgrade can now safely target version 35.

#### New Features
* [Mail order / telephone order (MOTO)](https://docs.stripe.com/terminal/features/mail-telephone-orders/overview) payment support for smart readers.
  - Contact Stripe support to enable this feature on your account.
* Global [card saving after payment](https://docs.stripe.com/terminal/features/saving-cards/save-after-payment) support by updating customer consent capture. The following **breaking changes** are required:
  - Removed the `customerConsentCollected` parameter from `Terminal::collectSetupIntentPaymentMethod` and replaced it with `allowRedisplay`.
  - A valid `allowRedisplay` value is now required to be set in `collectConfiguration` when using `setupFutureUsage` for `Terminal::collectPaymentMethod`.

### ⚠️ Breaking changes required

#### Reader discovery
- New: Added a new enum value `DISCOVERING` to [`ConnectionStatus`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-connection-status/index.html) to represent when discovery is running.
- Update: [`InternetDiscoveryConfiguration`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-discovery-configuration/-internet-discovery-configuration/index.html) now supports an optional `timeout` value, specifying the timeout in seconds for discover readers request. If the online discovery attempt fails, the operation automatically fall back to offline discovery.
- Update: If a new discover operation is initiated while one is already in progress, the SDK will now cancel the ongoing operation with a `CANCELED_DUE_TO_INTEGRATION_ERROR` error and start the new operation.
- Update: Internet and Tap to Pay discovery will now call the `Callback.onSuccess` method as part of `discoverReaders` when the operation completes since these are not long running discovery operations.
- Update: Fields on the [`Location`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-location/index.html) object are no longer mutable.

#### Reader connection

- Update: There is now a single [`Terminal::connectReader`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/connect-reader.html) method for all connection types. This replaces the previous methods: `connectBluetoothReader`, `connectUsbReader`, `connectInternetReader`, `connectLocalMobileReader`, and `connectHandoffReader`.
  - For mobile readers, the `readerListener` parameter has been removed from the old `connectBluetoothReader`, `connectUsbReader` methods and moved into the respective `ConnectionConfiguration` object, replacing `ReaderReconnectionListener`.
  - For Tap to Pay readers, the `TapToPayConnectionConfiguration` now takes in a `TapToPayReaderListener` parameter, replacing `ReaderReconnectionListener`.
  - For smart readers, `InternetConnectionConfiguration` now takes in an [`InternetReaderListener`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.callable/-internet-reader-listener/index.html) parameter, which will alert your integration of events such as reader disconnects.
  - For [Apps on devices](https://docs.stripe.com/terminal/features/apps-on-devices/overview) in handoff mode, [`HandoffReaderListener`]((https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.callable/-handoff-reader-listener/index.html)) has been removed from the old `connectHandoffReader` method as a parameter, and moved into the `HandoffConnectionConfiguration` object.
- Update: [Auto reconnect on unexpected disconnect](https://docs.stripe.com/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=tap-to-pay#automatically-attempt-reconnection) is now enabled by default for mobile readers and Tap to Pay readers.
  - For mobile readers, `ReaderListener` has been renamed to `MobileReaderListener` and now extends `ReaderReconnectionListener` to provide a single interface for handling reader reconnection events.
  - For Tap to Pay readers, `TapToPayReaderListener` extends `ReaderReconnectionListener` to provide a single interface for handling reader reconnection events.
  - The `ReaderReconnectionListener` parameter has been removed from the connection configurations: `LocalMobileConnectionConfiguration`, `BluetoothConnectionConfiguration`, and `UsbConnectionConfiguration`.
  - Auto-reconnect is now supported for simulated mobile readers. Users can now trigger events, such as [`ReaderReconnectionListener::onReaderReconnectStarted`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.callable/-reader-reconnection-listener/on-reader-reconnect-started.html), by invoking [`Terminal::rebootReader`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/reboot-reader.html).
  - The [`ReaderReconnectionListener::onReaderReconnectStarted`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.callable/-reader-reconnection-listener/on-reader-reconnect-started.html) event has been updated to always include the [`DisconnectReason`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-disconnect-reason/index.html) parameter, indicating the possible reasons for a mobile reader disconnection. For other reader types, `UNKNOWN` will be returned.
- Update: The method for handling reader disconnects has changed.
  - The `TerminalListener::onUnexpectedReaderDisconnect` has been removed. Implement `onDisconnect` on any of the following listeners to be informed of their corresponding reader disconnects: `InternetReaderListener`, `MobileReaderListener`, `TapToPayReaderListener`, or `HandoffReaderListener`.
  - When auto-reconnect on unexpected disconnect is enabled, both `onDisconnect` and [`onReaderReconnectFailed`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.callable/-reader-reconnection-listener/on-reader-reconnect-failed.html) methods will be called if the SDK fails to reconnect to the reader and it becomes disconnected.

#### Payment acceptance
- Update: `Terminal::confirmPaymentIntent`, `Terminal::confirmSetupIntent`, and `Terminal::confirmRefund` now return a `Cancelable`, which allows you to cancel the operation in certain scenarios, such as QR Code payment presentment.
- Update: Calls to `Terminal::cancelPaymentIntent` or `Terminal::cancelSetupIntent` will now cancel ongoing operations related to the specified intent.
- Fix: Calls to `Terminal::collectSetupIntentPaymentMethod` now updates the provided `SetupIntent` with the correct status of `SetupIntentStatus.REQUIRES_CONFIRMATION`, instead of `SetupIntentStatus.REQUIRES_PAYMENT_METHOD`. Fixes [issue 449](https://github.com/stripe/stripe-terminal-android/issues/449).
- Update: `SetupIntent.id` is now nullable to be consistent with `Paymentintent.id`. The `SetupIntent.id` will continue to be present.

#### Error handling
- Update: Moved `TerminalException.TerminalErrorCode` to a standalone enum `TerminalErrorCode`.
- Update: Introduced `TerminalErrorCode.GENERIC_READER_ERROR`. This error occurs when the SDK is out-of-date and can't map to a specific `TerminalReaderError` returned from a smart reader. The error message will be prefixed with "Error code: new_error_code."
  - Empty error codes still result in `TerminalErrorCode.UNEXPECTED_SDK_ERROR`, but error message will be prefixed with "Error code: unknown."
  - Known error codes continue to map to their corresponding `TerminalErrorCode` values, with unchanged error messages.

#### Renaming & refactoring
- Update: Renamed `ReaderListener` to `MobileReaderListener`.
- Renamed `allowedPaymentMethodTypes` to `paymentMethodTypes`:
  - `PaymentIntentParameters::allowedPaymentMethodTypes` has been removed and replaced with [`PaymentIntentParameters::paymentMethodTypes`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-payment-intent-parameters/payment-method-types.html).
  - The `allowedPaymentMethodTypes` parameter in the [`PaymentIntentParameters.Builder`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-payment-intent-parameters/-builder/index.html) constructors has been renamed to `paymentMethodTypes`.
  - `SetupIntentParameters::allowedPaymentMethodTypes` has been removed and replaced with [`SetupIntentParameters::paymentMethodTypes`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-setup-intent-parameters/payment-method-types.html).
  - `SetupIntentParameters.Builder::setAllowedPaymentMethodTypes` has been removed and replaced with [`SetupIntentParameters.Builder::setPaymentMethodTypes`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-setup-intent-parameters/-builder/set-payment-method-types.html).

- Update: in `ReaderSoftwareUpdate`, rename `UpdateTimeEstimate` to [`UpdateDurationEstimate`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-reader-software-update/-update-duration-estimate/index.html), and `timeEstimate` to [`durationEstimate`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-reader-software-update/duration-estimate.html).
- Update: Converted `java.util.Date` references to timestamps in milliseconds for the following fields: `ReaderSoftwareUpdate::requiredAt`, `OfflineDetails::storedAt` and `OfflineSetupIntentDetails::storedAt`.

### Tap to Pay

- **Update**: The Maven coordinates for the Tap to Pay on Android feature have changed to `com.stripe:stripeterminal-taptopay:4.0.0`. Please update your build dependencies to point to the new artifact name. The old one will no longer be updated.
- Update: SafetyNet Attestation API has been removed and replaced with Play Integrity API. Fixes [issue 458](https://github.com/stripe/stripe-terminal-android/issues/458).
- Update: `TapToPayConnectionConfiguration` now takes in a `TapToPayReaderListener` parameter. This listener inherits events from both `ReaderReconnectionListener` and `ReaderDisconnectionListener`, providing a unified interface for handling reader events.
- Update: The `collectPaymentMethod` and `collectSetupIntentPaymentMethod` now time out after 60 seconds for Tap to Pay on Android transactions. If a timeout occurs, a [`TerminalException`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-exception/index.html) will be raised with the error code [`CARD_READ_TIMED_OUT`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-c-a-r-d_-r-e-a-d_-t-i-m-e-d_-o-u-t/index.html)
- Update: When PIN collection is requested for a payment, a [`TerminalException`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-exception/index.html) will be raised with error code [`FEATURE_NOT_ENABLED_ON_ACCOUNT`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-f-e-a-t-u-r-e_-n-o-t_-e-n-a-b-l-e-d_-o-n_-a-c-c-o-u-n-t/index.html) instead of [`DECLINED_BY_STRIPE_API`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.models/-terminal-error-code/-d-e-c-l-i-n-e-d_-b-y_-s-t-r-i-p-e_-a-p-i/index.html) with an [`ONLINE_OR_OFFLINE_PIN_REQUIRED`](https://docs.stripe.com/declines/codes#:~:text=online_or_offline_pin_required) [`ApiError`](https://stripe.dev/stripe-terminal-android/v4/external/com.stripe.stripeterminal.external.api/-api-error/index.html?query=data%20class%20ApiError(error:%20InnerError)%20:%20Serializable).
- Update: Reduce the amount of time [`Terminal::connectReader`](https://stripe.dev/stripe-terminal-android/v4/core/com.stripe.stripeterminal/-terminal/connect-reader.html) takes to complete attestation.
- Update: Improve acceptance of some cards that previously would have displayed "Please use another card"

- Update: "Local Mobile" has been renamed to "Tap To Pay" in all function names and error codes to align with Stripe branding:
  - `LocalMobileDiscoveryConfiguration` has been renamed to `TapToPayDiscoveryConfiguration`.
  - `LocalMobileConnectionConfiguration` has been renamed to `TapToPayConnectionConfiguration`.
  - `TapToPayConnectionConfiguration::localMobileReaderReconnectionListener` has been renamed to `TapToPayConnectionConfiguration::tapToPayReaderReconnectionListener`.
  - `LocalMobileUxConfiguration` has been renamed to `TapToPayUxConfiguration`.
  - `Terminal::setLocalMobileUxConfiguration` has been renamed to `Terminal::setTapToPayUxConfiguration`.
  - `TerminalErrorCode::LOCAL_MOBILE_LIBRARY_NOT_INCLUDED` has been renamed to `TerminalErrorCode::TAP_TO_PAY_LIBRARY_NOT_INCLUDED`.
  - `TerminalErrorCode::LOCAL_MOBILE_UNSUPPORTED_DEVICE` has been renamed to `TerminalErrorCode::TAP_TO_PAY_UNSUPPORTED_DEVICE`.
  - `TerminalErrorCode::LOCAL_MOBILE_UNSUPPORTED_ANDROID_VERSION` has been renamed to `TerminalErrorCode::TAP_TO_PAY_UNSUPPORTED_ANDROID_VERSION`.
  - `TerminalErrorCode::LOCAL_MOBILE_DEVICE_TAMPERED` has been renamed to `TerminalErrorCode::TAP_TO_PAY_DEVICE_TAMPERED`.
  - `TerminalErrorCode::LOCAL_MOBILE_DEBUG_NOT_SUPPORTED` has been renamed to `TerminalErrorCode::TAP_TO_PAY_DEBUG_NOT_SUPPORTED`.
  - `TerminalErrorCode::LOCAL_MOBILE_NFC_DISABLED` has been renamed to `TerminalErrorCode::TAP_TO_PAY_NFC_DISABLED`.
  - `DeviceType::COTS_DEVICE` has been renamed to `DeviceType::TAP_TO_PAY_DEVICE`.
- The background application process used for collecting Tap to Pay transactions has been renamed to use your application's id, suffixed with `:stripetaptopay`.

## 3.10.2 - 2025-02-04

### Tap to Pay (localmobile)

- Fix: Localization issues for Tap to Pay on Android PIN preview.

## 3.10.1 - 2024-11-05

### Tap to Pay (localmobile)

- Fix: Prevent card reads after successful tap to prevent unintended secondary reads and improve transaction reliability.

## 3.10.0 - 2024-10-11

### Core

- Update: Add support for apps built with `targetSdkVersion = 35` targeting Android 15 devices.
  - Note: This update includes support for Tap to Pay on Android. Users who were previously advised not to upgrade can now safely target version 35.

## 3.9.5 - 2024-09-23

### Apps on Devices: Handoff mode

- Fix: Resolve additional edge case causing premature reader UI initialization.

## 3.9.4 - 2024-09-20

### Apps on Devices: Handoff mode

- Fix: Prevent reader UI from being started prematurely.

## 3.9.3 - 2024-09-13

### Core

- Fix: Prevent a crash that occurs when discovering bluetooth/usb readers and a timeout is set. Fixes [issue 496](https://github.com/stripe/stripe-terminal-android/issues/496).

## 3.9.2 - 2024-09-12

### Core

- Fix: Prevent a crash during reader connection on devices with marketing names containing non-ASCII characters. Fixes [issue 495](https://github.com/stripe/stripe-terminal-android/issues/495).

## 3.9.1 - 2024-09-06

### Handoff

- Fix: Handoff transactions do not complete

## 3.9.0 - 2024-09-04

### Core

- Beta: WeChat Pay support for smart readers is now available in private beta.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com.
- Update: For mobile readers with [`auto reconnection`](https://docs.stripe.com/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=bluetooth#handle-disconnects) enabled, the SDK now installs required updates upon reconnection after a [reboot](https://docs.stripe.com/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=bluetooth#reboot-the-connected-reader). Your application will continue to receive notifications about updates via the [`ReaderListener`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-listener/index.html) and should handle updating its UI to inform the user of the update accordingly.
- Update: During bluetooth/usb reader discovery, the sdk now would only report updates through [`DiscoveryListener::onUpdateDiscoveredReaders`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-discovery-listener/on-update-discovered-readers.html) when the list of discovered readers changes.
- Update: Improved handling of [`READER_MISSING_ENCRYPTION_KEYS`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-r-e-a-d-e-r_-m-i-s-s-i-n-g_-e-n-c-r-y-p-t-i-o-n_-k-e-y-s/index.html) error for mobile readers with auto-reconnection enabled. Previously, the SDK would disconnect from the reader without auto-reconnecting when this error occurred. Now, if auto-reconnection is enabled, the SDK will automatically reconnect and recover from this error.
- Fix: Fixed an issue where connecting to readers offline sometimes fails with "The selected reader requires a software update" despite the reader being up-to-date.

### Tap to Pay (localmobile)

- Update: Improved performance of reader connection
- Update: Redesigned success screen for Tap to Pay transactions. The full-screen flood fill animation is replaced with a more subtle success indicator.

## 3.8.0 - 2024-07-30

### Core

- Update: `compileSdkVersion` is now set to 35 (Android 15 Beta).
  - Note: SDK validation for `targetSdkVersion` 35 is in progress. Continue using `targetSdkVersion` 34 or lower until validation is complete in a future release.
- Update: Deprecated `PaymentIntentParameters::allowedPaymentMethodTypes` & `SetupIntentParameters::allowedPaymentMethodTypes` replace with `PaymentIntentParameters::paymentMethodTypes` and `SetupIntentParameters::paymentMethodTypes` respectively.
- Fix: Prevent a crash when attempting to connect to a mobile reader on Android devices that do not support Android Keystore cryptographic operations. Fixes [issue 466](https://github.com/stripe/stripe-terminal-android/issues/466).

### Tap to Pay (localmobile)

- New: Added customization options for the Tap to Pay prompt screen. Use [`Terminal.setLocalMobileUxConfiguration`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/set-local-mobile-ux-configuration.html) and [`LocalMobileUxConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-local-mobile-ux-configuration/index.html) to set the configuration.
- Update: Changed target version for classes from Java 7 to Java 8.

## 3.7.1 - 2024-07-05

### Core

- Fix: Prevent a crash when attempting to connect to a Bluetooth reader that has not already paired with this device yet. Fixes [issue 473](https://github.com/stripe/stripe-terminal-android/issues/473).

## 3.7.0 - 2024-06-24

### Core

- Beta: Surcharging is now available in private beta.
  - Added a surchargeNotice parameter to [`CollectConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-collect-configuration/index.html) to display a surcharge notice on the payment collection screen.
  - Added a `ConfirmConfiguration` class to allow per-transaction overrides for [`confirmPaymentIntent`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/confirm-payment-intent.html).
  - Added an amountSurcharge parameter to `ConfirmConfiguration` to surcharge when confirming a payment.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com.
- Beta: Added a `Terminal.collectData` method to collect eligible magstripe data, such as gift cards, using a mobile reader.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com.
- Update: Added `SimulateReaderUpdateLowBatterySucceedConnect` to simulate an error scenario where a required update fails on a mobile reader due to low battery, but the SDK still successfully connects to the reader.
  - See [Simulated reader updates](https://docs.stripe.com/terminal/references/testing?terminal-sdk-platform=android#simulated-reader-updates) for details.
- Update: If a mobile reader receives the [`READER_MISSING_ENCRYPTION_KEYS`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-r-e-a-d-e-r_-m-i-s-s-i-n-g_-e-n-c-r-y-p-t-i-o-n_-k-e-y-s/index.html) error during payment collection, the SDK will disconnect from the reader. Note that [auto reconnection](https://docs.stripe.com/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=bluetooth#handle-disconnects) will not work in this scenario. The error will automatically recover once the reader is reconnected.
- Update: A callback to [`ReaderListenable::onReportReaderEvent`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-listenable/on-report-reader-event.html) will be triggered for card inserts/removals outside of a payment collection; this was previously only done during a payment. Resolves [issue 446](https://github.com/stripe/stripe-terminal-android/issues/446).
- Fix: Removed delay in connecting to mobile reader due to queued discovery jobs when in offline mode.
- Fix: Handle OutOfMemoryErrors from corrupted Log files to prevent application crashes. Fixes [issue 464](https://github.com/stripe/stripe-terminal-android/issues/464)

### Tap to Pay (localmobile)

- Update: The background application process used for collecting Tap to Pay transactions has been renamed to use your application's id, suffixed with `:stripelocalmobile`.

## 3.6.0 - 2024-05-21

### Core

- Update: A callback to `TerminalListener::onPaymentStatusChanged` will be triggered when [collecting inputs](https://docs.stripe.com/terminal/features/collect-inputs), with `PaymentStatus.WAITING_FOR_INPUT`.
- Update: A callback to `TerminalListener::onPaymentStatusChanged` will be triggered when confirming a `SetupIntent`, with `PaymentStatus.PROCESSING`.
- Update: `TerminalException` now includes an [`ApiError.setupIntent`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.api/-api-error/setup-intent.html) field, defined when the exception is an error returned from the Stripe API and related to a `SetupIntent`.
- Update: `Terminal.connectedReader`'s battery level will be updated whenever the mobile reader's battery info is reported. Fixes [issue 423](https://github.com/stripe/stripe-terminal-android/issues/423).
- Update: If a reader receives the [`READER_MISSING_ENCRYPTION_KEYS`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-r-e-a-d-e-r_-m-i-s-s-i-n-g_-e-n-c-r-y-p-t-i-o-n_-k-e-y-s/index.html) error when collecting a payment the SDK now also reboots the reader in addition to the existing behavior of disconnecting from the reader. Reconnecting to the reader should re-install the keys and allow the reader to collect payments again.

### Tap to Pay (localmobile)

- Fix: The simulated reader now displays the transaction amount when collecting payments.
- Fix: Prevent the reader from disconnecting when a payment is initiated with NFC disabled in the device settings. Fixes [issue 380](https://github.com/stripe/stripe-terminal-android/issues/380).

## 3.5.0 - 2024-04-09

### Core

- Update: The [`Terminal.collectInputs`](https://stripe.com/docs/terminal/features/collect-inputs) method can now display optional toggles in each input type.
- Update: Added [`SetupIntentParameters.allowedPaymentMethodTypes`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-setup-intent-parameters/-builder/set-allowed-payment-method-types.html).
  - _Note for smart reader integrations, this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.22` or later to be installed on your smart reader._
- Update: If a payment method is not presented after an hour to the reader, payment collection will fail with a [`CARD_READ_TIMED_OUT`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-c-a-r-d_-r-e-a-d_-t-i-m-e-d_-o-u-t/index.html) error. Fixes [issue 374](https://github.com/stripe/stripe-terminal-android/issues/374).
- Update: Enforces that only the PaymentIntent returned by [`Terminal.collectPaymentMethod()`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/collect-payment-method.html) is allowed to be confirmed in [`Terminal.confirmPaymentIntent()`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/confirm-payment-intent.html).
- Fix: Changed target version for classes from Java 11 back down to Java 8.
- Update: The SDK now allows connecting to a mobile reader when installing required updates fail as long as the reader is on a recent software version. The SDK would continue to report failed update installation attempts via [`ReaderListener::onFinishInstallingUpdate`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-listener/on-finish-installing-update.html). The update will be available to be retried using [`Terminal::installAvailableUpdate`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/install-available-update.html). If the update isn't installed with `installAvailableUpdate` the installation will be retried the next time connecting to the reader.

### Tap to Pay (localmobile)

- New: Play audible tones when a card is successfully read or when a card cannot be read during a contactless payment.
- Fix: Fixes an issue where canceling an auto-reconnection attempt consistently fails, keeping the reader connected.
- Fix: Simulated readers will now return the card configured in the [`SimulatorConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-simulator-configuration/index.html). Fixes [issue 432](https://github.com/stripe/stripe-terminal-android/issues/432).

## 3.4.0 - 2024-03-04

### Core

- Update: More descriptive `TerminalException` error messages for operations that fail due to network-related errors.
- Update: Charges created with simulated readers now have additional fields defined in [ReceiptDetails](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-receipt-details/index.html):
  - `ReceiptDetails.applicationPreferredName` varies based on the brand of the selected simulated card, e.g. "VISA Debit/Credit (Classic)"
  - `ReceiptDetails.dedicatedFileName` varies based on card brand, e.g. "A0000000031010"
  - `ReceiptDetails.terminalVerificationResults` is always "0000008000"
- Fix: Formatting on certain fields exposed in `OfflineCardPresentDetails` is now consistent with `CardPresentDetails`
  - `brand` is now always lowercase
  - `expYear` is a four-digit number
- Fix: Offline `PaymentIntent`'s `created` field is now in seconds
- Update: The [`Terminal.collectInputs`](https://stripe.com/docs/terminal/features/collect-inputs) method can now display optional toggles in each form.
- Fix: Fixes a bug where `PaymentIntent::id` was not `null` for `PaymentIntents` created while operating offline with a smart reader.
- Update: Allow `CollectConfiguration::updatePaymentIntent` to be `true` for offline enabled readers when the `PaymentIntent` was created with `CreateConfiguration::offlineBehavior` set to `REQUIRE_ONLINE`.
- Fix: Fixes a rare bug where Bluetooth/USB readers could get in to a state where they would no longer accept payments. Also forces a disconnect and throws [`READER_MISSING_ENCRYPTION_KEYS`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-r-e-a-d-e-r_-m-i-s-s-i-n-g_-e-n-c-r-y-p-t-i-o-n_-k-e-y-s/index.html) when this error is encountered on attempt to collect payment method data. Reconnecting to the reader should re-install the keys.
- Fix: Resolves issue where SDK appears to be stuck when updating M2/Chipper readers from older configs. Fixes [issue 430](https://github.com/stripe/stripe-terminal-android/issues/430).

### Tap to Pay (localmobile)

- New: Added `autoReconnectOnUnexpectedDisconnect` & `localMobileReaderReconnectionListener` to the [`LocalMobileConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-connection-configuration/-local-mobile-connection-configuration/index.html). When enabled, the SDK will attempt to restore connection upon any unexpected disconnect to the local mobile reader. See [Stripe Docs](https://stripe.com/docs/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=tap-to-pay#handling-disconnects) for details.
- Fix: Removed requirement for devices to support NFC at installation time. Fixes [issue 420](https://github.com/stripe/stripe-terminal-android/issues/420).

## 3.3.1 - 2024-02-14

### Core

- Fix: Fixes an issue where calls to `Terminal::initTerminal` fail on certain Android devices with `Offline mode is not available on this device`.

## 3.3.0 - 2024-01-30

### Core

- New: Added a [`Terminal.rebootReader`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/reboot-reader.html) method to restart the connected reader. This method is currently only available for Bluetooth and USB readers.
- New: Added a [`ReaderListener.onDisconnect`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-listener/on-disconnect.html) callback to notify when a Bluetooth or USB reader has been disconnected, and include the reason (if known) for the disconnection.
- New: Support refunding payments with the `PaymentIntent::id`
  - _Note for smart reader integrations, this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.19` or later to be installed on your smart reader._
- Beta: Added a [`Terminal.collectInputs`](https://stripe.com/docs/terminal/features/collect-inputs) method to display forms and collect information from customers. It requires the use of a new `@OptIn` annotation; `@CollectInputs`. Note that this feature is in beta.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com
- Beta: Added support for retrieving and updating reader settings on WisePOS E and Stripe S700 by calling [`Terminal.getReaderSettings`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/get-reader-settings.html) and [`Terminal.setReaderSettings`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/set-reader-settings.html). Accessibility settings are provided at this time, allowing text-to-speech via speakers to be turned on and off as needed.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com
  - _Note: this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.20` or later to be installed on your reader._
- Update: Added `languagePreferences` to [`CardPresentDetails`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-card-present-details/index.html)
  - _Note for smart reader integrations, this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.19` or later to be installed on your smart reader._
- Update: Location services are no longer required to be enabled during [`Terminal.initTerminal`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/-companion/init-terminal.html). Location services will still need to be enabled on the device at the time of reader discovery and when collecting a PaymentIntent, SetupIntent, or Refund, otherwise a [`LOCATION_SERVICES_DISABLED`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-l-o-c-a-t-i-o-n_-s-e-r-v-i-c-e-s_-d-i-s-a-b-l-e-d/index.html) exception will be thrown. Fixes [issue 401](https://github.com/stripe/stripe-terminal-android/issues/401).
- Update: Added a [`DisconnectReason`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-disconnect-reason/index.html) to the [`ReaderReconnectionListener.onReaderReconnectStarted`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-reconnection-listener/on-reader-reconnect-started.html) callback.
- Update: SDKs have been updated to depend on [Kotlin 1.9.10](https://github.com/JetBrains/kotlin/releases/tag/v1.9.10).
- Update: Attempting to connect or use a reader with a critically low battery will result in an automatic disconnection, and a [`READER_BATTERY_CRITICALLY_LOW`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-terminal-exception/-terminal-error-code/-r-e-a-d-e-r_-b-a-t-t-e-r-y_-c-r-i-t-i-c-a-l-l-y_-l-o-w/index.html) exception will be thrown. Fixes [issue 343](https://github.com/stripe/stripe-terminal-android/issues/343).
- Fix: Allow acceptance of Discover cards stored in Apple Pay. Fixes [issue 316](https://github.com/stripe/stripe-terminal-android/issues/316).

### Handoff

- Fix: Invoking [`Terminal.disconnectReader`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/disconnect-reader.html) will no longer trigger a [`TerminalListener.onUnexpectedReaderDisconnect`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-terminal-listener/on-unexpected-reader-disconnect.html) callback.

### Tap to Pay (localmobile)

- New: Localize UX based on device locale.
- New: Increased the minimum API version requirement to 30 (Android 11).

## 3.2.1 - 2023-12-18

### Core
- Fix: Improved response time for detecting reader disconnection during a payment.
- Fix: Updates Proguard rules shipped with the SDK. Fixes [issue 386](https://github.com/stripe/stripe-terminal-android/issues/386).
- Fix: Make `Wallet` serializable. Fixes [issue 408](https://github.com/stripe/stripe-terminal-android/issues/408).

### Tap to Pay (localmobile)
- Fix: Allows localmobile readers to process payments on Android 14 devices and `targetSdkVersion 34`. Fixes [issue 387](https://github.com/stripe/stripe-terminal-android/issues/387).
- Fix: Updated Visa kernel to address Invalid CVV auth declines for first transaction of the day.

## 3.2.0 - 2023-11-15

### Tap to Pay (localmobile)

- New: SetupIntents are now supported when using Tap-to-Pay.
- Fix: Fixes an issue where `Terminal.connectLocalMobileReader` returned a `TerminalErrorCode.NOT_CONNECTED_TO_READER` exception with the message "No active reader" after connecting to a reader object that was previously disconnected. This flow now successfully connects to the reader.

### Core

- Update: Adds `Charge::authorizationCode` to the sdk's [`Charge`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-charge/index.html) model when it is available.
  - _Note for smart reader integrations, this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.18` or later to be installed on your smart reader._
- Update: Added `network` and `wallet` to [`CardPresentDetails`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-card-present-details/index.html).
  - _Note for smart reader integrations, this feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.19` or later to be installed on your smart reader._
- Update: The amount of time a reader can be used offline before needing to be activated online has been reduced to 30 days.
- Fix: Allows USB readers to be discovered on Android 14 devices and `targetSdkVersion 34`. Fixes part of [issue 387](https://github.com/stripe/stripe-terminal-android/issues/387).

## 3.1.1 - 2023-11-03

### Core
- Fix: Allows Bluetooth readers to be discovered on Android 14 devices and `targetSdkVersion 34`. Fixes part of [issue 387](https://github.com/stripe/stripe-terminal-android/issues/387).

## 3.1.0 - 2023-10-10

### Core
- New: Support for operating offline is now available in beta. See the [integration guide](https://stripe.com/docs/terminal/features/operate-offline/overview) to get started.
- Beta: Allow customer-initiated cancellation for PaymentIntent, SetupIntent, and Refund payment method collection with smart readers. See `setEnableCustomerCancellation()` on `CollectConfiguration`, `SetupIntentConfiguration`, and `RefundConfiguration`.
  - If you are interested in joining this beta, please email stripe-terminal-betas@stripe.com
  - _Note: This feature requires [reader software version](https://stripe.com/docs/terminal/readers/bbpos-wisepos-e#reader-software-version) `2.17` or later to be installed on your smart reader._

## 3.0.0 - 2023-09-08

3.0.0 includes breaking changes in both APIs and behavior. See the [migration guide](https://stripe.com/docs/terminal/references/sdk-migration-guide?terminal-sdk-platform=android) for more details.

### Core
- Update: The [`PaymentIntent::id`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-payment-intent/id.html) is now nullable to support creating Payment Intents while offline. This feature is in an invite-only beta. See [Collect payments while offline](https://stripe.com/docs/terminal/features/operate-offline/collect-payments) for details.
- Update: The `minSdkVersion` has been updated to 26. This means that the SDK will no longer support devices running Android 7.1.2 (Nougat) or earlier. Older devices can continue to use the 2.x versions of the SDK while on the maintenance schedule.
- Update: The Android-specific `Parcelable` interface has been replaced with the more Java-generic `Serializable` for all external models.
- Update: [`DiscoveryConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-discovery-configuration/index.html) has been converted to a sealed type, instead of relying on the `DiscoveryMethod` enum to disambiguate different discovery methods.
- Update: Runtime permission checks have been moved from [`Terminal.initTerminal()`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/-companion/init-terminal.html) to [`Terminal.discoverReaders()`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/discover-readers.html).
  - Bluetooth permissions are now only required when discovering readers via [`BluetoothDiscoveryConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-discovery-configuration/-bluetooth-discovery-configuration/index.html).
  - Location permissions will continue to be required for all [`DiscoveryConfigurations`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-discovery-configuration/index.html). Location services will also need to be enabled on the device at the time of discovery.
- Update: `Terminal.readReusableCard` has been removed. This functionality is replaced by [Setup Intents](https://stripe.com/docs/terminal/features/saving-cards/save-cards-directly?terminal-sdk-platform=android).
- Update: `Terminal.processPayment` has been renamed to [`Terminal.confirmPaymentIntent`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/confirm-payment-intent.html).
- Update: `Terminal.processRefund` has been renamed to [`Terminal.confirmRefund`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/confirm-refund.html).
- Update: [`Terminal.collectPaymentMethod`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/collect-payment-method.html) now takes an optional non-null [`CollectConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-collect-configuration/index.html) parameter.
- Update: [`Terminal.collectSetupIntentPaymentMethod`](https://stripe.dev/stripe-terminal-android/v3/core/com.stripe.stripeterminal/-terminal/collect-setup-intent-payment-method.html) now takes an optional non-null [`SetupIntentConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-setup-intent-configuration/index.html) parameter.
- Update: For readers that require updates to be installed upon connecting, [`TerminalListener.onConnectionStatusChange()`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-terminal-listener/on-connection-status-change.html) will now be called with [`CONNECTED`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-connection-status/-c-o-n-n-e-c-t-e-d/index.html) _after_ the updates complete successfully, not before.
- Update: [`TerminalListener.onUnexpectedReaderDisconnect()`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-terminal-listener/on-unexpected-reader-disconnect.html) will be invoked if a command cannot be sent to a smart reader. Previously, this callback was only invoked when a periodic status check failed.
- Update: Deprecated classes and members have been replaced or removed:
  - `CaptureMethod.getManual()` has been removed. Use [`CaptureMethod.MANUAL`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-capture-method/-companion/-manual.html) instead.
  - The `CollectConfiguration` constructor has been removed. Use [`CollectConfiguration.Builder`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-collect-configuration/-builder/index.html) instead.
  - [`CollectConfiguration.moto`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-collect-configuration/moto.html) is no longer mutable.
  - `ConnectConfiguration.registerToLocation` has been removed and replaced with [`ConnectConfiguration.locationId`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-connection-configuration/location-id.html).
  - The `locationId` parameter from the [`HandoffConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-connection-configuration/-handoff-connection-configuration/-handoff-connection-configuration.html) constructor has been removed.
  - `BluetoothReaderListener` and `UsbReaderListener` have been removed and replaced with [`ReaderListener`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.callable/-reader-listener/index.html).
  - `EmvBlob` has been marked as an internal class.
  - `Reader.device` has been removed and replaced with [`Reader.bluetoothDevice`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-reader/bluetooth-device.html) and [`Reader.usbDevice`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-reader/usb-device.html).
  - `Reader.registeredLocation` has been removed and replaced with [`Reader.location`](https://stripe.dev/stripe-terminal-android/v3/external/com.stripe.stripeterminal.external.models/-reader/location.html).
  - `TerminalApplicationDelegate.onTrimMemory()` has been removed. It is automatically managed by the SDK.
  - `CardDetails.fingerprint` and `CardPresentDetails.fingerprint` have been removed from mobile SDKs. You will still be able to access the fingerprint server-side.

## 2.23.4 - 2024-10-24

Please note that Terminal Android SDK v2 has reached its end of support date and will no longer receive necessary support fixes to keep Terminal functional. We strongly encourage you to upgrade your SDK to v3 or higher to avoid any interruption in functionality.

### Core
- Fix: Fixed USB connection issue causing transaction timeouts. Fixes [issue 402](https://github.com/stripe/stripe-terminal-android/issues/402).
- Fix: Addressed an issue where the application could not reconnect to the card reader after being powered on for an extended period. Fixes [issue 443](https://github.com/stripe/stripe-terminal-android/issues/443).
- Fix: Handle OutOfMemoryErrors from corrupted Log files to prevent application crashes. Fixes [issue 464](https://github.com/stripe/stripe-terminal-android/issues/464).

## 2.23.3 - 2023-12-22

### Core
- Fix: Allows Bluetooth and USB readers to be discovered, and localmobile readers to process payments on Android 14 devices and `targetSdkVersion 34`. Fixes [issue 387](https://github.com/stripe/stripe-terminal-android/issues/387).

## 2.23.2 - 2023-10-05

### Handoff
- Fix: [CollectConfiguration.updatePaymentIntent](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.models/-collect-configuration/update-payment-intent.html) now works as expected for handoff mode

## 2.23.1 - 2023-08-25

### Core
- Fix: Internal SDK fixes for error reporting and version reporting.

## 2.23.0 - 2023-08-07

### Core
- Update: SDKs have been updated to depend on [Kotlin 1.8.22](https://github.com/JetBrains/kotlin/releases/tag/v1.8.22).
- Update: Discovery of Bluetooth devices will now fail if Bluetooth is not enabled or available on the device.

## 2.22.0 - 2023-07-07

### Core
- New: [USB connectivity](https://stripe.com/docs/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=usb)
  is now generally available via [`Terminal.connectUsbReader`](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/connect-usb-reader.html)
  for the Stripe Reader M2, BBPOS WisePad 3, and BBPOS Chipper 2X readers.
- Update: `@UsbConnectivity` annotation is no longer required for using USB reader connection features.

## 2.21.1 - 2023-06-12

### Tap to Pay (localmobile)
- Fix: Don't call `TerminalStatusManager::unexpectedDisconnect` when the reader is disconnected intentionally

## 2.21.0 - 2023-06-05

### Core
- Update: SDKs have been updated to depend on [Kotlin 1.8.21](https://kotlinlang.org/docs/whatsnew1821.html).
- Update: `Terminal.retrievePaymentIntent` and `Terminal.retrieveSetupIntent` will no longer be blocking if an existing reader operation is in progress.
- New: Added Simulated Visa US Common Debit test card type: `VISA_US_COMMON_DEBIT`

### Tap to Pay (localmobile)
- Update: Using the production version of the localmobile reader with debuggable applications now fails during discovery
  with a `TerminalErrorCode::LOCAL_MOBILE_DEBUG_NOT_SUPPORTED` error for security and compliance reasons. Developers should
  test and integrate the Tap to Pay on Android SDK with a simulated version of the reader by setting
  `DiscoveryConfiguration.isSimulated` to true.
- Update: Move country validation to the backend to allow for more flexible country support.
- Update: Improve successful tap rate with Google Pay mobile wallets.
- Update: Add device-specific UX support for devices released in the last 6 months and popular Xiaomi devices.
- New: Localize error messages returned from the backend based on device locale.

## 2.20.1 - 2023-05-15

### Tap to Pay (localmobile)
- Fix: Fix an issue causing local declines with Visa/EFTPOS co-branded debit cards.

## 2.20.0 - 2023-05-10

### Core
- Fix: Errors from canceling and creating `PaymentIntents` and `SetupIntents` no longer return a generic "Unexpected null" message on smart readers.
- Fix: `CardDetails` now contains additional fields in [`GeneratedFrom`](https://stripe.com/docs/api/errors#errors-payment_method-card-generated_from) that describe the original `PaymentMethod`.
- Fix: Contactless payments on a BBPOS WisePad 3 taken with `CollectConfiguration.updatePaymentIntent` set to true will no longer take a few minutes to be processed.
- Fix: Reader updates will no longer fail when being performed on devices running Android 7 and earlier.
- New: Added `ReaderDisplayMessage.CARD_REMOVED_TOO_EARLY` sent when a card is removed too early during a contact payment.
- Update: A callback to `TerminalListener::onConnectionStatusChange` will be triggered when connecting to smart readers, with `ConnectionState.CONNECTING`.

### Tap to Pay (localmobile)
- New: Add support for canceling the transaction via the Cancelable returned from `Terminal.collectPaymentMethod`.
- Fix: Fix `LOCAL_MOBILE_DEVICE_TAMPERED` connection failure after an application with backup enabled is uninstalled and reinstalled.
- Update: Enforce device compatibility checks on simulated localmobile reader.

## 2.19.0 - 2023-04-03

### Core
- New: Added `autoReconnectOnUnexpectedDisconnect` & `usbReaderReconnectionListener` to the [`UsbConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.models/-connection-configuration/-usb-connection-configuration/index.html). When enabled, the SDK will attempt to restore connection upon any unexpected disconnect to a USB reader. See [Stripe Docs](https://stripe.com/docs/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=usb#automatic-reconnection) for details.
- New: Added support for simulating an on-reader tip for simulated readers that support on-reader tipping.
- New: Cancel `PaymentIntent` and `SetupIntent` via the SDK when connected to a smart reader by calling [`cancelPaymentIntent`](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/cancel-payment-intent.html) or [`cancelSetupIntent`](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/cancel-setup-intent.html) instead of using your backend.
    - _Note: This feature requires version `2.11.0.24` or later to be installed on your smart reader._
- New: When discovering simulated smart readers, a simulated WisePOS E reader is returned in the results.
- New: Added Simulated Co-branded Eftpos card types: `EFTPOS_AU_VISA_DEBIT` and `EFTPOS_AU_DEBIT_MASTERCARD`
- Update: Deprecated [`BluetoothReaderReconnectionListener`](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.callable/-bluetooth-reader-reconnection-listener/index.html) and replaced with [`ReaderReconnectionListener`](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.callable/-reader-reconnection-listener/index.html).
- Update: SDKs have been updated to depend on [Kotlin 1.8.10](https://kotlinlang.org/docs/whatsnew18.html).
- Fix: On-reader tips with BBPOS WisePad 3 now returns 0 [Amount](https://stripe.com/docs/api/payment_intents/object#payment_intent_object-amount_details-tip) when no tip is selected.
- Fix: Fixed a regression with creating a `PaymentIntent` in handoff mode when running on a device with an older version of the reader app.

### Tap to Pay (localmobile)
- Fix: Fix an issue for some American Express cards to improve client-side acceptance rates.
- New: Add beta support for accepting transactions in France, Ireland, and Germany.
- Update: Add new [TLS certificates](https://stripe.com/docs/tls-certificates) used by SDK with Stripe
  backend for certificate pinning.

## 2.18.1 - 2023-03-15

### Core
- Fix: `requestedPriority` is no longer dropped when performing a contactless tipping transaction with the WisePad 3.

### Tap to Pay (localmobile)
- Fix: Fix a crash that occurs when accepting MasterCard payments in minified applications:
  > java.lang.NoSuchMethodError: No virtual method getCurrency()Lcom/neovisionaries/i18n/CurrencyCode
- New: Add `Terminal.supportsReadersOfType` support to allow runtime checking of device hardware compatibility.
- New: Add simulator support. Use by setting `DiscoveryConfiguration.isSimulated` to true during reader discovery.
- Update: Increase minimum required Android OS version from 9 to 10 to comply with requirements to only
  allow collecting payments on currently supported versions of Android OS.
- Update: Reduce time taken to discover the Tap to Pay on Android reader by ~75%.

## 2.18.0 - 2023-03-06

### Core
- New: Create `PaymentIntent` and `SetupIntent` via the SDK when connected to a smart reader by calling [`createPaymentIntent`](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/create-payment-intent.html) or [`createSetupIntent`](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/create-setup-intent.html) instead of using your backend.
    - _Note: This feature requires version `2.11.0.0` or later to be installed on your smart reader._

## 2.17.1 - 2023-02-06

### Core
- Update: Move internal implementation classes to be private, so they are not visible to users. No functional changes.

### Tap to Pay (localmobile)
- Update: Improve `TerminalException.errorMessage` returned by the localmobile reader.
- Update: Significantly improve UX loading time.
- Fix: Fix gray screen that would display for up to a few seconds before UX appeared.
- Update: Refresh UX and add device-specific UX support for many devices.
- Update: Add new [TLS certificates](https://stripe.com/docs/tls-certificates) used by SDK with Stripe
  backend for certificate pinning.

## 2.17.0 - 2023-01-30

### Core
- New: `CardPresentDetails.incrementalAuthorizationStatus` indicates whether incremental authorizations are supported or not after the `PaymentIntent` has been confirmed.
- New: Statement descriptor suffix field added to `PaymentIntentParameters`, `PaymentIntent`, and `Charge`.
- New: Calculated statement descriptor field added to `Charge`.
- Update: Removed `Terminal.connectEmbeddedReader` method. It's meant only to be used internally by Stripe.
- Update: Internal refactor of our transaction state machine to increase observability for all readers.
- Fix: Don't log error when failing to retrieve serial number on API 29 and up. Fixes [issue 266](https://github.com/stripe/stripe-terminal-android/issues/266)
- Fix: Connecting to a reader via USB no longer starts a second application process.
- Fix: Fixed an issue where we weren't always resuming polling for mPOS battery status and location changes when the app is brought into the foreground.
- Fix: Don't crash when cancelling an intent after losing connection with a smart reader. Fixes [issue 275](https://github.com/stripe/stripe-terminal-android/issues/275)
- Fix: Fixed a bug with handling `captureMethod` and `setupFutureUsage` when creating a `PaymentIntent` in handoff integration mode.

### Tap to Pay (localmobile)
- Update: The `stripeterminal-localmobile` artifact will no longer automatically opt in to allow cleartext network connections to `localhost`.

## 2.16.0 - 2022-11-21
- New: Added support for creating Payment Intents with `CardPresentCaptureMethod.ManualPreferred` capture method set on the `CardPresentParameters`.
- Fix: Fixed an issue where cancelling discovery for USB readers may have left discovery broken until app restart.
- Update: Internal refactor of our transaction state machine to increase observability for Chipper 2X and Stripe M2 readers.

## 2.15.0 - 2022-10-31
- Fix: Corrected an incorrect property signature for `CaptureMethod.Manual` in java applications.
- Fix: Example apps now properly cancel payment intents created for smart readers. Requires a [backend change](https://github.com/stripe/example-terminal-backend/pull/42).
- Update: You can see the tip amount through the [`PaymentIntent`](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.models/-payment-intent/index.html) object in the [processPayment](https://stripe.dev/stripe-terminal-android/v2/core/com.stripe.stripeterminal/-terminal/process-payment.html) callback. Fixes [issue 228](https://github.com/stripe/stripe-terminal-android/issues/228)
- New: Added a `TippingConfiguration` object to be used to specify a custom amount for percentage based tip calculations. See [Tip-eligible amounts](https://stripe.com/docs/terminal/features/collecting-tips/on-reader#tip-eligible) for details.

## 2.14.0 - 2022-10-03
- Fix: `collectPaymentMethod` can now be called more than once, with or without an explicit cancel call. Fixes [issue 241](https://github.com/stripe/stripe-terminal-android/issues/241)

## 2.13.1 - 2022-09-21
- Fix: Corrected an issue causing incorrect currency displays on readers and causing Interac tap payments to be redirected to insert card. Fixes [issue 259](https://github.com/stripe/stripe-terminal-android/issues/259)

## 2.13.0 - 2022-08-29
**Note: This version contains an issue with currency displays and contactless Interac payments. Please use or migrate to 2.13.1 as soon as possible**

- Fix: Collecting a payment method now returns before card is removed for all reader types.
- New: Added a `PaymentIntentStatus` to represent when a `PaymentIntent` has been created and is being processed. Fixes [issue 236](https://github.com/stripe/stripe-terminal-android/issues/236)
- New: `ReaderInputOptions` now contains a list of currently available input options. Fixes [issue 248](https://github.com/stripe/stripe-terminal-android/issues/248).
- New: Trim quotes and spaces out of URL arguments in example app. Closes [PR 252](https://github.com/stripe/stripe-terminal-android/pull/252).

## 2.12.0 - 2022-07-25

- Update: @OnReaderTips annotation is no longer required for using the on-reader tipping feature
- New: Added `autoReconnectOnUnexpectedDisconnect` & `bluetoothReaderReconnectionListener` to the
  [`BluetoothConnectionConfiguration`](https://stripe.dev/stripe-terminal-android/v2/external/com.stripe.stripeterminal.external.models/-connection-configuration/-bluetooth-connection-configuration/index.html).
  When enabled, the SDK will attempt to restore connection upon any unexpected disconnect to a reader. See [Stripe Doc](https://stripe.com/docs/terminal/payments/connect-reader?terminal-sdk-platform=android&reader-type=bluetooth#automatic-reconnection) for details.
- Fix: Fixed a `java.security.ProviderException` with message "Keystore operation failed" when calling `Terminal.initTerminal` for some Android devices.

## 2.11.0 - 2022-06-27

- Beta: Add ability to specify capture method when creating a PaymentIntent via the SDK.

## 2.10.2 - 2022-06-15

- Fix: Fixed a crash for devices running Android 7.1 and lower. See [issue 234](https://github.com/stripe/stripe-terminal-android/issues/234) for details.

## 2.10.0 - 2022-05-23

- New: Added currency characters to WisePad 3 display. See [issue 147](https://github.com/stripe/stripe-terminal-android/issues/147) for details.
- New: Refunds can now be collected when using a simulated reader. See [issue 226](https://github.com/stripe/stripe-terminal-android/issues/226) for details.
- Update: When connecting to smart readers, the SDK uses an embedded DNS to resolve reader IP
  addresses. This resolves [an error](https://support.stripe.com/questions/the-stripe-terminal-sdk-is-encountering-dns-errors-when-connecting-to-an-internet-reader) experienced by users of some DNS providers.
- Fix: Resolved `USB_PERMISSION_DENIED` error after granting permission. See [issue 231](https://github.com/stripe/stripe-terminal-android/issues/231) for details.

## 2.9.0 - 2022-04-25

- New: `onBatteryLevelUpdate` callback in `ReaderListener` is now triggered when connected to a simulated Bluetooth or USB reader.
- Fix: Resolved app crashes caused by `com.google.crypto.tink`. See [issue 222](https://github.com/stripe/stripe-terminal-android/issues/222) for details.

## 2.8.1 - 2022-04-15

- Fix: Reset cached tip amount before collecting payment to fix an issue with on-reader tipping beta for WP3 readers. Note that WPE readers are not affected by this bug.
  This issue manifests if a payment is collected with tipping enabled and subsequently a payment is collected without tipping enabled
  while the POS app is still alive. The payment without tipping enabled would use the cached tip amount.
  See [issue 224](https://github.com/stripe/stripe-terminal-android/issues/224)

## 2.8.0 - 2022-03-28

- Beta: Incremental or extended authorization can be requested with `CardPresentParameters` and
  `PaymentMethodOptionsParameters` objects. See [extended auhorizations](https://stripe.com/docs/terminal/features/extended-authorizations#authorization-validity) and [incremental authorizations](https://stripe.com/docs/terminal/features/incremental-authorizations)
- Beta: USB connectivity is now available via `Terminal.connectUsbReader` for M2 reader. Note that this API isn't
  finalized and may be changed. As a result, it requires use of a new `@OptIn` annotation; `@UsbConnectivity`.

## 2.7.1 - 2022-03-21

- Fix: Resolved an issue causing the SDK to become unresponsive during payment collection.

## 2.7.0 - 2022-02-28

- New: `CollectConfiguration` object to provide an option to skip tipping when
  calling `Terminal.collectPaymentMethod`. It requires the use of a new `@OptIn`
  annotation; `@OnReaderTips`. See
  [Collect on-reader tips](https://stripe.com/docs/terminal/features/collecting-tips/on-reader)
  for details. Note that on-reader tips is in beta.
- New: Added `onBatteryLevelUpdate` callback in `ReaderListener` both for Bluetooth and USB readers when connected.
  It reports battery info for every 10 minutes. See [issue 199](https://github.com/stripe/stripe-terminal-android/issues/199)
- New: The Example apps can now connect to smart readers. See [issue 174](https://github.com/stripe/stripe-terminal-android/issues/174) for details.
- Fix: Removed Android 12 Bluetooth permissions from the Android manifest. This
  fixes a Bluetooth-related permissions exception that was happening on Android
  12 devices when the application did not explicitly request the permissions.
- Fix: `ReaderListener.onReportLowBatteryWarning` can now be invoked during connect. See [issue 175](https://github.com/stripe/stripe-terminal-android/issues/175) for details.
- Beta: USB connectivity is now available via `Terminal.connectUsbReader` for Chipper and WP3 readers. Note that this API isn't
  finalized and may be changed. As a result, it requires use of a new `@OptIn` annotation;
  `@UsbConnectivity`.

## 2.6.0 - 2022-01-24

- Fix: Resolved an issue where connecting to a WP3 immediately after an M2 can cause update failures.
- Fix: Stripe M2 Bluetooth pairing dialog is no longer displayed twice.
- Fix: Resolved NullPointerException thrown when `BluetoothDevice.name` isn't available during discovery. See [issue 196](https://github.com/stripe/stripe-terminal-android/issues/196) for details.
- Fix: Resolved an issue with Gson not being included as an explicit dependency. See [issue 188](https://github.com/stripe/stripe-terminal-android/issues/188) for details.
- Fix: Updated R8 keep rules to resolve an issue where Stripe M2 readers would fail to connect with minification enabled.
- Fix: Added Bluetooth scan rate limiting to avoid Android SDK silently failing when the scan rate limit is exceeded.
- Update: Added Bluetooth scan error handling and retries when scans fail due to `ScanCallback.SCAN_FAILED_OUT_OF_HARDWARE_RESOURCES` and `ScanCallback.SCAN_FAILED_SCANNING_TOO_FREQUENTLY`.
- Fix: Resolved an issue where errors thrown by the BBPOS SDK during Bluetooth reader updates can cause a deadlock and break future discovery attempts.

## 2.5.2 - 2021-11-22

- Fix: Calling `discoverReaders` with `DiscoveryMethod.BLUETOOTH_SCAN` returns local Bluetooth readers regardless of whether or not the SDK has internet connectivity.
- Fix: Manual transaction cancellation during online processing now works as expected. See [issue 181](https://github.com/stripe/stripe-terminal-android/issues/181) for details.
- Fix: Pre-dipping immediately after connecting to a Bluetooth reader now works as expected. See [issue 182](https://github.com/stripe/stripe-terminal-android/issues/182) for details.

## 2.5.1 - 2021-11-16

- Fix: Pre-dipping following a cancelled transaction now works as expected. See [issue 179](https://github.com/stripe/stripe-terminal-android/issues/179) for details.

## 2.5.0 - 2021-11-15

- Fix: Pre-dipping now works as expected with Chippers. See [issue 173](https://github.com/stripe/stripe-terminal-android/issues/173) for details.
- Fix: Failure to issue a card-present refund will now invoke error callbacks properly.

## 2.4.1 - 2021-10-25

- Fix: Removed Android 12 Bluetooth permissions. See [issue 171](https://github.com/stripe/stripe-terminal-android/issues/171) for details.

## 2.4.0 - 2021-10-21

- New: Strong Customer Authentication (SCA) support was added for smart readers.
- Update: EMV online processing timeout increased from 15s to 30s. Note that this timeout isn't
  used by Chipper devices.
- Remove: Remove Machine Driven Registration. It's been moved to the DeviceManagementSDK.
- Fix: Amex cards no longer decline when used via Apple Pay. See [issue 166](https://github.com/stripe/stripe-terminal-android/issues/166) for details.

## 2.3.1 - 2021-09-22

- Fix: Resolved an issue with class loading in the SDK

## 2.3.0 - 2021-09-21

**Note**: This release has an issue with loading internal classes and should not be used. Update to 2.3.1 instead.

- Fix: Resolved issue that led to some optional reader updates being incorrectly marked as required.

- Fix: Removed `ClassNotFoundException: com.stripe.cots.CotsAdapterProvider` stacktrace on SDK
  initialization. See [issue 155](https://github.com/stripe/stripe-terminal-android/issues/155) for details.

- New: Use `retrieveSetupIntent` to get any SetupIntents that were created outside of your app.

- Update: fields in the `Reader` class have been added/removed. All newly added fields correspond to the same values
  returned by the [Stripe API](https://stripe.com/docs/api/terminal/readers/object)
    - Added `id`, `networkStatus`, `label`, `baseUrl`, `ipAddress`, `livemode`
    - Removed `ipReader`, `cotsDescriptor`

## 2.2.0 - 2021-08-23

- Fix: Resolved intermittent unexpected token invalidation errors when using simlated
  readers, and when a connected reader is left idle for a long period of time prior to completing a transaction.

- Fix: Duplicate class conflict with Firebase and other libraries that use `protobuf-javalite` resolved.
  See [issue 135](https://github.com/stripe/stripe-terminal-android/issues/135) for details.

- New: [Setup Future Usage](https://stripe.com/docs/api/payment_intents/create#create_payment_intent-setup_future_usage)
  field added to `PaymentIntentParameters`.

- Fix: When using a simulated BBPOS reader, starting, cancelling, and restarting an update now works as expected.

- Update: Location updates are now only requested when the application consuming the SDK is foregrounded.

- Fix: throw `TerminalException` if `processPayment` gets a success HTTP request (code=200) but with
  `lastPaymentError` being non-null, since it's also a form of decline.

- Update: we will use more precise and consistent `TerminalErrorCode` and error messages for failures of all confirmation operations,
  including processRefund, processPayment, confirmSetupIntent. Specifically,
  For `TerminalErrorCode`:
    - Use `UNSUPPORTED_SDK` if stripe server declined with `terminal_unsupported_sdk_version`.
    - Use `UNSUPPORTED_READER_VERSION` if stripe server declined with `terminal_unsupported_reader_version`.
    - Use `API_SESSION_EXPIRED` if stripe server declined with `api_key_expired`.
    - Use new enum code `STRIPE_API_CONNECTION_ERROR` for general internet connection failures or timeouts.
    - Use `DECLINED_BY_STRIPE_API` for other failures with decode-able responses.
      Comparing to in the past we:
    - Used `STRIPE_API_ERROR` for internet connection failures and all failures with decode-able responses for processRefund.
    - Used `DECLINED_BY_STRIPE_API` for internet connection failures and all failures with decode-able responses for processPayment.
    - Used `DECLINED_BY_STRIPE_API` for internet connection failures and all failures with decode-able responses for confirmSetupIntent.
      What's unchanged:
    - Use `STRIPE_API_RESPONSE_DECODING_ERROR` if SDK fails to decode response from Stripe service.
      For error messages:
    - Use "Could not connect  to Stripe. Please retry." for general connection errors, timeouts.
    - Use the message sent from server.
      Comparing to in the past we:
    - Always used "Stripe API error".

- Update: When discovering readers in our handoff integration mode, `discoverReaders` will only return a
  reader if it has been registered. If the current reader has not been registered, `discoverReaders`
  will return an empty list of readers.

- Fix: Each of the Terminal SDK AARs now contain keep rules. This allows you to enable Proguard/R8
  minification without configuring your own keep rules. See [issue 142](https://github.com/stripe/stripe-terminal-android/issues/142) for details.

- New: Added `generateRegistrationCode` for generating a smart reader registration code without human
  intervention. Note that this functionality is only available when the SDK is running directly on a
  smart reader device.

- New: Support displaying transaction information on-screen for smart readers using
  `Terminal.setReaderDisplay` and `Terminal.clearReaderDisplay`.

- New: `Cart` and `CartLineItem` classes have been added to hold transaction
  information used for setting the reader display

## 2.1.0 - 2021-08-02

- New: Added `STRIPE_M2` to `DeviceType`. This reader is in beta testing and
  not yet generally available.

## 2.0.0 - 2021-06-23

### Summary

The Stripe Terminal Android SDK has been updated to support new readers, global
payment processing, and enhanced connectivity and update behavior. To support
this new functionality, we’ve made a number of changes, some of which are
backwards-incompatible with the current Stripe Terminal Mobile SDKs.

If you’re upgrading from a 1.x release, here’s what you need to know:

- Connecting to a reader has changed.
- We now support using
  [locations](https://stripe.com/docs/api/terminal/locations) with Bluetooth
  readers like the Chipper 2X or WisePad 3.
- Use of locations is now required.
- In some cases, Stripe might need to push an update to readers for security or
  compliance reasons; your integration must now support a new optional /
  required update flow.

For upgrading an integration from an older release, see our [SDK migration
guide](https://stripe.com/docs/terminal/sdk-migration-guide)

### Connecting to a reader

`connectReader` has been split into two separate methods: `connectBluetoothReader` and `connectInternetReader`.

#### `connectBluetoothReader`

connectBluetoothReader should be used to connect to any Bluetooth reader like the BBPOS WisePad 3 and BBPOS Chipper 2X BT.

- `connectBluetoothReader` requires providing a new `BluetoothReaderListener`
  which is used to report all reader events.
- The `onReportReaderEvent` and `onReportLowBatteryWarning` methods have been
  moved from the `TerminalListener` to the `BluetoothReaderListener`.
- `ReaderDisplayListener` has been removed and the `onRequestReaderInput` and
  `onRequestReaderDisplayMessage` methods have been moved to the
  `BluetoothReaderListener`.
- `ReaderSoftwareUpdateListener` has been removed, and the
  `BluetoothReaderListener` is used for communicating to your app about updates
  for the reader.

See [Updating reader software: Required
updates](https://stripe.com/docs/terminal/readers/bbpos-chipper2xbt#required-updates)
for more details.

#### `connectInternetReader`

`connectInternetReader` should be used to connect to Internet connected
countertop readers like the Verifone P400 or the BBPOS WisePOS E. There are no
changes required between `connectReader` and `connectInternetReader` for your
countertop reader integration.

## Bluetooth reader updates

The `checkForUpdate` method has been removed. The Stripe Terminal SDK now
checks for required and optional updates during reader connection.

Required update installation is reported to the new `BluetoothReaderListener`
with the `onStartInstallingUpdate` method. Progress will be reported to that
same delegate with `onReportReaderSoftwareUpdateProgress`. When the
installation of the required update finishes the delegate will receive the
`onFinishInstallingUpdate`.

For more information about implementing reader updates, see [Updating reader
software](https://stripe.com/docs/terminal/readers/bbpos-chipper2xbt#updating-reader-software)
and [simulated reader
updates](https://site-admin.stripe.com/docs/terminal/testing#simulated-reader-updates).


## Bluetooth reader locations

Like smart readers, Bluetooth readers must now be registered to
[Locations](https://stripe.com/docs/api/terminal/locations). Registering your
Bluetooth readers to a location ensures that the readers install the proper
regional configurations and are properly grouped on your account.

To register the reader to a location, create and use a
`BluetoothConnectionConfiguration` object with the locationId set accordingly,
and pass that object in when calling `Terminal.connectBluetoothReader`.

When discovering readers that have already been registered to a location, those
reader objects will have a valid `locationId` property during discovery. If it
makes sense for your application, you can pass that locationId from the
discovered `Reader` object into the `BluetoothConnectionConfiguration`
initializer to keep that reader registered to the same location. This is the
pattern we recommend when discovering and connecting to simulated Bluetooth
readers, which are now automatically registered to a mock location.

When connecting to a reader, you may want to display a list of Locations in
your app. To enable this, the SDK provides the `Terminal.listLocations` method
that takes the same parameters as the [List all
Locations](https://stripe.com/docs/api/terminal/locations/list) API endpoint.
You may want to adjust your connection flow to allow users to pick a location
before they select a reader, should they want to switch that reader's location
manually.

## Detailed changes

- `installUpdate` has been replaced by a no-argument `installAvailableUpdate`
  method, which installs the update stored on the connected reader's
  `availableUpdate`.
- Incremental updates are now treated the same as required updates, resulting in the following
  changes:
    - Removed `UPDATING` from `ConnectionStatus`. All updates are now exclusively communicated via the
      `BluetoothReaderListener`. Required updates that are installed while connecting to a reader will
      be performed while the `ConnectionStatus` is `CONNECTING`.
    - All required reader software updates now report
      `BluetoothReaderListener.onStartInstallingUpdate` and the `Cancelable` provided is now
      nullable. When an incremental-only change is announced, the `Cancelable` will be null since
      these incremental changes are required and cannot be canceled.
    - `ReaderSoftwareUpdate` now has a `components` property that can be used to determine the changes
      that will be applied with this update. `version` can still be used to identify the specific
      firmware, config, and keys that will be installed with the update.
    - On `SimulateReaderUpdate`, replaced `REQUIRED_INCREMENTAL` `REQUIRED_FULL` with `REQUIRED` since
      these update types now behave the same.
- We have changed our packaging for models and callables:
    - Models have been moved from `com.stripe.stripeterminal.model` to
      `com.stripe.stripeterminal.external.models`.
    - Callables have been moved from `com.stripe.stripeterminal.callable` to
      `com.stripe.stripeterminal.external.callable`.
- Replaced `TerminalLifecycleObserver` with `TerminalApplicationDelegate`. Users now must invoke
  `TerminalApplicationDelegate.onCreate` and `TerminalApplicationDelegate.onTrimMemory` from their
  applications.
- Fixed `BluetoothReaderListener.onReportReaderEvent` to properly report card insertion & removal
  events.
- Updated amount types from `Int` to `Long` for the following fields:
    - `PaymentIntent.amount`, `PaymentIntent.amountCapturable`, `PaymentIntent.amountReceived`, &
      `PaymentIntent.applicationFeeAmount`
    - `PaymentIntentParameters.amount` & `PaymentIntentParameters.applicationFeeAmount`
    - `Charge.amount`, `Charge.amountRefunded`, & `Charge.applicationFeeAmount`
    - `RefundParameters.amount`
    - `Refund.amount`
    - `SingleUseMandate.amount`
- Renamed error code `PAYMENT_DECLINED_BY_STRIPE_API` to `DECLINED_BY_STRIPE_API`
- Renamed error code `PAYMENT_DECLINED_BY_READER` to `DECLINED_BY_READER`
- When a reader unexpectedly disconnects during an operation, we swapped the callback order for
  `TerminalListener.onUnexpectedReaderDisconnect` and `Callback.onFailure`. Now,
  `Callback.onFailure` will be called first and `TerminalListener.onUnexpectedReaderDisconnect` will
  be called second. This fixes a bug where we incorrectly failed any new operation started within
  the context of a `TerminalListener.onUnexpectedReaderDisconnect` callback.

## New features

- Invite only: Added support for creating SetupIntents with the WisePad 3.
- Added support for Interac transactions and refunds
- Added support for setting a `SimulatedCard` on the `SimulatorConfiguration`
  object, allowing simulation of different card brands and decline types
- Added support for the P400 in the U.S.

## 1.0.22 - 2021-06-15
- Bump vendor SDK

## 1.0.18 - 2021-03-23
- Fix [issue 128](https://github.com/stripe/stripe-terminal-android/issues/128) by upgrading and
  unshading OkHTTP to version 4.7.2 in the SDK.

## 1.0.17 - 2020-05-29
- Fix [issue 109](https://github.com/stripe/stripe-terminal-android/issues/109)

## 1.0.15 - 2020-04-06
- Fix [issue 99](https://github.com/stripe/stripe-terminal-android/issues/99)
- Fix [issue 103](https://github.com/stripe/stripe-terminal-android/issues/103)
- Fix EventFragment in Java example app showing empty screen
- Fix UpdateReaderFragment in Java example app showing empty screen

## 1.0.14 - 2020-03-27
- Fix [bug](https://github.com/stripe/stripe-terminal-android/issues/73) where Android Studio cannot find `stripeterminal` classes

## 1.0.13 - 2020-03-23
- Remove extraneous imports in our sample Java app
- Remove unnecessary tests in both our example apps

## 1.0.12 - 2020-03-16
- No changes relative to 1.0.11

## 1.0.11 - 2020-03-16
- Change .aar name, but no external user changes since 1.0.9

## 1.0.10 - 2020-03-16
- No change relative to 1.0.9

## 1.0.9 - 2020-03-16
- Fixes a bug when launching the example app with location turned off would crash on start
- Updated gradle dependencies for various libraries
- Introduce `cardholder_name` as part of `CardPresentDetails`

## 1.0.8 - 2020-01-31
- Fixes Retrofit absolute path [bug](https://github.com/stripe/stripe-terminal-android/issues/82)

## 1.0.7 - 2020-01-30
- No changes relative to 1.0.2; we've migrated our deploy process internally, and this was a no-op deploy to test the new publishing mechanism

## 1.0.6 - 2020-01-30
- No changes relative to 1.0.2; we've migrated our deploy process internally, and this was a no-op deploy to test the new publishing mechanism

## 1.0.2 - 2020-01-21
- Update gradle dependencies to work on latest gradle plugin
- Example apps (databinding specifically) now compile on latest gradle plugin
- Minor polish for multi-activity apps' lifecycle automatic cleanup

## 1.0.1 - 2019-11-12
- Fixed race condition in multi-activity apps that could lead to DB exception

## 1.0.0 - 2019-10-22
- Fixed timeout functionality in `discoverReaders`

## 1.0.0-rc2 - 2019-10-03
**Made SDK compatible with React Native**
The Stripe Terminal Android SDK uses OkHttp 4.x, while React Native uses 3.x, which was causing a
collision. This release hides our use of OkHttp, so React Native should no longer cause problems.

## 1.0.0-rc1 - 2019-09-09
**Switched to BLE for reader discovery**
This should speed up discovery times slightly, and will prevent some edge cases where the user has
connected to the reader via their device's settings menu, since BLE devices aren't able to connect
from that menu.

**Made the SDK lifecycle aware**
We've made the SDK lifecycle aware so that we can optimize resource use according to what stage of
life the app is in. This change will also give us more debugging info for any future issues.
NOTE: With this change, you'll need to register our lifecycle observer in a few of your
`Application` subclass' methods. See [the installation guide](https://github.com/stripe/stripe-terminal-android#installation)
for more information.

**Added a static `isInitialized` method to `Terminal`**
This can be used to check if there's an existing Terminal object before calling `getInstance`.

**Other changes**
- Made all user-facing objects Parcelable
- Reorganized SDK into packages, so you might need to update your imports
