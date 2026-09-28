const PDFParser = require('pdf2json');

const pdfParser = new PDFParser();

pdfParser.on('pdfParser_dataError', (err) => console.error(err));
pdfParser.on('pdfParser_dataReady', (pdfData) => {
  pdfData.Pages.forEach((page, i) => {
    console.log('--- Page', i + 1, '---');
    const texts = page.Texts.map(t => {
      try {
        return t.R.map(r => decodeURIComponent(r.T)).join(' ');
      } catch (e) {
        return t.R.map(r => r.T).join(' ');
      }
    }).join(' ');
    console.log(texts);
  });
});

pdfParser.loadPDF('C:\\Users\\PeppinoUser\\IdeaProjects\\untitled\\04 - 12 item intervistatore.pdf');