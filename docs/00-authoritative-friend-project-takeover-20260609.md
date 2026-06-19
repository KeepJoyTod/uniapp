# Authoritative Friend Project Takeover Map

Production repo boundary:

- `D:\OtherProject\CameraApp\yingyue-cloud-repo`
- Production mobile client: `mobile-uniapp`
- Production backend: `backend`
- Production admin UI reference: `admin-ui`
- Official API domain: `https://api.evanshine.me`

Reference only / Demo assets:

- `D:\OtherProject\CameraApp\photoshop-master`
- `D:\OtherProject\CameraApp\yuyue-main`
- `reference-projects/photoshop-master`
- `reference-projects/yuyue-main`

Rules:

- Do not replace `admin-ui` with reference-only assets.
- Do not replace `mobile-uniapp` with Taro source from `yuyue-main`.
- Do not migrate demo backend, MinIO, or local object storage into production.
- Do not make OSS public-read.
- request, uploadFile, downloadFile legal domains all use `https://api.evanshine.me`.
- Client photo API boundary: `/client/photo/*`.
- Channel labels remain explicit: `DOUYIN_LIFE`, `DOUYIN_MINI_APP`, `WECHAT_MINI_APP`.

Miniapp import outputs:

- `mobile-uniapp\dist\build\mp-weixin`
- `mobile-uniapp\dist\build\mp-toutiao`
- WeChat AppID: `wx2a1a34748f56a6c6`
- Douyin AppID: `tta3c8d5753dac3aae01`
