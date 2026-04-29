package rh.api.sistema.configuracion.fup.utilities;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class PieDePaginaTabla extends PdfPageEventHelper {

    private Font font = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.BLACK);

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfPTable table = new PdfPTable(5);
        try {
            table.setWidths(new float[]{20, 20, 20, 20, 20});
            table.setTotalWidth(document.right() - document.left());
            table.setLockedWidth(true);
            table.getDefaultCell().setFixedHeight(20);
            table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);
            table.getDefaultCell().setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.getDefaultCell().setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            table.addCell(new Phrase("Original: Subsecretaría Administrativa", font));
            table.addCell(new Phrase("1a Copia: Interesado", font));
            table.addCell(new Phrase("2a Copia: Centro de Trabajo", font));
            table.addCell(new Phrase("3a Copia: Depto. Personal Región", font));
            table.addCell(new Phrase("4a Copia: Depto. de Pagos", font));

            // Posiciona tabla en pie de página
            table.writeSelectedRows(0, -1, document.left(), document.bottom() - 10 + 30, writer.getDirectContent());

        } catch (DocumentException de) {
            throw new ExceptionConverter(de);
        }
    }
}
