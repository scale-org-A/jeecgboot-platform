/**
 * 标书 Markdown -> Word(.docx) 转换脚本（临时工具，用完可删）
 * 支持：# 标题、表格、引用块、列表、行内加粗、图片（自动嵌入并按页宽缩放）
 */
const fs = require('fs');
const path = require('path');
const {
  Document, Packer, Paragraph, TextRun, HeadingLevel, AlignmentType,
  Table, TableRow, TableCell, WidthType, BorderStyle, ImageRun, ShadingType,
} = require('docx');

const mdPath = process.argv[2];
const outPath = process.argv[3];
const baseDir = path.dirname(mdPath);
const lines = fs.readFileSync(mdPath, 'utf8').split(/\r?\n/);

const MAX_IMG_WIDTH = 600; // A4 正文可用宽度（像素，96dpi）

/** 读取 PNG 尺寸 */
function pngSize(file) {
  const buf = fs.readFileSync(file);
  return { buf, width: buf.readUInt32BE(16), height: buf.readUInt32BE(20) };
}

/** 解析行内 **加粗**，返回 TextRun 数组 */
function inlineRuns(text, opts = {}) {
  const runs = [];
  const parts = text.split(/(\*\*[^*]+\*\*)/g);
  for (const p of parts) {
    if (!p) continue;
    if (/^\*\*[^*]+\*\*$/.test(p)) {
      runs.push(new TextRun({ text: p.slice(2, -2), bold: true, size: opts.size, font: { eastAsia: '宋体' } }));
    } else {
      runs.push(new TextRun({ text: p, size: opts.size, font: { eastAsia: '宋体' } }));
    }
  }
  return runs;
}

/** 图片段落 */
function imageParagraph(file) {
  const abs = path.resolve(baseDir, file);
  if (!fs.existsSync(abs)) {
    return [new Paragraph({ children: [new TextRun({ text: `[缺失图片: ${file}]`, color: 'FF0000' })] })];
  }
  const { buf, width, height } = pngSize(abs);
  let w = width, h = height;
  if (w > MAX_IMG_WIDTH) { h = Math.round(h * MAX_IMG_WIDTH / w); w = MAX_IMG_WIDTH; }
  return [
    new Paragraph({
      alignment: AlignmentType.CENTER,
      children: [new ImageRun({ type: 'png', data: buf, transformation: { width: w, height: h } })],
    }),
  ];
}

/** 将一行内容（可能含图片）转成段落数组 */
function contentParagraphs(text, opts = {}) {
  const imgMatch = text.match(/!\[[^\]]*\]\(([^)]+)\)/);
  if (imgMatch) return imageParagraph(imgMatch[1]);
  return [new Paragraph({
    children: inlineRuns(text, opts),
    spacing: { after: 120, line: 300 },
    ...opts.paragraphProps,
  })];
}

const children = [];
let i = 0;
while (i < lines.length) {
  const line = lines[i];
  const trimmed = line.trim();

  // 表格
  if (trimmed.startsWith('|')) {
    const rows = [];
    while (i < lines.length && lines[i].trim().startsWith('|')) { rows.push(lines[i].trim()); i++; }
    const parsed = rows
      .map(r => r.replace(/^\||\|$/g, '').split('|').map(c => c.trim()))
      .filter(cells => !cells.every(c => /^:?-{3,}:?$/.test(c))); // 去掉分隔行
    const border = { style: BorderStyle.SINGLE, size: 4, color: '999999' };
    children.push(new Table({
      width: { size: 100, type: WidthType.PERCENTAGE },
      rows: parsed.map((cells, ri) => new TableRow({
        children: cells.map(c => new TableCell({
          shading: ri === 0 ? { type: ShadingType.CLEAR, fill: 'E8EEF7' } : undefined,
          margins: { top: 60, bottom: 60, left: 100, right: 100 },
          children: [new Paragraph({ children: inlineRuns(c, { size: 20 }) })],
        })),
      })),
      borders: { top: border, bottom: border, left: border, right: border, insideHorizontal: border, insideVertical: border },
    }));
    children.push(new Paragraph({ text: '', spacing: { after: 120 } }));
    continue;
  }

  // 标题
  if (/^#\s/.test(trimmed)) {
    const t = trimmed.replace(/^#\s/, '');
    children.push(new Paragraph({
      text: t, heading: HeadingLevel.TITLE, alignment: AlignmentType.CENTER, spacing: { after: 200 },
    })); i++; continue;
  }
  if (/^##\s/.test(trimmed)) {
    children.push(new Paragraph({ text: trimmed.replace(/^##\s/, ''), heading: HeadingLevel.HEADING_1, spacing: { before: 240, after: 160 } }));
    i++; continue;
  }
  if (/^###\s/.test(trimmed)) {
    children.push(new Paragraph({ text: trimmed.replace(/^###\s/, ''), heading: HeadingLevel.HEADING_2, spacing: { before: 200, after: 120 } }));
    i++; continue;
  }

  // 分隔线
  if (/^-{3,}$/.test(trimmed)) { i++; continue; }

  // 代码块（架构图等），等宽字体保留格式
  if (trimmed.startsWith('```')) {
    i++;
    while (i < lines.length && !lines[i].trim().startsWith('```')) {
      children.push(new Paragraph({
        children: [new TextRun({ text: lines[i], font: { ascii: 'Consolas', eastAsia: '宋体' }, size: 18 })],
        spacing: { after: 0, line: 260 },
      }));
      i++;
    }
    i++; // 跳过结尾 ```
    children.push(new Paragraph({ text: '', spacing: { after: 120 } }));
    continue;
  }

  // 无序列表
  if (/^-\s/.test(trimmed)) {
    children.push(new Paragraph({
      children: inlineRuns(trimmed.replace(/^-\s/, '')),
      bullet: { level: 0 }, spacing: { after: 80 },
    })); i++; continue;
  }

  // 有序列表
  if (/^\d+\.\s/.test(trimmed)) {
    children.push(new Paragraph({
      children: inlineRuns(trimmed),
      spacing: { after: 80 }, indent: { left: 360 },
    })); i++; continue;
  }

  // 引用块
  if (trimmed.startsWith('>')) {
    const content = trimmed.replace(/^>\s?/, '');
    if (content) children.push(...contentParagraphs(content, { size: 21 }));
    i++; continue;
  }

  // 空行
  if (!trimmed) { i++; continue; }

  // 普通段落
  children.push(...contentParagraphs(trimmed));
  i++;
}

const doc = new Document({
  styles: {
    default: {
      document: { run: { font: { ascii: 'Times New Roman', eastAsia: '宋体' }, size: 22 } },
    },
  },
  sections: [{
    properties: { page: { margin: { top: 1134, bottom: 1134, left: 1440, right: 1440 } } },
    children,
  }],
});

Packer.toBuffer(doc).then(buf => {
  fs.writeFileSync(outPath, buf);
  console.log('OK: ' + outPath + ' (' + (buf.length / 1024).toFixed(0) + ' KB)');
});
