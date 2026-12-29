# HONOR 400 Lite compatibility notes

Target device: HONOR 400 Lite, model commonly identified as ABR-NX1. The initial product software was Android 15 / MagicOS 9; the user reports that their device is now on MagicOS 10. The exact Android API level on the user's current firmware has not been independently confirmed.

This project compiles against API 35 and uses public Android APIs: `SYSTEM_ALERT_WINDOW`, `TYPE_APPLICATION_OVERLAY`, `UsageStatsManager`, `TileService`, DataStore, and a `specialUse` foreground service declaration. It does not use Samsung APIs, root, Accessibility Service, or screen capture.

MagicOS may apply vendor-specific background launch and battery restrictions. Overlay permission availability and foreground service behavior must be verified on the actual device. The automatic app monitor uses Usage Access and periodic foreground-event polling; it is best-effort.

Software overlay dimming cannot physically change display viewing angles. Blur of arbitrary third-party app content is not implemented because ordinary Android apps do not have a supported API for that.

Release validation checklist: install, grant/revoke overlay access, repeated ON/OFF, lock/unlock, rotate, QS tile toggle, notification STOP, Usage Access granted/denied, selected-app transitions, battery saver, MagicOS app launch restrictions, and secure/banking screens.
