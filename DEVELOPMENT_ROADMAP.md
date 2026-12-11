# Offline Edition status

## Implemented in this source package
- Local inventory persistence (device metadata only; no passwords).
- Device type and group/POP classification.
- Dashboard counters based on latest manual TCP checks.
- On-demand TCP port reachability and latency.
- SSH/Telnet interactive sessions and multiple session tabs.
- Quick command chips.
- GitHub Actions debug-build workflow.

## Not implemented / future work
- SNMP polling (v1/v2c/v3), interface counters and traffic charts.
- MikroTik RouterOS API client and vendor-specific telemetry.
- ICMP diagnostics and traceroute.
- Background worker with Android foreground-service controls and alert notifications.
- Always-on monitoring server/agent for true 24/7 availability.
- SSH known-host enrollment UI, public/private key authentication, SFTP, terminal resize and full xterm emulation.
- Local database migration to Room, encrypted export/import and backup/restore.

## Release checklist
- Build and run on a physical Android device.
- Test SSH host-key enrollment and Telnet prompt behavior against lab devices.
- Test on Android 10 through current Android versions.
- Add automated unit/UI tests and security review before production deployment.
