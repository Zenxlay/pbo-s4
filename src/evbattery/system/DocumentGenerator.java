package evbattery.system;

import org.apache.poi.xwpf.usermodel.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;

public class DocumentGenerator {

    public static boolean buatSertifikat(User user, Baterai baterai) {
        String templatePath = "Template_Sertifikasi.docx"; 
        String outputPath = "Sertifikat_" + user.getNama() + "_" + baterai.getIdBaterai() + ".docx";

        try (FileInputStream fis = new FileInputStream(templatePath);
             XWPFDocument doc = new XWPFDocument(fis)) {

            // 1. Ganti teks di paragraf biasa
            for (XWPFParagraph p : doc.getParagraphs()) {
                gantiTeks(p, user, baterai);
            }

            // 2. Ganti teks jika posisinya berada di dalam Tabel (Sangat krusial untuk Word)
            for (XWPFTable tbl : doc.getTables()) {
                for (XWPFTableRow row : tbl.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph p : cell.getParagraphs()) {
                            gantiTeks(p, user, baterai);
                        }
                    }
                }
            }

            // Menyimpan dokumen sebagai .docx terlebih dahulu
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                doc.write(fos);
            }
            
            // --- PROSES KONVERSI KE PDF MENGGUNAKAN SPIRE.DOC ---
            com.spire.doc.Document pdfDoc = new com.spire.doc.Document();
            pdfDoc.loadFromFile(outputPath); // Membaca file DOCX yang baru dibuat
            
            // Mengubah nama file output dari .docx menjadi .pdf
            String outputPdfPath = outputPath.replace(".docx", ".pdf");
            pdfDoc.saveToFile(outputPdfPath, com.spire.doc.FileFormat.PDF); // Simpan sebagai PDF
            // ----------------------------------------------------

            return true;

        } catch (Exception e) {
            System.err.println("Gagal membuat dokumen: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private static void gantiTeks(XWPFParagraph p, User user, Baterai baterai) {
        List<XWPFRun> runs = p.getRuns();
        if (runs != null && !runs.isEmpty()) {
            // Mengambil 1 paragraf utuh untuk mencegah error fragmentasi dari Word
            String teksUtuh = p.getText();
            
            if (teksUtuh != null && teksUtuh.contains("<<")) {
                // Replace data asli
                teksUtuh = teksUtuh.replace("<<NAMA>>", user.getNama());
                teksUtuh = teksUtuh.replace("<<PERAN>>", user.getPeran());
                teksUtuh = teksUtuh.replace("<<ID_BATERAI>>", baterai.getIdBaterai());
                
                // Mengakomodasi jika di template tertulis <<DAYA>> atau <<KWH>>
                String daya = String.format("%.2f kWh", baterai.getKapasitasDesain());
                teksUtuh = teksUtuh.replace("<<DAYA>>", daya);
                teksUtuh = teksUtuh.replace("<<KWH>>", daya);
                
                // Mengakomodasi jika di template tertulis <<KESEHATAN>> atau <<SOH>>
                String soh = String.format("%.0f%%", baterai.getHealth());
                teksUtuh = teksUtuh.replace("<<KESEHATAN>>", soh);
                teksUtuh = teksUtuh.replace("<<SOH>>", soh);
                
                teksUtuh = teksUtuh.replace("<<STATUS>>", baterai.getStatusSertifikasi());

                // Hapus pecahan teks lama yang berantakan
                for (int i = runs.size() - 1; i >= 0; i--) {
                    p.removeRun(i);
                }
                
                // Masukkan teks yang sudah rapi ke dalam dokumen
                XWPFRun newRun = p.createRun();
                newRun.setText(teksUtuh);
                newRun.setFontFamily("Calibri"); // Menjaga font agar tetap standar
                newRun.setFontSize(12);
            }
        }
    }
}