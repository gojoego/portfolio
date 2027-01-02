import { createHash } from 'node:crypto';
import { copyFileSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';

const output = 'src/main/resources/static';
const vendor = output + '/vendor/bootstrap';
const dist = 'node_modules/bootstrap/dist';
mkdirSync(output + '/css', { recursive: true });
mkdirSync(vendor, { recursive: true });

// The site's CSP permits same-origin images but blocks Bootstrap's data URLs.
function localSvg(match, encoded) {
  const svg = decodeURIComponent(encoded);
  const name = createHash('sha256').update(svg).digest('hex').slice(0, 16) + '.svg';
  writeFileSync(vendor + '/' + name, svg);
  return 'url("/vendor/bootstrap/' + name + '")';
}

const bootstrap = readFileSync(dist + '/css/bootstrap.min.css', 'utf8')
  .replace(/\/\*# sourceMappingURL=.*?\*\//g, '')
  .replace(/url\("data:image\/svg\+xml,([^"]+)"\)/g, localSvg);
const theme = readFileSync('src/main/css/app.css', 'utf8');
writeFileSync(output + '/css/app.css', bootstrap + '\n' + theme);

for (const file of ['bootstrap.bundle.min.js', 'bootstrap.bundle.min.js.map']) {
  copyFileSync(dist + '/js/' + file, vendor + '/' + file);
}
copyFileSync('node_modules/bootstrap-icons/bootstrap-icons.svg', vendor + '/bootstrap-icons.svg');
