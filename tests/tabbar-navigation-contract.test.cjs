const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const test = require('node:test');

const repoRoot = path.resolve(__dirname, '..');

function readJson(relativePath) {
  return JSON.parse(fs.readFileSync(path.join(repoRoot, relativePath), 'utf8'));
}

function assertPngIcon(relativePath) {
  const filePath = path.join(repoRoot, relativePath);
  assert.ok(fs.existsSync(filePath), `${relativePath} should exist`);
  const bytes = fs.readFileSync(filePath);
  assert.deepEqual([...bytes.subarray(0, 8)], [137, 80, 78, 71, 13, 10, 26, 10]);
  assert.equal(bytes.readUInt32BE(16), 48, `${relativePath} width should be 48`);
  assert.equal(bytes.readUInt32BE(20), 48, `${relativePath} height should be 48`);
}

test('mobile shell registers five tabBar entries with local icons', () => {
  const pagesJson = readJson('src/pages.json');
  const tabItems = pagesJson.tabBar.list;

  assert.deepEqual(
    tabItems.map((item) => [item.pagePath, item.text]),
    [
      ['pages/home/index', '首页'],
      ['pages/store/list/index', '预约'],
      ['pages/customer/orders/index', '订单'],
      ['pages/pickup/albums/index', '底片'],
      ['pages/my/index', '我的'],
    ],
  );

  for (const item of tabItems) {
    assertPngIcon(`public/${item.iconPath}`);
    assertPngIcon(`public/${item.selectedIconPath}`);
  }
});

test('legacy stores route is removed and store list is treated as a tab page', () => {
  const pagesJson = readJson('src/pages.json');
  const pagePaths = pagesJson.pages.map((page) => page.path);

  assert.ok(pagePaths.includes('pages/store/list/index'));
  assert.ok(!pagePaths.includes('pages/stores/index'));

  const navigation = fs.readFileSync(path.join(repoRoot, 'src/utils/navigation.ts'), 'utf8');
  assert.match(navigation, /'\/pages\/store\/list\/index'/);
  assert.match(navigation, /uni\.switchTab/);
});
