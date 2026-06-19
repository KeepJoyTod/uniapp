# Photo Pickup Final Verification Runbook

Final handoff checks:

- `.\tools\verify-latest-photo-pickup-real-oss-summary.ps1 -EvidenceRoot .\docs\evidence -RequireFinalPass`
- `.\tools\verify-photo-pickup-release-gate.ps1 -EvidenceRoot .\docs\evidence`
- `.\tools\verify-yingyue-deploy-package.ps1 -PackageDir . -AsJson`

Use `-EvidenceRoot` for the evidence folder and `-RequireFinalPass` for the
latest real OSS summary. 最新 release evidence must be kept with the deploy
package.
