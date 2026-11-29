'use strict';
// Reproducible assertions for the Android provider contentHash (option B, 2026-11-29).
//
// contentHash describes the provider PAYLOAD only: every tracked file under ai/skill-provider/
// except the metadata that records provenance (provider.json declares the hash itself;
// verification.json is rewritten by every capture). The recipe is shared with
// wisdomdesign/tools/ai-skill/lib/manifest.js#REPOSITORIES.android.exclude and with the iOS
// provider, so the same file set must produce the same value in all three places.
//
//   node android/ai/skill-provider/tools/test-content-hash.js
//
// Exit 0 only when every assertion passes.
const assert = require('assert');
const fs = require('fs');
const os = require('os');
const path = require('path');
const crypto = require('crypto');
const { execFileSync } = require('child_process');

const PROVIDER = path.resolve(__dirname, '..');
const ANDROID_ROOT = path.resolve(PROVIDER, '..', '..');
const WORKSPACE = path.resolve(ANDROID_ROOT, '..');
const DESIGN = path.join(WORKSPACE, 'wisdomdesign');
const CONTENT_HASH_EXCLUDE = ['ai/skill-provider/provider.json', 'ai/skill-provider/verification.json'];

const sha256 = (value) => crypto.createHash('sha256').update(value).digest('hex');
const SKIP_DIRS = new Set(['.git', '.build', 'node_modules', '__pycache__', '.swiftpm', '.github']);
const SKIP_FILES = new Set(['.DS_Store']);

// Same recipe as manifest.js#listingHash: sorted "<path>\0<file sha256>" lines joined by "\n".
// Files come from disk (tracked or not) so the value covers exactly what the packager ships.
function providerContentHash(root) {
  const files = [];
  (function walk(dir, prefix) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true }).sort((a, b) => a.name.localeCompare(b.name))) {
      const relative = prefix ? prefix + '/' + entry.name : entry.name;
      const full = path.join(dir, entry.name);
      if (entry.isDirectory()) { if (!SKIP_DIRS.has(entry.name)) walk(full, relative); }
      else if (!SKIP_FILES.has(entry.name)) files.push('ai/skill-provider/' + relative);
    }
  })(path.join(root, 'ai', 'skill-provider'), '');
  const kept = files.filter((file) => !CONTENT_HASH_EXCLUDE.includes(file)).sort();
  return {
    hash: sha256(kept.map((file) => file + String.fromCharCode(0) + sha256(fs.readFileSync(path.join(root, file)))).join(String.fromCharCode(10))),
    files: kept,
  };
}

const results = [];
function test(name, fn) {
  try { fn(); results.push({ name, status: 'passed' }); }
  catch (error) { results.push({ name, status: 'failed', detail: error.message }); }
}
function copyProvider() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'android-provider-hash-'));
  fs.cpSync(PROVIDER, path.join(dir, 'ai', 'skill-provider'), { recursive: true });
  return dir;
}
// Temp copies (and the real tree) hash through the same walk, so the assertions cannot diverge.
function hashTree(root) {
  return providerContentHash(root).hash;
}

test('the exclusion list is exactly the two metadata files', () => {
  assert.deepStrictEqual(CONTENT_HASH_EXCLUDE.slice().sort(), [
    'ai/skill-provider/provider.json',
    'ai/skill-provider/verification.json',
  ]);
  for (const file of CONTENT_HASH_EXCLUDE) assert.ok(file.startsWith('ai/skill-provider/'), file + ' is outside the provider scope');
});

test('the same working tree always hashes to the same value', () => {
  const first = providerContentHash(ANDROID_ROOT).hash;
  const second = providerContentHash(ANDROID_ROOT).hash;
  assert.strictEqual(first, second, 'recomputing the same tree must not drift');
  assert.match(first, /^[0-9a-f]{64}$/);
});

test('metadata edits cannot change the hash, payload edits must', () => {
  const root = copyProvider();
  try {
    const baseline = hashTree(root);
    assert.strictEqual(hashTree(root), baseline, 'the tree hash must be deterministic');
    const metadata = ['ai/skill-provider/provider.json', 'ai/skill-provider/verification.json'];
    for (const file of metadata) {
      const absolute = path.join(root, file);
      const original = fs.readFileSync(absolute);
      fs.writeFileSync(absolute, JSON.stringify({ mutated: true }));
      assert.strictEqual(hashTree(root), baseline, 'editing metadata must not change the hash: ' + file);
      fs.writeFileSync(absolute, original);
    }
    const payload = [
      'ai/skill-provider/api/cards/WDButton.json',
      'ai/skill-provider/capabilities.json',
      'ai/skill-provider/templates/task-list/TaskListScreen.kt',
      'ai/skill-provider/tools/validate-provider.js',
    ];
    for (const file of payload) {
      const absolute = path.join(root, file);
      const original = fs.readFileSync(absolute);
      fs.appendFileSync(absolute, String.fromCharCode(10));
      assert.notStrictEqual(hashTree(root), baseline, 'editing payload must change the hash: ' + file);
      fs.writeFileSync(absolute, original);
    }
  } finally {
    fs.rmSync(root, { recursive: true, force: true });
  }
});

test('provider.json and the design M0 baseline declare the recomputed value', () => {
  const { hash } = providerContentHash(ANDROID_ROOT);
  const provider = JSON.parse(fs.readFileSync(path.join(PROVIDER, 'provider.json'), 'utf8'));
  assert.strictEqual(provider.source.contentHash, hash, 'provider.json#/source/contentHash must equal the recomputed payload hash');
  const baselinePath = path.join(DESIGN, 'ai/skill/m0/baseline.json');
  if (!fs.existsSync(baselinePath)) {
    console.log('SKIP design M0 baseline not available at ' + path.relative(WORKSPACE, baselinePath));
    return;
  }
  const baseline = JSON.parse(fs.readFileSync(baselinePath, 'utf8'));
  assert.strictEqual(baseline.repositories.android.trackedContentHash, hash,
    'baseline.json#/repositories/android/trackedContentHash must equal the recomputed payload hash');
});

test('the design packager uses the same exclusion list and the same value', () => {
  const manifestPath = path.join(DESIGN, 'tools', 'ai-skill', 'lib', 'manifest.js');
  if (!fs.existsSync(manifestPath)) {
    console.log('SKIP design packager not available');
    return;
  }
  const { REPOSITORIES, subtreeHash } = require(manifestPath);
  assert.deepStrictEqual(REPOSITORIES.android.exclude.slice().sort(), CONTENT_HASH_EXCLUDE.slice().sort(),
    'manifest.js#REPOSITORIES.android.exclude must mirror the provider exclusion list');
  const viaDesign = subtreeHash(ANDROID_ROOT, ['ai/skill-provider'], REPOSITORIES.android.exclude);
  const { hash } = providerContentHash(ANDROID_ROOT);
  assert.strictEqual(viaDesign, hash, 'design subtreeHash and the provider hash must agree byte for byte');
});

let failed = 0;
for (const result of results) {
  if (result.status === 'passed') console.log('PASS ' + result.name);
  else { failed += 1; console.error('FAIL ' + result.name + '\n  ' + result.detail); }
}
if (failed) {
  console.error('\n' + failed + '/' + results.length + ' assertions failed');
  process.exit(1);
}
console.log('\n' + results.length + '/' + results.length + ' assertions passed');
