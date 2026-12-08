const fs = require("fs");
const path = require("path");
const sharp = require("sharp");
const toIco = require("png-to-ico");

async function main() {
  const root = path.resolve(__dirname, "../..");
  const source = path.join(root, "app-icon.webp");
  const buildDir = path.resolve(__dirname, "../build");
  const pngPath = path.join(buildDir, "icon.png");
  const icoPath = path.join(buildDir, "icon.ico");

  if (!fs.existsSync(source)) {
    throw new Error("App icon not found: " + source);
  }

  fs.mkdirSync(buildDir, { recursive: true });
  await sharp(source).resize(256, 256, { fit: "contain" }).png().toFile(pngPath);
  const ico = await toIco([pngPath]);
  fs.writeFileSync(icoPath, ico);
  console.log("Created Windows icon:", icoPath);
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
