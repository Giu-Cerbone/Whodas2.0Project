const { PDFParse } = require('pdf-parse');
const fs = require('fs');

const data = fs.readFileSync('I:\\Progetti\\Whodas2.0Project\\Vademecum_per_la_somministrazione_del_questionario_Whodas_2.0.pdf');

// pdf-parse v2.x uses a different API - let's try the default export
const pdfParse = require('pdf-parse/lib/pdf-parse.js');
pdfParse(data).then(result => {
    console.log(result.text);
}).catch(console.error);