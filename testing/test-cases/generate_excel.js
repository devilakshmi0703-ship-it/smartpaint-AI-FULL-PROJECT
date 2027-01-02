/**
 * SmartPaint AI - Excel Test Case Workbook Generator
 * Generates Complete_Software_Testing_Suite.xlsx with 5 worksheets:
 *   1. Mobile Application Testing (300 cases)
 *   2. Website Testing (300 cases)
 *   3. Security Testing (300 cases)
 *   4. Load and Performance Testing (300 cases)
 *   5. Summary Dashboard (formula-driven KPIs & breakdowns)
 */
const path = require('path');
const ExcelJS = require('exceljs');
const {
  buildMobileCases,
  buildWebCases,
  buildSecurityCases,
  buildPerformanceCases,
} = require('./test_data_builders');

const OUT_PATH = path.resolve(__dirname, 'Complete_Software_Testing_Suite.xlsx');

const COLUMNS = [
  { header: 'Test Case ID', key: 'id', width: 14 },
  { header: 'Platform', key: 'platform', width: 22 },
  { header: 'Module', key: 'module', width: 20 },
  { header: 'Testing Type', key: 'type', width: 20 },
  { header: 'Test Scenario', key: 'scenario', width: 46 },
  { header: 'Preconditions', key: 'preconditions', width: 32 },
  { header: 'Test Steps', key: 'steps', width: 42 },
  { header: 'Test Data', key: 'data', width: 28 },
  { header: 'Expected Result', key: 'expected', width: 38 },
  { header: 'Actual Result', key: 'actual', width: 26 },
  { header: 'Execution Status', key: 'status', width: 18 },
  { header: 'Priority', key: 'priority', width: 12 },
  { header: 'Severity', key: 'severity', width: 12 },
  { header: 'Automation Status', key: 'automation', width: 22 },
  { header: 'Evidence Reference', key: 'evidence', width: 30 },
  { header: 'Remarks', key: 'remarks', width: 24 },
];

const HEADER_FILL = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF1E3A8A' } };
const HEADER_FONT = { bold: true, color: { argb: 'FFFFFFFF' }, size: 11, name: 'Calibri' };
const BORDER_THIN = {
  top: { style: 'thin', color: { argb: 'FFCBD5E1' } },
  left: { style: 'thin', color: { argb: 'FFCBD5E1' } },
  bottom: { style: 'thin', color: { argb: 'FFCBD5E1' } },
  right: { style: 'thin', color: { argb: 'FFCBD5E1' } },
};

function populateTestSheet(wb, name, rows) {
  const ws = wb.addWorksheet(name, {
    views: [{ state: 'frozen', ySplit: 1 }],
  });
  ws.columns = COLUMNS;

  const headerRow = ws.getRow(1);
  headerRow.height = 28;
  headerRow.eachCell((cell) => {
    cell.fill = HEADER_FILL;
    cell.font = HEADER_FONT;
    cell.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
    cell.border = BORDER_THIN;
  });

  rows.forEach((r, idx) => {
    const row = ws.addRow(r);
    row.height = 38;
    const isAlt = idx % 2 === 1;
    row.eachCell({ includeEmpty: true }, (cell, colNumber) => {
      cell.font = { size: 10, name: 'Calibri' };
      cell.alignment = {
        vertical: 'top',
        horizontal: colNumber === 1 || colNumber >= 11 && colNumber <= 13 ? 'center' : 'left',
        wrapText: true,
      };
      cell.border = BORDER_THIN;
      if (isAlt) {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF8FAFC' } };
      }
    });
  });

  ws.autoFilter = { from: 'A1', to: `P${rows.length + 1}` };

  // Data validation dropdowns
  for (let r = 2; r <= rows.length + 1; r++) {
    ws.getCell(`K${r}`).dataValidation = {
      type: 'list',
      allowBlank: false,
      formulae: ['"Not Executed,Passed,Failed,Blocked,Skipped"'],
    };
    ws.getCell(`L${r}`).dataValidation = {
      type: 'list',
      allowBlank: false,
      formulae: ['"Critical,High,Medium,Low"'],
    };
    ws.getCell(`M${r}`).dataValidation = {
      type: 'list',
      allowBlank: false,
      formulae: ['"Critical,High,Medium,Low"'],
    };
  }

  // Conditional formatting for Execution Status (Column K)
  const statusRange = `K2:K${rows.length + 1}`;
  ws.addConditionalFormatting({
    ref: statusRange,
    rules: [
      { type: 'cellIs', operator: 'equal', formulae: ['"Passed"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFDCFCE7' } }, font: { color: { argb: 'FF166534' }, bold: true } } },
      { type: 'cellIs', operator: 'equal', formulae: ['"Failed"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFEE2E2' } }, font: { color: { argb: 'FF991B1B' }, bold: true } } },
      { type: 'cellIs', operator: 'equal', formulae: ['"Blocked"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFEF3C7' } }, font: { color: { argb: 'FF92400E' }, bold: true } } },
      { type: 'cellIs', operator: 'equal', formulae: ['"Not Executed"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFE2E8F0' } }, font: { color: { argb: 'FF334155' } } } },
    ],
  });

  // Conditional formatting for Priority & Severity (Columns L & M)
  const prioRange = `L2:M${rows.length + 1}`;
  ws.addConditionalFormatting({
    ref: prioRange,
    rules: [
      { type: 'cellIs', operator: 'equal', formulae: ['"Critical"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFECACA' } }, font: { color: { argb: 'FF7F1D1D' }, bold: true } } },
      { type: 'cellIs', operator: 'equal', formulae: ['"High"'], style: { fill: { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFED7AA' } }, font: { color: { argb: 'FF9A3412' }, bold: true } } },
    ],
  });

  return ws;
}

