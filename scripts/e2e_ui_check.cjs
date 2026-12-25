const puppeteer = require('D:/workspace/codegen-demo-target/wms_warehouse-web/node_modules/puppeteer-core');
const fs = require('fs');
const path = require('path');

const OUT = 'D:/workspace/flow_orchestrator/docs/design/ui/runtime';
fs.mkdirSync(OUT, { recursive: true });

const ROUTES = [
  '/dashboard',
  '/design/categories', '/design/definitions', '/design/designer', '/design/forms', '/design/versions',
  '/work/started', '/work/todo', '/work/done', '/work/cc', '/work/drafts',
  '/monitor/instances', '/monitor/trace', '/monitor/duration', '/monitor/sla', '/monitor/retry',
  '/integrate/connectors', '/integrate/http', '/integrate/webhook', '/integrate/logs',
  '/rules/matrices', '/rules/routing', '/rules/conditions', '/rules/notifications',
  '/gov/grants', '/gov/delegations', '/gov/audit', '/gov/reconcile', '/gov/metrics', '/gov/notify-logs'
];
const SHOTS = {
  '/dashboard': '01-工作台首页',
  '/design/designer': '02-流程设计器',
  '/work/todo': '03-我的待办',
  '/monitor/trace': '04-实例追踪',
  '/gov/reconcile': '05-对账报告',
  '/gov/metrics': '06-指标看板',
  '/design/forms': '07-表单设计器',
  '/integrate/connectors': '08-连接器配置'
};

(async () => {
  const browser = await puppeteer.launch({
    executablePath: 'C:/Program Files/Google/Chrome/Application/chrome.exe',
    headless: 'new',
    args: ['--no-sandbox', '--disable-dev-shm-usage', '--disable-gpu']
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 1440, height: 900, deviceScaleFactor: 1 });
  const errors = [];
  page.on('console', m => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
  page.on('pageerror', e => errors.push('pageerror: ' + e.message));

  await page.goto('http://127.0.0.1:9046/login', { waitUntil: 'networkidle2' });
  await page.screenshot({ path: path.join(OUT, '00-登录页.png') });
  await page.evaluate(() => {
    document.querySelectorAll('input').forEach(i => {
      if (i.type === 'password') i.value = '123456';
      else i.value = 'admin';
      i.dispatchEvent(new Event('input', { bubbles: true }));
    });
    const btns = [...document.querySelectorAll('button')];
    const login = btns.find(b => b.textContent.trim() === '登录');
    if (login) login.click();
  });
  await page.waitForFunction(() => !!localStorage.getItem('flow_token'), { timeout: 10000 });
  console.log('LOGIN_OK');

  for (const r of ROUTES) {
    errors.length = 0;
    await page.goto('http://127.0.0.1:9046' + r, { waitUntil: 'networkidle2' });
    await new Promise(res => setTimeout(res, 250));
    if (SHOTS[r]) {
      await page.screenshot({ path: path.join(OUT, SHOTS[r] + '.png') });
    }
    if (errors.length) console.log('ROUTE_ERROR', r, errors.join(' | '));
  }
  // 最终整体统计：再走一遍全部路由累计 console 错误
  const allErrors = [];
  page.removeAllListeners('console');
  page.on('console', m => { if (m.type() === 'error') allErrors.push(m.text()); });
  page.on('pageerror', e => allErrors.push(e.message));
  for (const r of ROUTES) {
    await page.goto('http://127.0.0.1:9046' + r, { waitUntil: 'networkidle2' });
  }
  console.log('ROUTES:', ROUTES.length, 'CONSOLE_ERRORS:', allErrors.length);
  if (allErrors.length) console.log(allErrors.slice(0, 10).join('\n'));
  await browser.close();
  process.exit(allErrors.length ? 1 : 0);
})().catch(e => { console.error(e); process.exit(1); });
