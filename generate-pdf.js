const puppeteer = require('puppeteer');
const fs = require('fs');
const path = require('path');

async function generatePDF() {
  const xmlPath = path.join(__dirname, 'modello.xml');
  const pdfPath = path.join(__dirname, 'modello.pdf');
  
  // Read the XML content
  const xmlContent = fs.readFileSync(xmlPath, 'utf-8');
  
  // Create an HTML file that loads the draw.io diagram
  const htmlContent = `
<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8">
  <title>WHODAS 2.0 Architecture</title>
  <script src="https://viewer.diagrams.net/js/viewer-static.min.js"></script>
  <style>
    body { margin: 0; padding: 0; background: white; }
    #viewer { width: 100vw; height: 100vh; }
  </style>
</head>
<body>
  <div id="viewer"></div>
  <script>
    const xml = \`${xmlContent.replace(/`/g, '\\`').replace(/\$/g, '\\$')}\`;
    
    const viewer = new GraphViewer(document.getElementById('viewer'), {
      xml: xml,
      lightbox: false,
      toolbar: false,
      edit: false,
      title: 'Architettura WHODAS 2.0'
    });
    
    // Wait for diagram to load then print to PDF
    viewer.addEventListener('load', async () => {
      // Give it a moment to render
      setTimeout(() => {
        window.print();
      }, 1000);
    });
  </script>
</body>
</html>
  `;
  
  const htmlPath = path.join(__dirname, 'temp_diagram.html');
  fs.writeFileSync(htmlPath, htmlContent);
  
  const browser = await puppeteer.launch({
    headless: true,
    args: ['--no-sandbox', '--disable-setuid-sandbox', '--disable-gpu']
  });
  
  try {
    const page = await browser.newPage();
    
    // Set viewport for A4 landscape
    await page.setViewport({ width: 1600, height: 1200 });
    
    // Enable print to PDF
    await page.goto(`file://${htmlPath}`, { waitUntil: 'networkidle0', timeout: 60000 });
    
    // Wait for diagram to load
    await page.waitForFunction(() => {
      return document.querySelector('#viewer svg') !== null;
    }, { timeout: 30000 });
    
    // Wait a bit more for complete rendering
    await new Promise(resolve => setTimeout(resolve, 2000));
    
    // Generate PDF
    await page.pdf({
      path: pdfPath,
      format: 'A4',
      landscape: true,
      printBackground: true,
      margin: { top: '10mm', right: '10mm', bottom: '10mm', left: '10mm' }
    });
    
    console.log('PDF generated successfully:', pdfPath);
  } catch (error) {
    console.error('Error generating PDF:', error);
  } finally {
    await browser.close();
    // Clean up temp HTML
    fs.unlinkSync(htmlPath);
  }
}

generatePDF();