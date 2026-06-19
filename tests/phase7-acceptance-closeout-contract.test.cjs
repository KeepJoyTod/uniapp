const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const root = path.resolve(__dirname, '..');

function read(relativePath) {
  return fs.readFileSync(path.join(root, relativePath), 'utf8');
}

test('phase7 closeout records required automation and release checks', () => {
  const closeout = read('docs/mini-program-replication-phase7-acceptance-closeout.md');

  for (const command of [
    'npm run typecheck',
    'npm test',
    'npm run build:h5',
    'npm run build:mp-weixin',
    'npm run build:mp-toutiao',
    'mvn test',
  ]) {
    assert.match(closeout, new RegExp(command.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')));
  }

  assert.match(closeout, /390x844/);
  assert.match(closeout, /375x667/);
  assert.match(closeout, /430x932/);
  assert.match(closeout, /合法域名/);
  assert.match(closeout, /支付回调地址使用 HTTPS/);
  assert.match(closeout, /短期签名 URL 或后端代理路径/);
  assert.match(closeout, /requestId/);
});

test('phase7 closeout explicitly includes phase6 after-sale slice', () => {
  const closeout = read('docs/mini-program-replication-phase7-acceptance-closeout.md');

  assert.match(closeout, /POST \/api\/customer\/orders\/\{id\}\/reschedule/);
  assert.match(closeout, /POST \/api\/customer\/orders\/\{id\}\/cancel/);
  assert.match(closeout, /refundRule/);
  assert.match(closeout, /canReschedule/);
  assert.match(closeout, /estimatedRefundAmount/);
  assert.match(closeout, /已支付订单进入退款中并创建退款流水/);
});
