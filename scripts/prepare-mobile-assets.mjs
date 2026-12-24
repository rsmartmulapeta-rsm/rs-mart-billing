import { cp, mkdir, rm } from "node:fs/promises";
import { resolve } from "node:path";

const root = process.cwd();
const output = resolve(root, "www");
const required = ["index.html", "shop.html", "manifest.webmanifest", "icon.svg"];

await rm(output, { recursive: true, force: true });
await mkdir(output, { recursive: true });

for (const file of required) {
  await cp(resolve(root, file), resolve(output, file));
}

console.log("RS MART mobile assets prepared in ./www");
console.log("Billing opens from index.html; online shopping remains at shop.html.");
