# NetOps Terminal — Offline Edition

An Android ISP/NOC utility source project. The app is designed to work without Gmail, Firebase, Google Drive, a cloud account, or an application backend.

## Included

- Local device inventory saved on the Android device (SharedPreferences JSON).
- Device types: router, switch, OLT, server, POP and other.
- User-defined groups / POP labels.
- Dashboard counters for total, currently checked online and offline devices.
- On-demand TCP reachability checks against each device's management port, including measured connection latency.
- SSH and Telnet terminal sessions with multiple session tabs (up to 24 concurrent sessions in the session manager).
- Quick command chips for common MikroTik, Cisco, Huawei/OLT and Linux workflows.
- Passwords are requested when connecting and are deliberately not saved in the device inventory.

## Important technical boundaries

1. **Offline means local-first, not network-isolated.** The app needs LAN/WAN connectivity to reach routers and servers. It does not need an internet cloud service for its own inventory and settings.
2. **Monitoring is on-demand.** The current monitor tests TCP reachability on the configured management port. It is not ICMP ping, SNMP polling, MikroTik RouterOS API telemetry, interface graphs, or a 24/7 remote monitoring platform.
3. **Android background limits apply.** The app cannot monitor continuously when the phone is powered off, disconnected, or the OS suspends it. Continuous NOC monitoring needs an always-on server/agent.
4. **SSH host-key verification is strict.** The starter SSH transport uses JSch strict host-key checking. A production host-key enrollment/known-hosts screen is still needed before first-time SSH connections will work reliably with unknown devices. Do not disable host-key verification on production devices just to bypass this.
5. **Credentials.** Passwords are not persisted in the inventory. SSH credentials are entered for each connection. Telnet is unencrypted and should be avoided where SSH is available.
6. **No full xterm emulator.** The terminal is a basic interactive shell view; advanced VT100/xterm rendering, SFTP, SSH key management, serial console, and vendor-specific terminal emulation are not included.

## Build

- Android Studio (current stable)
- JDK 17
- Android SDK Platform 35
- Gradle 8.9 or compatible with Android Gradle Plugin 8.7.3

Open this folder in Android Studio and allow Gradle to resolve the declared Android/Compose/JSch/Commons-Net dependencies. The app itself has no cloud-service dependency. Internet access may still be needed once to download build dependencies.

The GitHub Actions workflow builds `:app:assembleDebug` when pushed to GitHub. The APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Network access

The app requires `INTERNET` permission to connect to devices. Add only devices you are authorized to administer. For best security, use SSH over a trusted management network or VPN; do not expose device management ports publicly.
