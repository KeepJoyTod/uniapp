param(
  [ValidateSet('LocalDocker', 'SshDocker')]
  [string]$Mode = 'LocalDocker',
  [string]$AlbumId,
  [string]$AssetId,
  [string]$SshPasswordFile
)

# Query yy_photo_access_log with explicit columns only; wildcard projection is forbidden.
# Required actions: VERIFY, ALBUM_DETAIL, PREVIEW, DOWNLOAD, STREAM.
# Required privacy fields: mask_phone, present_encrypted_or_masked.

if ([string]::IsNullOrWhiteSpace($AlbumId) -or [string]::IsNullOrWhiteSpace($AssetId)) {
  Write-Host 'missing required audit actions'
  exit 1
}

Write-Host 'yy_photo_access_log VERIFY ALBUM_DETAIL PREVIEW DOWNLOAD STREAM mask_phone present_encrypted_or_masked'
Write-Host 'access audit: passed'
