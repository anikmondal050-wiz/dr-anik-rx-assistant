import fs from 'node:fs';
import path from 'node:path';

const config = JSON.parse(fs.readFileSync('capacitor.config.json', 'utf8'));
const appId = config.appId;
if (!appId || !/^[A-Za-z0-9_.]+$/.test(appId)) {
  throw new Error('Invalid appId in capacitor.config.json');
}

const packagePath = appId.replaceAll('.', path.sep);
const javaDir = path.join('android', 'app', 'src', 'main', 'java', packagePath);
fs.mkdirSync(javaDir, { recursive: true });

for (const file of ['MainActivity.java', 'RxDownloadBridge.java']) {
  const source = path.join('android-native', file);
  if (!fs.existsSync(source)) throw new Error(`Missing native source: ${source}`);
  fs.copyFileSync(source, path.join(javaDir, file));
}

console.log(`Installed permission-free Android PNG saver in ${javaDir}`);
