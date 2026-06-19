const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const root = path.resolve(__dirname, '..');
const loginStateModule = import('../src/pages/pickup/login/login-state.mjs');

function read(relativePath) {
  return fs.readFileSync(path.join(root, relativePath), 'utf8');
}

test('customer album routes resolve to member login mode', async () => {
  const { normalizeRedirect, resolveLoginMode } = await loginStateModule;

  assert.equal(resolveLoginMode('/pages/pickup/albums/index'), 'customer');
  assert.equal(resolveLoginMode('/pages/pickup/detail/index?albumId=42'), 'customer');
  assert.equal(resolveLoginMode('/pages/pickup/preview/index?albumId=42&assetId=7'), 'customer');
  assert.equal(resolveLoginMode('/pages/customer/orders/index'), 'customer');
  assert.equal(resolveLoginMode('/pages/pickup/result/index'), 'pickup');
  assert.equal(resolveLoginMode('/pages/pickup/albums/index', 'pickup'), 'customer');
  assert.equal(resolveLoginMode('/pages/pickup/result/index', 'customer'), 'customer');
  assert.equal(normalizeRedirect('https://example.invalid/steal'), '/pages/pickup/albums/index');
});

test('customer album auth redirects explicitly request member login mode', () => {
  const customerAuth = read('src/composables/useCustomerAuth.ts');
  const requestApi = read('src/api/request.ts');
  const authUtil = read('src/utils/auth.ts');

  assert.match(customerAuth, /mode=customer/);
  assert.match(authUtil, /redirectToLoginWithCurrentPage\(mode\?: 'customer' \| 'pickup'\)/);
  assert.match(requestApi, /redirectToLoginWithCurrentPage\(authMode === 'customer' \? 'customer' : undefined\)/);
});

test('platform phone authorization stays scoped to legacy pickup-code login', () => {
  const loginPage = read('src/pages/pickup/login/index.vue');

  assert.match(loginPage, /canUsePickupPhoneAuth/);
  assert.match(loginPage, /loginMode\.value === 'pickup' && canUsePhoneAuth\.value/);
  assert.match(loginPage, /v-if="canUsePickupPhoneAuth"/);
  assert.match(loginPage, /busy\.value \|\| !canUsePickupPhoneAuth\.value/);
});