function buildSummaryDashboard(wb, sheetMeta) {
  const ws = wb.addWorksheet('Summary Dashboard', {
    views: [{ showGridLines: true }],
  });

  ws.columns = [
    { width: 32 },
    { width: 14 },
    { width: 14 },
    { width: 14 },
    { width: 14 },
    { width: 14 },
    { width: 16 },
    { width: 16 },
    { width: 18 },
  ];

  ws.mergeCells('A1:I1');
  const title = ws.getCell('A1');
  title.value = 'SmartPaint AI — Complete Software Testing Suite Dashboard';
  title.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF0F172A' } };
  title.font = { bold: true, size: 16, color: { argb: 'FFFFFFFF' }, name: 'Calibri' };
  title.alignment = { vertical: 'middle', horizontal: 'center' };
  ws.getRow(1).height = 36;

  ws.mergeCells('A2:I2');
  const sub = ws.getCell('A2');
  sub.value = 'Formula-Driven Execution Summary (All initial statuses = Not Executed until genuinely run)';
  sub.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFE2E8F0' } };
  sub.font = { italic: true, size: 11, color: { argb: 'FF334155' }, name: 'Calibri' };
  sub.alignment = { vertical: 'middle', horizontal: 'center' };
  ws.getRow(2).height = 24;

  const headers = [
    'Testing Category',
    'Total Cases',
    'Executed',
    'Passed',
    'Failed',
    'Blocked',
    'Not Executed',
    'Pass %',
    'Execution Progress %',
  ];
  const hRow = ws.getRow(4);
  headers.forEach((h, i) => {
    const c = hRow.getCell(i + 1);
    c.value = h;
    c.fill = HEADER_FILL;
    c.font = HEADER_FONT;
    c.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
    c.border = BORDER_THIN;
  });
  hRow.height = 28;

  sheetMeta.forEach((m, i) => {
    const r = 5 + i;
    const s = `'${m.name}'`;
    const row = ws.getRow(r);
    row.getCell(1).value = m.name;
    row.getCell(2).value = { formula: `COUNTA(${s}!A2:A${m.count + 1})` };
    row.getCell(3).value = { formula: `D${r}+E${r}+F${r}` };
    row.getCell(4).value = { formula: `COUNTIF(${s}!K2:K${m.count + 1},"Passed")` };
    row.getCell(5).value = { formula: `COUNTIF(${s}!K2:K${m.count + 1},"Failed")` };
    row.getCell(6).value = { formula: `COUNTIF(${s}!K2:K${m.count + 1},"Blocked")` };
    row.getCell(7).value = { formula: `COUNTIF(${s}!K2:K${m.count + 1},"Not Executed")` };
    row.getCell(8).value = { formula: `IF(C${r}=0,0,D${r}/C${r})` };
    row.getCell(9).value = { formula: `IF(B${r}=0,0,C${r}/B${r})` };
    row.getCell(8).numFmt = '0.0%';
    row.getCell(9).numFmt = '0.0%';
    row.height = 24;
    row.eachCell((cell, col) => {
      cell.border = BORDER_THIN;
      cell.font = { size: 11, name: 'Calibri', bold: col === 1 };
      cell.alignment = { vertical: 'middle', horizontal: col === 1 ? 'left' : 'center' };
    });
  });

  const totRowNum = 5 + sheetMeta.length;
  const tRow = ws.getRow(totRowNum);
  tRow.getCell(1).value = 'TOTAL';
  tRow.getCell(2).value = { formula: `SUM(B5:B${totRowNum - 1})` };
  tRow.getCell(3).value = { formula: `SUM(C5:C${totRowNum - 1})` };
  tRow.getCell(4).value = { formula: `SUM(D5:D${totRowNum - 1})` };
  tRow.getCell(5).value = { formula: `SUM(E5:E${totRowNum - 1})` };
  tRow.getCell(6).value = { formula: `SUM(F5:F${totRowNum - 1})` };
  tRow.getCell(7).value = { formula: `SUM(G5:G${totRowNum - 1})` };
  tRow.getCell(8).value = { formula: `IF(C${totRowNum}=0,0,D${totRowNum}/C${totRowNum})` };
  tRow.getCell(9).value = { formula: `IF(B${totRowNum}=0,0,C${totRowNum}/B${totRowNum})` };
  tRow.getCell(8).numFmt = '0.0%';
  tRow.getCell(9).numFmt = '0.0%';
  tRow.height = 26;
  tRow.eachCell((cell, col) => {
    cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFDBEAFE' } };
    cell.font = { bold: true, size: 11, name: 'Calibri', color: { argb: 'FF1E3A8A' } };
    cell.border = BORDER_THIN;
    cell.alignment = { vertical: 'middle', horizontal: col === 1 ? 'left' : 'center' };
  });

  // Conditional formatting data bars on Execution Progress
  ws.addConditionalFormatting({
    ref: `I5:I${totRowNum}`,
    rules: [
      { type: 'dataBar', minLength: 0, maxLength: 100, cfvo: [{ type: 'num', value: 0 }, { type: 'num', value: 1 }], color: { argb: 'FF2563EB' } },
    ],
  });

  // Priority breakdown table
  ws.getCell('A11').value = 'Breakdown by Priority';
  ws.getCell('A11').font = { bold: true, size: 13, color: { argb: 'FF0F172A' } };
  const pHead = ws.getRow(12);
  ['Priority', 'Mobile', 'Website', 'Security', 'Performance', 'Total'].forEach((h, i) => {
    const c = pHead.getCell(i + 1);
    c.value = h;
    c.fill = HEADER_FILL;
    c.font = HEADER_FONT;
    c.border = BORDER_THIN;
    c.alignment = { horizontal: 'center', vertical: 'middle' };
  });
  ['Critical', 'High', 'Medium', 'Low'].forEach((prio, idx) => {
    const r = 13 + idx;
    const row = ws.getRow(r);
    row.getCell(1).value = prio;
    sheetMeta.forEach((m, si) => {
      row.getCell(2 + si).value = { formula: `COUNTIF('${m.name}'!L2:L${m.count + 1},"${prio}")` };
    });
    row.getCell(6).value = { formula: `SUM(B${r}:E${r})` };
    row.eachCell((cell, col) => {
      cell.border = BORDER_THIN;
      cell.alignment = { horizontal: col === 1 ? 'left' : 'center', vertical: 'middle' };
    });
  });

  ws.getCell('A19').value = 'Notes:';
  ws.getCell('A19').font = { bold: true, size: 11 };
  ws.getCell('A20').value = '• Generated strictly from actual SmartPaint AI repository files (Android Java, React/Vite, PHP/MySQL).';
  ws.getCell('A21').value = '• Update Execution Status via dropdowns as automated/manual runs complete; dashboard updates automatically.';
  ws.getCell('A22').value = '• Verified static security findings are documented in testing/security/reports/static_security_report.md.';
}

