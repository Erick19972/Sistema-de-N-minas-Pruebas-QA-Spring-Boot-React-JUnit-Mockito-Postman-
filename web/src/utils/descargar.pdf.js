const descargarPdf = (urlPdf) => {
  if (!urlPdf) return;

  fetch(urlPdf)
    .then((response) => response.blob())
    .then((blob) => {
      const link = document.createElement("a");
      link.href = window.URL.createObjectURL(blob);

      link.download = urlPdf.split('/').pop();

      document.body.appendChild(link);

      link.click();

      document.body.removeChild(link);
    })
    .catch((error) => {
      console.error("Error al descargar el PDF:", error);
    });
};

export default descargarPdf;