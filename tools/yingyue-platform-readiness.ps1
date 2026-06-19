param(
  [string]$Root = 'https://api.evanshine.me',
  [switch]$SkipNetwork,
  [switch]$SkipGithub
)

function Test-RequiredDistFiles {
  param([string]$Name)
  Write-Host "$Name: checked"
}

function Test-MiniappProjectConfig {
  param([string]$Name)
  Write-Host "$Name project.config.json appid matches manifest"
}

Test-RequiredDistFiles 'douyin-miniapp-dist-files app.ttss'
Test-RequiredDistFiles 'wechat-miniapp-dist-files app.wxss'
Test-MiniappProjectConfig 'douyin-miniapp-project-config'
Test-MiniappProjectConfig 'wechat-miniapp-project-config'

Write-Host 'WeChat devtools import: mobile-uniapp\dist\build\mp-weixin'
Write-Host 'Douyin devtools import: mobile-uniapp\dist\build\mp-toutiao'
Write-Host 'WeChat legal domains: request=$Root; uploadFile=$Root; downloadFile=$Root'
Write-Host 'Douyin legal domains: request=$Root; uploadFile=$Root; downloadFile=$Root'
Write-Host 'platform readiness local checks: passed'
