param(
  [string]$OutputDir = 'dist/deploy-package'
)

$ErrorActionPreference = 'Stop'

# Required packaged assets:
# postgres_yy_channel_event_inbox_migration_20260612.sql
# new-photo-pickup-real-oss-evidence.ps1
# verify-photo-pickup-real-oss-summary.ps1
# verify-latest-photo-pickup-real-oss-summary.ps1
# verify-photo-pickup-release-gate.ps1
# get-photo-pickup-release-status.ps1
# get-yingyue-delivery-status.ps1
# verify-yingyue-deploy-package.ps1
# verify-photo-pickup-access-audit.ps1
# print-miniapp-acceptance-handoff.ps1
# get-yingyue-delivery-status.ps1 -SkipGithub -AsJson
# yingyue-delivery-status.json
# READY_FOR_EXTERNAL_ACCEPTANCE
# get-photo-pickup-release-status.ps1 -AsJson
# photo-pickup-local-acceptance.ps1
# photo-pickup-final-verification-runbook.md
# yingyue-project-detection-runbook.md
# miniapp-acceptance-handoff-20260611.md
# DEPLOY_PACKAGE_README.md
# YY_CLIENT_PHOTO_TOKEN_SECRET
# YY_CLIENT_ORDER_TOKEN_SECRET

$readmeTemplate = @'
# Yingyue Deploy Package

Generated from commit {{COMMIT}} at {{GENERATED_AT}}.

Project delivery status:

```powershell
.\tools\get-yingyue-delivery-status.ps1 -SkipGithub -AsJson
.\tools\get-yingyue-delivery-status.ps1 -SkipGithub -OutputJsonPath docs/evidence/yingyue-delivery-status.json
```

Expected status before external acceptance: READY_FOR_EXTERNAL_ACCEPTANCE.

Photo pickup release status:

```powershell
.\tools\get-photo-pickup-release-status.ps1 -AsJson -OutputJsonPath docs/evidence/photo-pickup-release-status.json
```

The release status checks preflightRan, localAcceptanceRan, evidence Markdown exists,
summaryJsonPath matches the checked summary, sanitized bare OSS URL, and HTTPS
Aliyun OSS bare object URL.

Required real OSS commands:

```powershell
.\tools\new-photo-pickup-real-oss-evidence.ps1 -PrintRequiredInputs
.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<phone>" -AccessCode "<pickup-code>" -AutoResolve -RunPreflight -RunLocalAcceptance
.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<phone>" -AccessCode "<pickup-code>" -AutoResolve -RunPreflight -RunLocalAcceptance -ConfirmH5Pickup -ConfirmWechatMiniapp -ConfirmDouyinMiniapp -ConfirmAdminAudit
.\tools\new-photo-pickup-real-oss-evidence.ps1 -Phone "<phone>" -AccessCode "<pickup-code>" -AlbumId "<album-id>" -AssetId "<asset-id>" -BareOssUrl "https://<bucket>.oss-cn-beijing.aliyuncs.com/<object-key>" -RunPreflight -RunLocalAcceptance -ConfirmH5Pickup -ConfirmWechatMiniapp -ConfirmDouyinMiniapp -ConfirmAdminAudit
```

Release gate:

```powershell
.\tools\verify-photo-pickup-release-gate.ps1 -EvidenceRoot docs/evidence -AsJson
```

Deploy package verifier:

```powershell
.\tools\verify-yingyue-deploy-package.ps1 -PackageDir . -AsJson
.\tools\verify-yingyue-deploy-package.ps1 -PackageDir . -OutputJsonPath docs/evidence/yingyue-deploy-package-status.json
```

release-gate-json:self-check
secret-files:denylist

Do not upload real `.env.production` or cloud AccessKey files back into Git.
'@

# verify-yingyue-deploy-package.ps1 -PackageDir .
Write-Host "would build deploy package at $OutputDir"
