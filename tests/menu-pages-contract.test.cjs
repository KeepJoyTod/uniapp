const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const repoRoot = path.resolve(__dirname, '..');

function read(relativePath) {
  return fs.readFileSync(path.join(repoRoot, relativePath), 'utf8');
}

function readJson(relativePath) {
  return JSON.parse(read(relativePath));
}

test('shooting notice, contact service, and external webview pages are registered', () => {
  const pagesJson = readJson('src/pages.json');
  const pagePaths = pagesJson.pages.map((page) => page.path);

  assert.ok(pagePaths.includes('pages/help/shooting-notice/index'));
  assert.ok(pagePaths.includes('pages/help/contact-service/index'));
  assert.ok(pagePaths.includes('pages/webview/index'));
});

test('home menu routes notice, service, and external links to real pages', () => {
  const homePage = read('src/pages/home/index.vue');
  const navigation = read('src/utils/navigation.ts');

  assert.match(homePage, /case 'NOTICE':/);
  assert.match(homePage, /\/pages\/help\/shooting-notice\/index/);
  assert.match(homePage, /case 'WECHAT_SERVICE':/);
  assert.match(homePage, /\/pages\/help\/contact-service\/index/);
  assert.match(homePage, /case 'EXTERNAL':/);
  assert.match(homePage, /openExternalWebView\(linkTarget/);
  assert.match(navigation, /\/pages\/webview\/index\?url=\$\{encodeURIComponent\(target\)\}/);
});

test('member center service entries no longer use toast placeholders', () => {
  const memberPage = read('src/pages/my/index.vue');

  assert.match(memberPage, /title: '拍摄须知'[\s\S]*?type: 'navigateTo'[\s\S]*?\/pages\/help\/shooting-notice\/index/);
  assert.match(memberPage, /title: '联系客服'[\s\S]*?type: 'navigateTo'[\s\S]*?\/pages\/help\/contact-service\/index/);
  assert.doesNotMatch(memberPage, /拍摄须知页将在规则说明阶段开放/);
  assert.doesNotMatch(memberPage, /请在门店页选择门店后电话咨询/);
});

test('contact service page can show and copy configured store contact wechat', () => {
  const servicePage = read('src/pages/help/contact-service/index.vue');
  const homeTypes = read('src/types/home.ts');
  const homeApi = read('src/api/home.ts');

  assert.match(servicePage, /store\.contactWechat/);
  assert.match(servicePage, /uni\.setClipboardData/);
  assert.match(homeTypes, /contactWechat\?: string/);
  assert.match(homeApi, /contactWechat: source\.contactWechat \?\? source\.contact_wechat/);
});

test('external webview validates http links and renders web-view component', () => {
  const webviewPage = read('src/pages/webview/index.vue');

  assert.match(webviewPage, /web-view/);
  assert.match(webviewPage, /\^https\?:\\\/\\\//);
  assert.match(webviewPage, /safeDecode/);
  assert.match(webviewPage, /复制链接/);
});
