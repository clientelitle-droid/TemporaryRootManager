# Verified device profile

User-confirmed device information:
- Commercial model: Motorola moto g15
- Hardware model: XT2521-2
- Android: 15
- Software channel shown in Settings: opencl
- Build number: VVTAS35.51-158-2
- Device codename reported by public firmware references: lamu

## Firmware matching note
A third-party firmware catalogue lists the exact build string VVTAS35.51-158-2 for XT2521-2 / LAMU as Brazil RETBR. This is a useful match clue, not proof that the installed phone is on RETBR: the user's Settings screen reports software channel "opencl". The channel/build discrepancy must be resolved using read-only device properties and the full build fingerprint before selecting any stock firmware.

## Safety gates
- Do not flash RETBR, RETEU, RETIN, RETJP or another regional package solely because its build string looks similar.
- Do not assume an unlock exploit documented for XT2521-3 or XT2521-5 applies to XT2521-2.
- Do not write boot, init_boot, vendor_boot, vbmeta, super, system, vendor or product partitions until exact firmware identity, bootloader state, partition map, image hashes and a tested recovery route are established.
- Keep system-image modification disabled in the app until those checks pass.
- Root detection and per-user package management remain separate from bootloader unlocking and system-image writing.

## Evidence to collect next (read-only)
1. Full Build fingerprint and incremental version from the app's diagnostics.
2. Android security patch level.
3. Bootloader state from Android/fastboot status (no unlock command).
4. Whether OEM unlocking is available in Developer options; availability is not proof that unlocking is permitted by Motorola.
5. Exact software channel reported by Android properties/fastboot, compared with Settings.
