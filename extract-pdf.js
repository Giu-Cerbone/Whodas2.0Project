const { PDFParse } = require('pdf-parse');
const fs = require('fs');

const data = fs.readFileSync('C:\\Users\\PeppinoUser\\IdeaProjects\\untitled\\04 - 12 item intervistatore.pdf');
const uint8 = new Uint8Array(data);
const parser = new PDFParse(uint8);

parser.load();

const numPages = parser.getInfo().numPages;
console.log('Pages:', numPages);

for (let i = 1; i <= numPages; i++) {
  const text = parser.getText(i);
  console.log('--- Page', i, '---');
  console.log(text);
}