# Roadmap

## 0.2.0 — Diagnostics and guarded package tools
- [x] Device and firmware read-only diagnostics.
- [x] Explicit root availability check.
- [x] Package inventory and search.
- [x] Guarded per-user removal/restoration for system packages.
- [x] Export inventory to a user-selected destination (including microSD).
- [x] Basic network, battery and app-memory diagnostics.

## Next
- [ ] Verify package state after each root operation and persist an operation journal.
- [ ] Add Android cell-info diagnostics with runtime permission flow and OEM limitations.
- [ ] Add real backup/restore of selected package APKs where access and licensing allow.
- [ ] Add battery temperature/charging diagnostics and historical sampling without persistent service.
- [ ] Device-specific recovery validation and boot/AVB/partition checks.
- [ ] System-image changes remain disabled until exact Moto G15 SKU and firmware are verified and a tested recovery path exists.
