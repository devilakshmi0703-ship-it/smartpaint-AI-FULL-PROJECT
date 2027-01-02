/**
 * Validates Complete_Software_Testing_Suite.xlsx structure, counts, unique IDs, and formulas.
 */
const path = require('path');
const ExcelJS = require('exceljs');

const XLSX_PATH = path.resolve(__dirname, 'Complete_Software_Testing_Suite.xlsx');

async function main() {
  const wb = new ExcelJS.Workbook();
  await wb.xlsx.readFile(XLSX_PATH);

  const expectedSheets = [
    { name: 'Mobile Application Testing', count: 300, prefix: 'MOB-' },
    { name: 'Website Testing', count: 300, prefix: 'WEB-' },
    { name: 'Security Testing', count: 300, prefix: 'SEC-' },
    { name: 'Load and Performance Testing', count: 300, prefix: 'PERF-' },
  ];

  const allIds = new Set();
  const actualNames = wb.worksheets.map((w) => w.name);
  console.log('Worksheets found:', actualNames);

  if (actualNames.length !== 5) {
    throw new Error(`Expected exactly 5 worksheets, found ${actualNames.length}`);
  }

  for (const exp of expectedSheets) {
    const ws = wb.getWorksheet(exp.name);
    if (!ws) throw new Error(`Missing worksheet: ${exp.name}`);
    let count = 0;
    let notExecCount = 0;
    ws.eachRow((row, rowNumber) => {
      if (rowNumber === 1) return;
      const id = String(row.getCell(1).value || '').trim();
      if (!id.startsWith(exp.prefix)) {
        throw new Error(`Invalid ID "${id}" on ${exp.name} row ${rowNumber}`);
      }
      if (allIds.has(id)) {
        throw new Error(`Duplicate ID "${id}" found!`);
      }
      allIds.add(id);
      const status = String(row.getCell(11).value || '').trim();
      if (status === 'Not Executed') notExecCount++;
      count++;
    });
    if (count !== exp.count) {
      throw new Error(`${exp.name}: expected ${exp.count} rows, got ${count}`);
    }
    console.log(`  OK ${exp.name}: ${count} cases (${notExecCount} Not Executed)`);
  }

  if (allIds.size !== 1200) {
    throw new Error(`Expected 1200 unique IDs, got ${allIds.size}`);
  }

  const dash = wb.getWorksheet('Summary Dashboard');
  if (!dash) throw new Error('Missing Summary Dashboard worksheet');
  const b5 = dash.getCell('B5').value;
  const b9 = dash.getCell('B9').value;
  if (!b5?.formula || !b9?.formula) {
    throw new Error('Summary Dashboard formulas missing!');
  }
  console.log(`  OK Summary Dashboard formulas verified: B5=${b5.formula}, B9=${b9.formula}`);
  console.log('VALIDATION PASSED: 1,200 unique test cases across 5 valid worksheets.');
}

main().catch((err) => {
  console.error('VALIDATION FAILED:', err.message);
  process.exit(1);
});
