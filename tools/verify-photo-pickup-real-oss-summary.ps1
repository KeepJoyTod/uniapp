param(
  [string]$SummaryJsonPath,
  [switch]$RequireFinalPass
)

$ErrorActionPreference = 'Stop'

function Fail {
  param([string]$Message)
  [Console]::Error.WriteLine($Message)
  exit 1
}

function Get-RequiredField {
  param([object]$Object, [string]$Name)
  $property = $Object.PSObject.Properties[$Name]
  if ($null -eq $property) {
    Fail "summary field missing: $Name"
  }
  return $property.Value
}

function Get-OptionalField {
  param([object]$Object, [string]$Name)
  if ($null -eq $Object) { return $null }
  $property = $Object.PSObject.Properties[$Name]
  if ($null -eq $property) { return $null }
  return $property.Value
}

function Assert-ManualCheck {
  param([object]$ManualChecks, [string]$Name)
  $value = Get-OptionalField $ManualChecks $Name
  if (-not (($value -is [bool]) -and $value)) {
    throw "manual check missing: $Name"
  }
}

function Test-AliyunOssBareObjectUrl {
  param([string]$Url)
  if ([string]::IsNullOrWhiteSpace($Url)) { return $false }
  return ($Url -match '^https://[^/?#]+\.oss-cn-[a-z0-9-]+\.aliyuncs\.com/[^?#]+$')
}

try {
  $summaryFile = Get-Item -LiteralPath $SummaryJsonPath
  $summaryPath = $summaryFile.FullName
  $summaryFileAgain = Get-Item -LiteralPath $summaryPath
  $summary = Get-Content -LiteralPath $summaryPath -Raw | ConvertFrom-Json
} catch {
  Fail "summary json is not readable: $SummaryJsonPath"
}

try {
  $evidencePath = Get-RequiredField $summary 'evidencePath'
  $declaredSummaryJsonPath = Get-RequiredField $summary 'summaryJsonPath'
  $commandConclusion = Get-RequiredField $summary 'commandConclusion'
  $finalConclusion = Get-RequiredField $summary 'finalConclusion'
  $preflightRan = Get-RequiredField $summary 'preflightRan'
  $localAcceptanceRan = Get-RequiredField $summary 'localAcceptanceRan'
  $manualChecks = Get-RequiredField $summary 'manualChecks'
  $inputs = Get-RequiredField $summary 'inputs'
  $bareOssUrl = Get-RequiredField $inputs 'bareOssUrl'

  $resolvedChecked = (Resolve-Path -LiteralPath $SummaryJsonPath).Path
  $resolvedDeclared = (Resolve-Path -LiteralPath $declaredSummaryJsonPath).Path
  $resolvedSummaryPath = (Resolve-Path -LiteralPath $summaryPath).Path
  if ($resolvedChecked -ne $resolvedDeclared -or $resolvedSummaryPath -ne $resolvedDeclared) {
    Fail 'summaryJsonPath does not match checked file'
  }

  if (-not (Test-Path -LiteralPath $evidencePath)) {
    Fail "evidence file not found: $evidencePath"
  }

  if (-not (@('PASS', 'PENDING', 'FAIL') -ccontains [string]$commandConclusion)) {
    Fail "commandConclusion has invalid value: $commandConclusion"
  }

  if (-not (@('PASS', 'PENDING', 'FAIL') -ccontains [string]$finalConclusion)) {
    Fail "finalConclusion has invalid value: $finalConclusion"
  }

  if ($bareOssUrl -match 'Signature=|OSSAccessKeyId=') {
    Fail 'bareOssUrl must not contain Signature= or OSSAccessKeyId='
  }

  if (-not (Test-AliyunOssBareObjectUrl $bareOssUrl)) {
    Fail 'bareOssUrl is not an HTTPS Aliyun OSS object URL'
  }

  if ($RequireFinalPass) {
    if ($commandConclusion -ne 'PASS') {
      Fail "commandConclusion has invalid value: $commandConclusion"
    }
    if ($finalConclusion -ne 'PASS') {
      Fail 'final conclusion is not PASS'
    }
    if (-not (($preflightRan -is [bool]) -and $preflightRan)) {
      Fail 'preflight run is required for final PASS'
    }
    if (-not (($localAcceptanceRan -is [bool]) -and $localAcceptanceRan)) {
      Fail 'local acceptance run is required for final PASS'
    }
    Assert-ManualCheck -ManualChecks $summary.manualChecks -Name 'h5Pickup'
    Assert-ManualCheck -ManualChecks $summary.manualChecks -Name 'wechatMiniapp'
    Assert-ManualCheck -ManualChecks $summary.manualChecks -Name 'douyinMiniapp'
    Assert-ManualCheck -ManualChecks $summary.manualChecks -Name 'adminAudit'
  }
} catch {
  Fail $_.Exception.Message
}

Write-Host 'real OSS evidence summary: passed'
exit 0
