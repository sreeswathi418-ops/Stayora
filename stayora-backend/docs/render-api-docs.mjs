import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const directory = path.dirname(fileURLToPath(import.meta.url));
const source = fs.readFileSync(
  path.join(directory, "STAYORA_BACKEND_API_URLS.md"),
  "utf8",
);

const escapeHtml = (value) => value
  .replaceAll("&", "&amp;")
  .replaceAll("<", "&lt;")
  .replaceAll(">", "&gt;");

const inline = (value) => escapeHtml(value)
  .replace(/`([^`]+)`/g, "<code>$1</code>")
  .replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");

const lines = source.replaceAll("\r\n", "\n").split("\n");
const output = [];
let index = 0;
let inCode = false;
let codeLines = [];
let paragraph = [];
let listOpen = false;

const flushParagraph = () => {
  if (paragraph.length) {
    output.push(`<p>${inline(paragraph.join(" "))}</p>`);
    paragraph = [];
  }
};

const closeList = () => {
  if (listOpen) {
    output.push("</ul>");
    listOpen = false;
  }
};

while (index < lines.length) {
  const line = lines[index];
  if (line.startsWith("```")) {
    flushParagraph();
    closeList();
    if (inCode) {
      output.push(`<pre><code>${escapeHtml(codeLines.join("\n"))}</code></pre>`);
      codeLines = [];
      inCode = false;
    } else {
      inCode = true;
    }
    index += 1;
    continue;
  }
  if (inCode) {
    codeLines.push(line);
    index += 1;
    continue;
  }
  const heading = line.match(/^(#{1,4})\s+(.+)$/);
  if (heading) {
    flushParagraph();
    closeList();
    output.push(`<h${heading[1].length}>${inline(heading[2])}</h${heading[1].length}>`);
    index += 1;
    continue;
  }
  if (line.includes("|") && index + 1 < lines.length
      && /^\s*\|?\s*:?-+/.test(lines[index + 1])) {
    flushParagraph();
    closeList();
    const rows = [];
    while (index < lines.length && lines[index].includes("|")) {
      rows.push(lines[index].trim().replace(/^\||\|$/g, "")
        .split("|").map((cell) => cell.trim()));
      index += 1;
    }
    const header = rows[0];
    const body = rows.slice(2);
    output.push("<table><thead><tr>"
      + header.map((cell) => `<th>${inline(cell)}</th>`).join("")
      + "</tr></thead><tbody>"
      + body.map((row) => "<tr>"
        + row.map((cell) => `<td>${inline(cell)}</td>`).join("")
        + "</tr>").join("")
      + "</tbody></table>");
    continue;
  }
  if (/^-\s+/.test(line)) {
    flushParagraph();
    if (!listOpen) {
      output.push("<ul>");
      listOpen = true;
    }
    output.push(`<li>${inline(line.replace(/^-\s+/, ""))}</li>`);
    index += 1;
    continue;
  }
  if (/^\d+\.\s+/.test(line)) {
    flushParagraph();
    closeList();
    output.push(`<p class="step">${inline(line)}</p>`);
    index += 1;
    continue;
  }
  if (line.trim() === "") {
    flushParagraph();
    closeList();
  } else {
    paragraph.push(line.trim().replace(/\s{2}$/, ""));
  }
  index += 1;
}
flushParagraph();
closeList();

const html = `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>Stayora Backend API URL Reference</title>
<style>
  @page { size: A4; margin: 16mm 14mm 18mm; }
  * { box-sizing: border-box; }
  body { margin: 0; color: #17202a; font: 10.2pt/1.45 Arial, sans-serif; }
  h1 { color: #123c69; font-size: 24pt; border-bottom: 3px solid #2a7f9e; padding-bottom: 8px; }
  h2 { color: #123c69; font-size: 16pt; margin: 24px 0 8px; break-after: avoid; }
  h3 { color: #245a76; font-size: 12.5pt; margin: 18px 0 6px; break-after: avoid; }
  p { margin: 5px 0 9px; }
  code { color: #8b1e3f; background: #f2f4f7; padding: 1px 4px; border-radius: 3px; }
  pre { background: #102a43; color: #f6f8fa; padding: 10px 12px; border-radius: 6px; overflow-wrap: anywhere; white-space: pre-wrap; break-inside: avoid; }
  pre code { color: inherit; background: transparent; padding: 0; }
  table { width: 100%; border-collapse: collapse; margin: 8px 0 14px; font-size: 9pt; break-inside: auto; }
  tr { break-inside: avoid; }
  th { color: white; background: #245a76; text-align: left; }
  th, td { border: 1px solid #b8c7d1; padding: 5px 6px; vertical-align: top; }
  tbody tr:nth-child(even) { background: #f4f8fa; }
  ul { margin: 4px 0 10px 20px; padding: 0; }
  .step { margin-left: 10px; }
</style>
</head>
<body>${output.join("\n")}</body>
</html>`;

fs.writeFileSync(path.join(directory, "STAYORA_BACKEND_API_URLS.html"), html);
