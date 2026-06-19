# Yingyue Project Detection Runbook

Latest release checks:

- `.\tools\verify-latest-photo-pickup-real-oss-summary.ps1 -EvidenceRoot .\docs\evidence -RequireFinalPass`
- `.\tools\verify-photo-pickup-release-gate.ps1 -EvidenceRoot .\docs\evidence`
- `.\tools\verify-yingyue-deploy-package.ps1 -PackageDir . -AsJson`

Use `-EvidenceRoot` to point at the latest evidence directory. The latest
summary gate must use `-RequireFinalPass` before handoff. 最新 evidence should
be checked before release.
