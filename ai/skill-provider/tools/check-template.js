'use strict';
// Independent static checker for the Android golden-page template.
// Read-only: never writes provider artifacts. Exit 0 only when every check passes.
// Used by validate-provider.js to build verification evidence, and runnable standalone:
//   node android/ai/skill-provider/tools/check-template.js [--json]
const fs = require('fs');
const path = require('path');

const WORKSPACE = path.resolve(__dirname, '../../../..');
const PROVIDER = path.resolve(__dirname, '..');
const abs = (p) => path.join(WORKSPACE, p);
const read = (p) => fs.readFileSync(p, 'utf8');
const readJson = (p) => JSON.parse(read(p));
const rel = (p) => path.relative(WORKSPACE, p).split(path.sep).join('/');

function walk(dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(p, out);
    else if (entry.name.endsWith('.kt')) out.push(p);
  }
  return out;
}

function declarations() {
  const root = abs('android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom');
  const text = walk(root).map((p) => read(p)).join('\n');
  return text;
}

function resolveSeedConst(kt, name) {
  const m = kt.match(new RegExp('const val ' + name + ': String = "([^"]*)"'));
  return m ? m[1] : null;
}

function extractArg(kt, call) {
  const i = kt.indexOf(call);
  if (i < 0) return null;
  const open = kt.indexOf('(', i);
  let depth = 0;
  for (let j = open; j < kt.length; j += 1) {
    if (kt[j] === '(') depth += 1;
    else if (kt[j] === ')') {
      depth -= 1;
      if (depth === 0) return kt.slice(open + 1, j);
    }
  }
  return null;
}

function detectCompileBlock() {
  const settings = read(abs('android/settings.gradle.kts'));
  const build = read(abs('android/wisdom-ui/build.gradle.kts'));
  const versions = read(abs('android/gradle/libs.versions.toml'));
  const demo = /include\(\s*":demo"\s*\)/.test(settings);
  const activityCompose = /activity[-_]?compose/i.test(build + '\n' + versions);
  const missing = [];
  if (!demo) missing.push(':demo consumer module absent from settings.gradle.kts');
  if (!activityCompose) missing.push(':wisdom-ui has no activity-compose dependency (needed by BackHandler import)');
  if (missing.length === 0) {
    return {
      status: 'not-run',
      command: './gradlew :demo:assembleRelease',
      reason: 'Compile path is available but the provider task does not execute Gradle; no compile result is claimed.',
    };
  }
  return {
    status: 'blocked',
    command: './gradlew :demo:assembleRelease',
    reason: 'Compose golden page compile not executed: ' + missing.join('; ') + '.',
  };
}

