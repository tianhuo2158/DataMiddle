/**
 * File Parser - Parses various file formats into chart-ready datasets
 * Supported: JSON, CSV, TXT, MD, XLS, XLSX, PDF
 */

export interface ParsedDataset {
  fileName: string
  fileType: string
  headers: string[]
  rows: any[][]
  /** Numeric column indices */
  numericCols: number[]
  /** Suggested chart type based on data shape */
  suggestedChart: 'bar-chart' | 'line-chart' | 'pie-chart' | 'data-table'
  raw: string
}

// ─── CSV / TXT ────────────────────────────────────────────────────────────────
function parseCSV(text: string): { headers: string[]; rows: any[][] } {
  const lines = text.trim().split(/\r?\n/).filter(l => l.trim())
  if (lines.length === 0) return { headers: [], rows: [] }
  const sep = lines[0].includes('\t') ? '\t' : ','
  const parse = (line: string) =>
    line.split(sep).map(cell => cell.replace(/^"|"$/g, '').trim())
  const headers = parse(lines[0])
  const rows = lines.slice(1).map(parse)
  return { headers, rows }
}

// ─── Markdown table ───────────────────────────────────────────────────────────
function parseMarkdown(text: string): { headers: string[]; rows: any[][] } {
  const lines = text.split(/\r?\n/)
  const tableLines = lines.filter(l => l.trim().startsWith('|'))
  if (tableLines.length < 2) {
    // No table, try key:value pairs
    const kv = lines
      .map(l => l.match(/^\s*[-*]?\s*\*{0,2}(.+?)\*{0,2}\s*[:：]\s*(.+)$/))
      .filter(Boolean) as RegExpMatchArray[]
    if (kv.length > 0) {
      return {
        headers: ['指标', '数值'],
        rows: kv.map(m => [m[1].trim(), m[2].trim()])
      }
    }
    return { headers: ['内容'], rows: lines.filter(l => l.trim()).map(l => [l.replace(/^[#*->\s]+/, '').trim()]) }
  }
  const parseCells = (line: string) =>
    line.split('|').slice(1, -1).map(c => c.trim())
  const headers = parseCells(tableLines[0])
  const rows = tableLines.slice(2).map(parseCells) // skip separator line
  return { headers, rows }
}

// ─── JSON ─────────────────────────────────────────────────────────────────────
function parseJSON(text: string): { headers: string[]; rows: any[][] } {
  const data = JSON.parse(text)
  let arr: any[] = Array.isArray(data) ? data : (data.data || data.rows || data.list || data.items || Object.values(data))
  if (!Array.isArray(arr)) arr = [data]
  if (arr.length === 0) return { headers: [], rows: [] }

  if (typeof arr[0] === 'object' && arr[0] !== null && !Array.isArray(arr[0])) {
    const headers = Object.keys(arr[0])
    const rows = arr.map(item => headers.map(h => item[h] ?? ''))
    return { headers, rows }
  }
  if (Array.isArray(arr[0])) {
    const headers = (arr[0] as any[]).map((_, i) => `列${i + 1}`)
    return { headers, rows: arr as any[][] }
  }
  return { headers: ['值'], rows: arr.map(v => [v]) }
}

// ─── XLS / XLSX (binary, no dependency) ──────────────────────────────────────
// Minimal XLSX parser – reads the shared strings and first sheet
function parseXLSX(buffer: ArrayBuffer): { headers: string[]; rows: any[][] } {
  try {
    // Try to find CSV-style data by scanning for printable patterns
    const bytes = new Uint8Array(buffer)
    const text = new TextDecoder('utf-8', { fatal: false }).decode(bytes)

    // XLSX is a ZIP file – look for embedded XML sheet data
    // We'll use a simple regex to extract <v> (value) elements from sharedStrings and sheet
    const sharedStrings: string[] = []
    const ssMatch = text.match(/<sst[^>]*>([\s\S]*?)<\/sst>/)
    if (ssMatch) {
      const items = ssMatch[1].matchAll(/<t[^>]*>([\s\S]*?)<\/t>/g)
      for (const m of items) sharedStrings.push(m[1].replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&#xD;/g, ''))
    }

    const sheetMatch = text.match(/<sheetData>([\s\S]*?)<\/sheetData>/)
    if (!sheetMatch) return fallbackXLS(buffer)

    const rowMatches = [...sheetMatch[1].matchAll(/<row[^>]*>([\s\S]*?)<\/row>/g)]
    const matrix: any[][] = rowMatches.map(rm => {
      const cells = [...rm[1].matchAll(/<c[^>]*t="([^"]*)"[^>]*>[\s\S]*?<v>([\s\S]*?)<\/v>/g)]
      if (cells.length === 0) {
        // cells without type attribute = numbers
        const numCells = [...rm[1].matchAll(/<c[^>]*>[\s\S]*?<v>([\s\S]*?)<\/v>[\s\S]*?<\/c>/g)]
        return numCells.map(c => c[1])
      }
      return cells.map(c => {
        if (c[1] === 's') return sharedStrings[parseInt(c[2])] ?? c[2]
        return c[2]
      })
    }).filter(r => r.length > 0)

    if (matrix.length === 0) return fallbackXLS(buffer)
    const headers = (matrix[0] as string[]).map((h, i) => h || `列${i + 1}`)
    return { headers, rows: matrix.slice(1) }
  } catch {
    return fallbackXLS(buffer)
  }
}

function fallbackXLS(buffer: ArrayBuffer): { headers: string[]; rows: any[][] } {
  // Try to extract printable text from XLS/XLSX binary
  const bytes = new Uint8Array(buffer)
  const texts: string[] = []
  let cur = ''
  for (let i = 0; i < bytes.length; i++) {
    const b = bytes[i]
    if (b >= 32 && b < 127) {
      cur += String.fromCharCode(b)
    } else if (cur.length > 2) {
      texts.push(cur.trim())
      cur = ''
    } else {
      cur = ''
    }
  }
  const words = texts.filter(t => t.length > 1 && !/^[<>/\\{}[\]()]+$/.test(t))
  if (words.length === 0) return { headers: ['数据'], rows: [['无法解析该文件格式']] }
  // Group into rows of ~5 items
  const cols = 5
  const headers = Array.from({ length: cols }, (_, i) => `字段${i + 1}`)
  const rows: string[][] = []
  for (let i = 0; i < words.length && i < 200; i += cols) {
    rows.push(words.slice(i, i + cols))
  }
  return { headers, rows }
}

// ─── PDF text extraction ──────────────────────────────────────────────────────
function parsePDF(buffer: ArrayBuffer): { headers: string[]; rows: any[][] } {
  const bytes = new Uint8Array(buffer)
  const text = new TextDecoder('latin1').decode(bytes)

  // Extract text from BT...ET blocks
  const btBlocks = text.match(/BT[\s\S]*?ET/g) || []
  const lines: string[] = []
  for (const block of btBlocks) {
    const tjMatches = block.match(/\(([^)]+)\)\s*Tj/g) || []
    const tjArr = block.match(/\[([^\]]+)\]\s*TJ/g) || []
    for (const m of tjMatches) {
      const val = m.match(/\(([^)]+)\)/)?.[1]
      if (val && val.trim()) lines.push(decodeURIComponent(escape(val)).trim())
    }
    for (const m of tjArr) {
      const vals = [...m.matchAll(/\(([^)]+)\)/g)].map(x => x[1])
      if (vals.length) lines.push(vals.join('').trim())
    }
  }

  if (lines.length === 0) {
    // Fallback: extract readable ASCII strings
    const rawText = text.replace(/[^\x20-\x7E\n]/g, ' ').trim()
    const chunks = rawText.split(/\s{2,}/).filter(s => s.length > 1)
    return { headers: ['PDF内容'], rows: chunks.slice(0, 50).map(s => [s]) }
  }

  // Try to detect tabular structure
  const rows: string[][] = []
  for (const line of lines) {
    const parts = line.split(/\s{2,}|\t/).filter(Boolean)
    if (parts.length >= 2) rows.push(parts)
    else if (parts.length === 1) rows.push([parts[0]])
  }

  if (rows.length >= 2 && rows[0].length > 1) {
    return { headers: rows[0], rows: rows.slice(1) }
  }
  return { headers: ['PDF文本'], rows: rows.length > 0 ? rows : [['未检测到结构化数据']] }
}

// ─── Detect numeric columns ──────────────────────────────────────────────────
function detectNumericCols(rows: any[][], sampleSize = 10): number[] {
  if (rows.length === 0) return []
  const sample = rows.slice(0, sampleSize)
  const colCount = Math.max(...sample.map(r => r.length))
  const numeric: number[] = []
  for (let ci = 0; ci < colCount; ci++) {
    const vals = sample.map(r => r[ci]).filter(v => v !== undefined && v !== '')
    if (vals.length === 0) continue
    const numVals = vals.filter(v => !isNaN(parseFloat(String(v).replace(/[¥$,%]/g, ''))))
    if (numVals.length / vals.length >= 0.6) numeric.push(ci)
  }
  return numeric
}

// ─── Suggest chart type ───────────────────────────────────────────────────────
function suggestChart(headers: string[], rows: any[][], numericCols: number[]): ParsedDataset['suggestedChart'] {
  if (rows.length === 0) return 'data-table'
  if (rows.length <= 8 && numericCols.length === 1) return 'pie-chart'
  if (numericCols.length >= 1 && rows.length >= 2) {
    const hasTimeLike = headers.some(h => /日期|时间|月|年|周|date|time|month|year/i.test(String(h)))
    return hasTimeLike ? 'line-chart' : 'bar-chart'
  }
  return 'data-table'
}

// ─── Main entry ───────────────────────────────────────────────────────────────
export async function parseFile(file: File): Promise<ParsedDataset> {
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  const fileType = ext

  const readText = (): Promise<string> =>
    new Promise((resolve, reject) => {
      const r = new FileReader()
      r.onload = e => resolve(e.target?.result as string)
      r.onerror = reject
      r.readAsText(file, 'utf-8')
    })

  const readBuffer = (): Promise<ArrayBuffer> =>
    new Promise((resolve, reject) => {
      const r = new FileReader()
      r.onload = e => resolve(e.target?.result as ArrayBuffer)
      r.onerror = reject
      r.readAsArrayBuffer(file)
    })

  let headers: string[] = []
  let rows: any[][] = []
  let raw = ''

  try {
    if (ext === 'json') {
      raw = await readText()
      const parsed = parseJSON(raw)
      headers = parsed.headers
      rows = parsed.rows
    } else if (ext === 'csv') {
      raw = await readText()
      const parsed = parseCSV(raw)
      headers = parsed.headers
      rows = parsed.rows
    } else if (ext === 'txt') {
      raw = await readText()
      // Try CSV first, then line-by-line
      if (raw.includes(',') || raw.includes('\t')) {
        const parsed = parseCSV(raw)
        headers = parsed.headers
        rows = parsed.rows
      } else {
        headers = ['内容']
        rows = raw.split(/\r?\n/).filter(l => l.trim()).map(l => [l.trim()])
      }
    } else if (ext === 'md') {
      raw = await readText()
      const parsed = parseMarkdown(raw)
      headers = parsed.headers
      rows = parsed.rows
    } else if (ext === 'xlsx' || ext === 'xls') {
      const buf = await readBuffer()
      const parsed = parseXLSX(buf)
      headers = parsed.headers
      rows = parsed.rows
    } else if (ext === 'pdf') {
      const buf = await readBuffer()
      const parsed = parsePDF(buf)
      headers = parsed.headers
      rows = parsed.rows
    } else {
      // Unknown: try text
      raw = await readText()
      headers = ['内容']
      rows = raw.split(/\r?\n/).filter(l => l.trim()).map(l => [l.trim()])
    }
  } catch (e) {
    headers = ['解析错误']
    rows = [[String(e)]]
  }

  // Limit rows for display
  rows = rows.slice(0, 500)

  const numericCols = detectNumericCols(rows)
  const suggestedChart = suggestChart(headers, rows, numericCols)

  return {
    fileName: file.name,
    fileType,
    headers,
    rows,
    numericCols,
    suggestedChart,
    raw: raw.slice(0, 2000)
  }
}

// ─── Dataset → Chart-ready series ────────────────────────────────────────────
export function datasetToBarSeries(dataset: ParsedDataset, labelCol = 0, valueCol = -1): { labels: string[]; values: number[] } {
  const vc = valueCol >= 0 ? valueCol : (dataset.numericCols[0] ?? 1)
  const labels = dataset.rows.map(r => String(r[labelCol] ?? ''))
  const values = dataset.rows.map(r => {
    const v = r[vc]
    return parseFloat(String(v).replace(/[¥$,%\s]/g, '')) || 0
  })
  return { labels, values }
}

export function datasetToPieSeries(dataset: ParsedDataset, labelCol = 0, valueCol = -1): { name: string; value: number }[] {
  const vc = valueCol >= 0 ? valueCol : (dataset.numericCols[0] ?? 1)
  return dataset.rows.map(r => ({
    name: String(r[labelCol] ?? ''),
    value: parseFloat(String(r[vc]).replace(/[¥$,%\s]/g, '')) || 0
  }))
}
