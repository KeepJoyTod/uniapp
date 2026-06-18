/**
 * Generate local 48x48 transparent PNG icons for tabBar.
 * Usage: node scripts/gen-tabbar-icons.cjs
 */
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const PNG_DIR = path.resolve(__dirname, '../public/icons');
fs.mkdirSync(PNG_DIR, { recursive: true });

function createPng(width, height, draw) {
  const signature = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdrData = Buffer.alloc(13);
  ihdrData.writeUInt32BE(width, 0);
  ihdrData.writeUInt32BE(height, 4);
  ihdrData[8] = 8;
  ihdrData[9] = 6;
  ihdrData[10] = 0;
  ihdrData[11] = 0;
  ihdrData[12] = 0;
  const ihdr = makeChunk('IHDR', ihdrData);

  const raw = Buffer.alloc((width * 4 + 1) * height, 0);
  const api = createDrawApi(raw, width, height);
  draw(api);

  const compressed = zlib.deflateSync(raw);
  const idat = makeChunk('IDAT', compressed);
  const iend = makeChunk('IEND', Buffer.alloc(0));
  return Buffer.concat([signature, ihdr, idat, iend]);
}

function createDrawApi(raw, width, height) {
  function pixelIndex(x, y) {
    return y * (width * 4 + 1) + 1 + x * 4;
  }

  function setPixel(x, y, color) {
    const px = Math.round(x);
    const py = Math.round(y);
    if (px < 0 || py < 0 || px >= width || py >= height) return;
    const offset = pixelIndex(px, py);
    raw[offset] = color[0];
    raw[offset + 1] = color[1];
    raw[offset + 2] = color[2];
    raw[offset + 3] = color[3] ?? 255;
  }

  function dot(x, y, radius, color) {
    const r = Math.max(0.5, radius);
    const minX = Math.floor(x - r);
    const maxX = Math.ceil(x + r);
    const minY = Math.floor(y - r);
    const maxY = Math.ceil(y + r);
    for (let py = minY; py <= maxY; py += 1) {
      for (let px = minX; px <= maxX; px += 1) {
        const dx = px - x;
        const dy = py - y;
        if (dx * dx + dy * dy <= r * r) {
          setPixel(px, py, color);
        }
      }
    }
  }

  function line(x1, y1, x2, y2, color, thickness = 3) {
    const steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)) * 2;
    for (let i = 0; i <= steps; i += 1) {
      const t = steps === 0 ? 0 : i / steps;
      dot(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t, thickness / 2, color);
    }
  }

  function rect(x, y, w, h, color, thickness = 3) {
    line(x, y, x + w, y, color, thickness);
    line(x + w, y, x + w, y + h, color, thickness);
    line(x + w, y + h, x, y + h, color, thickness);
    line(x, y + h, x, y, color, thickness);
  }

  function circle(cx, cy, radius, color, thickness = 3, from = 0, to = Math.PI * 2) {
    const steps = Math.ceil(radius * 10);
    for (let i = 0; i <= steps; i += 1) {
      const t = from + (to - from) * (i / steps);
      dot(cx + Math.cos(t) * radius, cy + Math.sin(t) * radius, thickness / 2, color);
    }
  }

  return { line, rect, circle, dot };
}

function makeChunk(type, data) {
  const length = Buffer.alloc(4);
  length.writeUInt32BE(data.length, 0);
  const typeBuffer = Buffer.from(type, 'ascii');
  const crc = crc32(Buffer.concat([typeBuffer, data]));
  const crcBuffer = Buffer.alloc(4);
  crcBuffer.writeUInt32BE(crc, 0);
  return Buffer.concat([length, typeBuffer, data, crcBuffer]);
}

function crc32(buf) {
  let c = 0xffffffff;
  const table = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let cr = n;
    for (let k = 0; k < 8; k++) {
      cr = cr & 1 ? 0xedb88320 ^ (cr >>> 1) : cr >>> 1;
    }
    table[n] = cr;
  }
  for (let i = 0; i < buf.length; i++) {
    c = table[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

const inactive = [153, 153, 153, 255];
const active = [12, 92, 82, 255];

const shapes = {
  home(api, color) {
    api.line(10, 24, 24, 12, color);
    api.line(24, 12, 38, 24, color);
    api.line(14, 23, 14, 38, color);
    api.line(34, 23, 34, 38, color);
    api.line(14, 38, 34, 38, color);
    api.line(22, 38, 22, 30, color);
    api.line(26, 38, 26, 30, color);
  },
  appointment(api, color) {
    api.rect(12, 12, 24, 27, color);
    api.line(12, 20, 36, 20, color);
    api.line(18, 9, 18, 15, color);
    api.line(30, 9, 30, 15, color);
    api.dot(19, 27, 1.7, color);
    api.dot(24, 27, 1.7, color);
    api.dot(29, 27, 1.7, color);
    api.dot(19, 33, 1.7, color);
    api.dot(24, 33, 1.7, color);
  },
  orders(api, color) {
    api.rect(13, 10, 22, 28, color);
    api.line(19, 18, 31, 18, color);
    api.line(19, 25, 31, 25, color);
    api.line(19, 32, 28, 32, color);
    api.dot(16, 18, 1.4, color);
    api.dot(16, 25, 1.4, color);
    api.dot(16, 32, 1.4, color);
  },
  albums(api, color) {
    api.rect(11, 15, 23, 21, color);
    api.rect(16, 11, 21, 21, color);
    api.circle(29, 18, 2.5, color, 2.4);
    api.line(16, 32, 23, 25, color);
    api.line(23, 25, 31, 32, color);
  },
  my(api, color) {
    api.circle(24, 17, 6, color);
    api.circle(24, 38, 13, color, 3, Math.PI * 1.12, Math.PI * 1.88);
  },
};

const icons = [
  ['home.png', 'home', inactive],
  ['home-active.png', 'home', active],
  ['appointment.png', 'appointment', inactive],
  ['appointment-active.png', 'appointment', active],
  ['orders.png', 'orders', inactive],
  ['orders-active.png', 'orders', active],
  ['albums.png', 'albums', inactive],
  ['albums-active.png', 'albums', active],
  ['my.png', 'my', inactive],
  ['my-active.png', 'my', active],
];

for (const [name, shape, color] of icons) {
  const png = createPng(48, 48, (api) => shapes[shape](api, color));
  fs.writeFileSync(path.join(PNG_DIR, name), png);
  console.log(`Created ${name} (${png.length} bytes)`);
}

console.log('Done.');
