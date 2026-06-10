package com.toolbox.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.toolbox.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class FileToolService {

    @Value("${file.upload.path:/tmp/toolbox/uploads}")
    private String uploadPath;

    /** Max file age in milliseconds (1 hour) */
    @Value("${file.upload.expire-ms:3600000}")
    private long fileExpireMs;

    /** fileId -> FileEntry (path + creation time) */
    private final Map<String, FileEntry> fileStore = new ConcurrentHashMap<>();

    public String wordToPdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件为空");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            throw new BusinessException("文件名缺失");
        }
        String lowerName = originalName.toLowerCase();
        if (!lowerName.endsWith(".docx")) {
            throw new BusinessException("仅支持 .docx 格式文件");
        }

        log.info("Word to PDF conversion started: {}", originalName);

        String fileId = UUID.randomUUID().toString();
        String pdfFileName = fileId + ".pdf";

        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            log.error("Failed to create upload directory: {}", uploadPath);
            throw new BusinessException("服务器存储异常，请联系管理员");
        }

        String pdfPath = uploadPath + File.separator + pdfFileName;

        try (InputStream is = file.getInputStream();
             XWPFDocument document = new XWPFDocument(is);
             FileOutputStream fos = new FileOutputStream(pdfPath)) {

            Document pdfDoc = new Document(PageSize.A4, 72, 72, 72, 72);
            PdfWriter.getInstance(pdfDoc, fos);
            pdfDoc.open();

            BaseFont baseFont;
            try {
                baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            } catch (Exception e) {
                log.warn("Chinese font not available, falling back to Helvetica: {}", e.getMessage());
                baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            }
            Font font = new Font(baseFont, 12);

            boolean hasContent = false;
            for (XWPFParagraph para : document.getParagraphs()) {
                String text = para.getText();
                if (text != null && !text.trim().isEmpty()) {
                    Paragraph pdfPara = new Paragraph(text, font);
                    pdfPara.setSpacingAfter(8);
                    pdfDoc.add(pdfPara);
                    hasContent = true;
                } else {
                    pdfDoc.add(new Paragraph(" "));
                }
            }

            if (!hasContent) {
                pdfDoc.add(new Paragraph("（空文档）", font));
            }

            pdfDoc.close();

        } catch (BusinessException e) {
            cleanupFile(pdfPath);
            throw e;
        } catch (IOException e) {
            cleanupFile(pdfPath);
            log.error("IO error during Word to PDF conversion: ", e);
            throw new BusinessException("文件读写错误：" + e.getMessage());
        } catch (DocumentException e) {
            cleanupFile(pdfPath);
            log.error("PDF generation error: ", e);
            throw new BusinessException("PDF 生成失败：" + e.getMessage());
        } catch (Exception e) {
            cleanupFile(pdfPath);
            log.error("Unexpected error during Word to PDF conversion: ", e);
            throw new BusinessException("文件转换失败：" + e.getMessage());
        }

        fileStore.put(fileId, new FileEntry(pdfPath, System.currentTimeMillis()));
        log.info("PDF generated successfully: fileId={}, path={}", fileId, pdfPath);
        return fileId;
    }

    public File getFile(String fileId) {
        FileEntry entry = fileStore.get(fileId);
        if (entry == null) {
            throw new BusinessException("文件不存在或已过期");
        }
        if (isExpired(entry)) {
            fileStore.remove(fileId);
            cleanupFile(entry.path);
            throw new BusinessException("文件已过期，请重新转换");
        }
        File file = new File(entry.path);
        if (!file.exists()) {
            fileStore.remove(fileId);
            throw new BusinessException("文件不存在或已过期");
        }
        return file;
    }

    /**
     * Scheduled cleanup: runs every 10 minutes, removes expired files from disk and memory.
     */
    @Scheduled(fixedRate = 600000)
    public void cleanupExpiredFiles() {
        int cleaned = 0;
        Iterator<Map.Entry<String, FileEntry>> it = fileStore.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, FileEntry> entry = it.next();
            if (isExpired(entry.getValue())) {
                cleanupFile(entry.getValue().path);
                it.remove();
                cleaned++;
            }
        }
        if (cleaned > 0) {
            log.info("Cleaned up {} expired file(s)", cleaned);
        }
    }

    private boolean isExpired(FileEntry entry) {
        return System.currentTimeMillis() - entry.createdAt > fileExpireMs;
    }

    private void cleanupFile(String path) {
        try {
            File f = new File(path);
            if (f.exists() && f.delete()) {
                log.debug("Deleted file: {}", path);
            }
        } catch (Exception e) {
            log.warn("Failed to delete file {}: {}", path, e.getMessage());
        }
    }

    /** Internal record for tracking file path and creation time */
    private static class FileEntry {
        final String path;
        final long createdAt;

        FileEntry(String path, long createdAt) {
            this.path = path;
            this.createdAt = createdAt;
        }
    }
}
