package utils;

import java.io.IOException;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class ResumeTextExtractor {

    private static final Pattern EXTRA_SPACES = Pattern.compile("[ \\t]+");
    private static final Pattern EXTRA_NEWLINES = Pattern.compile("\\n{3,}");

    private ResumeTextExtractor() {
    }

    public static String extractText(byte[] pdfBytes) throws IOException {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);

            text = EXTRA_SPACES.matcher(text).replaceAll(" ");
            text = EXTRA_NEWLINES.matcher(text).replaceAll("\n\n");
            return text.trim();
        }
    }
}
