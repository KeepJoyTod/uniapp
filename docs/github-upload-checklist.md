# GitHub 上传检查清单

## 结论

上传仓库时使用 `yingyue-cloud-repo` 目录，不从 `D:\OtherProject\CameraApp` 根目录直接上传。

## 上传前检查

```powershell
cd D:\OtherProject\CameraApp\yingyue-cloud-repo
git status --short
rg -n "token|secret|password|private_key|access[_-]?key|refresh[_-]?key" .
```

发现真实密钥时先删除或替换为 `replace-with-*` 占位。

## 建仓与推送

默认建议先建私有仓库：

```powershell
git init
git add .
git commit -m "init yingyue cloud enterprise studio system"
gh repo create yingyue-cloud --private --source . --remote origin --push
```

如果后续要公开仓库，先重新做一次许可证、密钥、闭源素材和复刻风险审计。