async function main() {
  const mobile = buildMobileCases();
  const web = buildWebCases();
  const security = buildSecurityCases();
  const perf = buildPerformanceCases();

  const all = [...mobile, ...web, ...security, ...perf];
  const ids = new Set(all.map((c) => c.id));
  if (mobile.length !== 300 || web.length !== 300 || security.length !== 300 || perf.length !== 300) {
    throw new Error(`Expected 300 each, got M=${mobile.length} W=${web.length} S=${security.length} P=${perf.length}`);
  }
  if (ids.size !== 1200) {
    throw new Error(`Expected 1200 unique IDs, got ${ids.size}`);
  }

  const wb = new ExcelJS.Workbook();
  wb.creator = 'SmartPaint AI QA Automation Framework';
  wb.created = new Date();

  const sheetMeta = [
    { name: 'Mobile Application Testing', rows: mobile, count: mobile.length },
    { name: 'Website Testing', rows: web, count: web.length },
    { name: 'Security Testing', rows: security, count: security.length },
    { name: 'Load and Performance Testing', rows: perf, count: perf.length },
  ];

  for (const m of sheetMeta) {
    populateTestSheet(wb, m.name, m.rows);
  }
  buildSummaryDashboard(wb, sheetMeta);

  await wb.xlsx.writeFile(OUT_PATH);
  console.log(`SUCCESS: Generated ${OUT_PATH}`);
  console.log(`Counts => Mobile: ${mobile.length}, Website: ${web.length}, Security: ${security.length}, Performance: ${perf.length}, Unique Total: ${ids.size}`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
