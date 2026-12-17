const fs = require('node:fs');
const path = require('node:path');
const {execFileSync} = require('node:child_process');
const env = process.env;
const src = path.join(__dirname, 'src');
const out = path.join(__dirname, 'build');
fs.mkdirSync(out, {recursive: true});
const dir = fs.mkdtempSync(path.join(out, 'run-'));
process.chdir(dir);
const exe = name => process.platform === 'win32' ? name + '.exe' : name;
function run(bin, ...args) {
  execFileSync(bin, args, {stdio: 'inherit', windowsHide: true});
}
function jdk(cmd, ...args) {
  run(env.JAVA_HOME ? path.join(env.JAVA_HOME, 'bin', exe(cmd)) : exe(cmd), ...args);
}
const pkg = 'com.bloodandslippers.nights3d';
const sources = (...names) => names.map(n => path.join(src, n + '.java'));
function compile(dest, ...files) {
  fs.mkdirSync(dest);
  jdk('javac', '--release', '8', '-encoding', 'UTF-8', '-d', dest, ...files);
}
if (process.argv.includes('--test')) {
  const tests = ['Checks', 'ThumbTest', 'Trial'];
  compile('test', ...sources('Flight', 'Controls'),
    ...tests.map(n => path.join(__dirname, 'tests', n + '.java')));
  for (const name of tests) jdk('java', '-cp', 'test', pkg + '.' + name);
  process.exit(0);
}
const sdk = env.ANDROID_HOME || env.ANDROID_SDK_ROOT;
if (!sdk) throw new Error('Set ANDROID_HOME to the Android SDK directory.');
const tools = path.join(sdk, 'build-tools', '36.0.0');
const platform = path.join(sdk, 'platforms', 'android-36', 'android.jar');
const android = (name, ...args) => run(path.join(tools, exe(name)), ...args);
const signer = (...args) => jdk('java', '-jar', path.join(tools,'lib','apksigner.jar'), ...args);
for (const d of ['gen','dex']) fs.mkdirSync(d);
android('aapt2','compile','--dir',path.join(src,'res'),'-o','res.zip');
android('aapt2','link','--java','gen','-o','base.apk','-I',platform,
  '--manifest',path.join(src,'AndroidManifest.xml'),'-A',path.join(src,'assets'),'res.zip');
compile('classes','-cp',platform,...sources('GameActivity','Flight','Room','Controls','Sound'),
  path.join('gen',...pkg.split('.'),'R.java'));
jdk('jar','cf','activity.jar','-C','classes','.');
jdk('java','-cp',path.join(tools,'lib','d8.jar'),'com.android.tools.r8.D8',
  '--min-api','26','--release','--lib',platform,'--output','dex','activity.jar');
fs.copyFileSync('dex/classes.dex','classes.dex');
android('aapt','add','base.apk','classes.dex');
android('zipalign','-f','4','base.apk','aligned.apk');

// Local development builds only. Keep this key for upgrades between development builds.
const key = path.join(out, 'debug.keystore');
if (!fs.existsSync(key)) {
  jdk('keytool','-genkeypair','-keystore',key,'-storepass','android','-keypass','android',
    '-alias','androiddebugkey','-keyalg','RSA','-keysize','2048','-validity','10000',
    '-dname','CN=Android Debug,O=Android,C=US');
}
const apk = path.join(out,'blood-and-slippers-debug.apk');
signer('sign','--ks',key,'--ks-pass','pass:android','--v4-signing-enabled','false',
  '--out',apk,'aligned.apk');
signer('verify','--verbose',apk);
android('zipalign','-c','4',apk);
console.log(apk);
