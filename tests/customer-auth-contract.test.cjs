const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const root = path.resolve(__dirname, '..');

function read(relativePath) {
  return fs.readFileSync(path.join(root, relativePath), 'utf8');
}

test('customer jwt filter exposes derived customer id through request headers', () => {
  const securityConfig = read('backend/src/main/java/com/amberstudio/common/config/SecurityConfig.java');

  assert.match(securityConfig, /new jakarta\.servlet\.http\.HttpServletRequestWrapper\(request\)/);
  assert.match(securityConfig, /public String getHeader\(String name\)/);
  assert.match(securityConfig, /public Enumeration<String> getHeaders\(String name\)/);
  assert.match(securityConfig, /public Enumeration<String> getHeaderNames\(\)/);
  assert.match(securityConfig, /"X-Customer-Id"\.equalsIgnoreCase\(name\)/);
  assert.match(securityConfig, /Collections\.enumeration\(List\.of\(customerId\)\)/);
});

test('customer controllers continue to read customer id from authenticated request header', () => {
  const authController = read('backend/src/main/java/com/amberstudio/auth/CustomerAuthController.java');
  const profileController = read('backend/src/main/java/com/amberstudio/customer/CustomerProfileController.java');
  const albumController = read('backend/src/main/java/com/amberstudio/customer/CustomerAlbumController.java');

  assert.match(authController, /@RequestHeader\("X-Customer-Id"\) Long customerId/);
  assert.match(profileController, /@RequestHeader\("X-Customer-Id"\) Long customerId/);
  assert.match(albumController, /@RequestHeader\("X-Customer-Id"\) Long customerId/);
});

test('customer protected errors do not get rewritten as auth expiration', () => {
  const securityConfig = read('backend/src/main/java/com/amberstudio/common/config/SecurityConfig.java');

  assert.match(securityConfig, /\.requestMatchers\("\/error"\)\.permitAll\(\)/);
});

test('customer order entity quotes reserved order table name for local H2 dev schema', () => {
  const orderEntity = read('backend/src/main/java/com/amberstudio/customer/Order.java');

  assert.match(orderEntity, /@Table\(name = "`order`"\)/);
});