function runTemplateStaticCheck() {
  const manifestPath = path.join(PROVIDER, 'templates/task-list.manifest.json');
  const templatePath = path.join(PROVIDER, 'templates/task-list/TaskListScreen.kt');
  const manifest = readJson(manifestPath);
  const kt = read(templatePath);
  const spec = readJson(abs(manifest.pageSpecRef));
  const index = readJson(path.join(PROVIDER, 'api/cards/index.json'));
  const caps = readJson(path.join(PROVIDER, 'capabilities.json'));
  const cardNames = index.cards.map((c) => c.component);
  const specOnly = caps.componentCoverage.specOnly;
  const sourceText = declarations();
  const checks = [];
  const add = (id, name, passed, detail) => checks.push({ id, name, status: passed ? 'passed' : 'failed', detail: detail || '' });

  const ktImports = [...kt.matchAll(/^import\s+([\w.]+)\s*$/gm)].map((m) => m[1]);
  const manifestImports = manifest.imports || [];
  const body = kt.split('\n').filter((l) => !l.trim().startsWith('import ')).join('\n');
  const imported = new Set(ktImports);
  const delegation = /^\s*(?:var|val)\s+\w+\s+by\s+/m.test(kt);

  add('T01', 'manifest parses and required keys exist',
    ['templateId', 'schemaVersion', 'platform', 'targetPackage', 'pageSpecRef', 'imports', 'mapping', 'unverified']
      .every((k) => Object.prototype.hasOwnProperty.call(manifest, k)));
  add('T02', 'targetPackage equals template package',
    kt.includes('package ' + manifest.targetPackage), manifest.targetPackage);
  add('T03', 'templateId appears in template header',
    kt.includes(manifest.templateId), manifest.templateId);
  add('T04', 'business edit markers present in template',
    (manifest.businessEditMarkers || []).every((m) => kt.includes(m)));
  add('T05', 'manifest imports set equals template imports set',
    JSON.stringify([...new Set(manifestImports)].sort()) === JSON.stringify([...new Set(ktImports)].sort()),
    'manifest=' + manifestImports.length + ' template=' + ktImports.length);
  const unused = ktImports.map((i) => i.split('.').pop()).filter((name) => {
    if (name === 'getValue' || name === 'setValue') return !delegation;
    return !new RegExp('\\b' + name + '\\b').test(body);
  });
  add('T06', 'every declared import is referenced by template body',
    unused.length === 0, 'unused=' + JSON.stringify(unused));

  const insetMembers = [...new Set([...body.matchAll(/WindowInsets\.(\w+)/g)].map((m) => m[1]))];
  const missingInsetImports = insetMembers.filter((m) => !imported.has('androidx.compose.foundation.layout.' + m));
  add('T07', 'WindowInsets companion extensions used are explicitly imported',
    missingInsetImports.length === 0, 'used=' + JSON.stringify(insetMembers) + ' missing=' + JSON.stringify(missingInsetImports));

  const enumMatch = kt.match(/enum class AISkillTaskUiState\s*\{([^}]*)\}/);
  const enumStates = enumMatch ? enumMatch[1].split(',').map((s) => s.trim()).filter(Boolean) : [];
  add('T08', 'Kotlin enum declares loading/content/empty/error',
    JSON.stringify(enumStates) === JSON.stringify(['Loading', 'Content', 'Empty', 'Error']), JSON.stringify(enumStates));
  add('T09', 'when(state) covers four states',
    ['Loading', 'Content', 'Empty', 'Error'].every((n) => kt.includes('AISkillTaskUiState.' + n + ' ->')));
  const mapKeys = Object.keys(manifest.mapping || {});
  add('T10', 'mapping declares four states',
    JSON.stringify(mapKeys.filter((k) => k.startsWith('state.')).sort())
      === JSON.stringify(['state.content', 'state.empty', 'state.error', 'state.loading']));

  add('T11', 'pageSpecRef exists and is the task-list spec',
    fs.existsSync(abs(manifest.pageSpecRef)) && spec.page && spec.page.id === 'task-list', manifest.pageSpecRef);
  add('T12', 'page spec declares the same four states',
    JSON.stringify(spec.states.map((s) => s.id)) === JSON.stringify(['loading', 'content', 'empty', 'error']));
  add('T13', 'page spec navigation and regions are mapped',
    mapKeys.some((k) => k.startsWith('page.navigation'))
      && mapKeys.some((k) => k.startsWith('region.tasks'))
      && mapKeys.some((k) => k.startsWith('region.primary-action')));
  add('T14', 'unavailable spec components are spec-only and never constructed',
    spec.regions.every((r) => specOnly.includes(r.component))
      && !/WDListSection\s*\(|WDFAB\s*\(|WDTabBar\s*\(/.test(body),
    spec.regions.map((r) => r.component).join(','));
  add('T15', 'primary action is wired in Content and Empty, no empty onClick placeholder',
    /TaskContent\([^)]*onCreate|TaskContent\([^)]*onPrimaryAction/.test(body)
      && !/onClick\s*=\s*\{\s*\}/.test(body));

  const announcements = spec.accessibility && Array.isArray(spec.accessibility.announcements)
    ? spec.accessibility.announcements : [];
  const announceCalls = [...body.matchAll(/announce\(([^)]*)\)/g)].map((m) => m[1].trim());
  const resolvedAnnouncements = announceCalls.map((expr) => {
    const constRef = expr.match(/(?:AISkillTaskListSeed\.)?([A-Z][A-Z0-9_]+)$/);
    return constRef ? resolveSeedConst(kt, constRef[1]) : null;
  });
  const allResolved = resolvedAnnouncements.every((v) => typeof v === 'string');
  add('T16', 'announcement texts are page-spec announcements',
    announceCalls.length > 0 && allResolved && resolvedAnnouncements.every((v) => announcements.includes(v)),
    JSON.stringify(resolvedAnnouncements));
  function resolveLiveRegion(expr) {
    const trimmed = (expr || '').trim();
    if (/^".*"$/.test(trimmed)) return trimmed.slice(1, -1);
    const constRef = trimmed.match(/(?:AISkillTaskListSeed\.)?([A-Z][A-Z0-9_]+)$/);
    if (constRef) return resolveSeedConst(kt, constRef[1]);
    if (/^[A-Za-z_]\w*$/.test(trimmed)) {
      const idx = kt.indexOf('val ' + trimmed + ' =');
      if (idx >= 0) {
        const block = kt.slice(idx, idx + 800);
        const labels = ['Loading', 'Content', 'Empty', 'Error'].filter((n) => block.includes('AISkillTaskUiState.' + n + ' ->'));
        if (labels.length === 4) return 'val ' + trimmed + ' (four-state when)';
      }
    }
    return null;
  }
  const liveRegionArg = extractArg(kt, '.wdLiveRegion(');
  const liveRegionExpr = liveRegionArg ? (liveRegionArg.match(/stateDescription\s*=\s*(.+)/) || [])[1] : null;
  const liveRegionResolved = resolveLiveRegion(liveRegionExpr);
  add('T17', 'live-region stateDescription is present and non-empty',
    typeof liveRegionResolved === 'string' && liveRegionResolved.length > 0,
    String(liveRegionResolved || liveRegionExpr || ''));

  const unverified = (manifest.unverified || []).join(' | ').toLowerCase();
  add('T18', 'manifest.unverified covers native compile/screenshot/keyboard/back/talkback/fontScale',
    ['native compile', 'screenshot', 'keyboard', 'back', 'talkback', 'fontscale'].every((w) => unverified.includes(w)));
  add('T19', 'manifest status experimental and evidence discovered',
    manifest.status === 'experimental' && manifest.apiEvidence === 'discovered');

  const componentImports = ktImports.filter((i) => i.includes('.components.primitives.')).map((i) => i.split('.').pop());
  add('T20', 'every imported WisdomUI component has an API card',
    componentImports.every((n) => cardNames.includes(n)), JSON.stringify(componentImports));
  const wisdomImports = ktImports.filter((i) => i.startsWith('io.github.wlunc.wisdom.')).map((i) => i.split('.').pop());
  const notPublic = wisdomImports.filter((name) => !new RegExp('public[^\\n]{0,90}\\b' + name + '\\b').test(sourceText));
  add('T21', 'every imported WisdomUI symbol is declared public',
    notPublic.length === 0, 'notPublic=' + JSON.stringify(notPublic));
  add('T22', 'template does not reference internal APIs',
    !/\binternal\s+(fun|class|val|object)/.test(body));

  const compile = detectCompileBlock();
  const runtimeMatrix = {
    loading: 'not-run', content: 'not-run', empty: 'not-run', error: 'not-run',
    light: 'not-run', dark: 'not-run', fontScale135: 'not-run', keyboardOverlay: 'not-run',
    predictiveBack: 'not-run', talkBack: 'not-run', screenshot: 'not-run',
  };
  const failures = checks.filter((c) => c.status === 'failed');
  const summary = (failures.length === 0 ? 'passed' : 'failed') + ': '
    + (checks.length - failures.length) + '/' + checks.length + ' template static checks; '
    + 'announcements=' + JSON.stringify(resolvedAnnouncements) + '; compile=' + compile.status + '.';
  return {
    passed: failures.length === 0,
    checks,
    failures,
    summary,
    compile,
    runtimeMatrix,
    specAnnouncements: announcements,
    templateId: manifest.templateId,
  };
}

module.exports = { runTemplateStaticCheck };

if (require.main === module) {
  const result = runTemplateStaticCheck();
  if (process.argv.includes('--json')) {
    console.log(JSON.stringify(result, null, 2));
  } else {
    for (const check of result.checks) {
      console.log(check.status === 'passed' ? 'PASS' : 'FAIL', '|', check.id, '|', check.name, check.detail ? '| ' + check.detail : '');
    }
    console.log('\nTEMPLATE STATIC CHECK: ' + (result.passed ? 'PASS' : 'FAIL')
      + ' (' + (result.checks.length - result.failures.length) + '/' + result.checks.length + ')');
    console.log('COMPILE: ' + result.compile.status + ' | ' + result.compile.reason);
  }
  process.exit(result.passed ? 0 : 1);
}
