package com.budgettracker.service.impl;

import com.budgettracker.dao.TransactionDao;
import com.budgettracker.dto.request.TransactionRequest;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.Transaction;
import com.budgettracker.service.TransactionService;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionDao transactionDao;

    @Override
    public Transaction create(TransactionRequest req) {
        Transaction transaction = Transaction.builder()
                .amount(req.getAmount())
                .type(req.getType())
                .description(req.getDescription())
                .transactionDate(req.getTransactionDate())
                .userId(req.getUserId())
                .categoryId(req.getCategoryId())
                .build();
        return transactionDao.save(transaction);
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        return transactionDao.findById(id);
    }

    @Override
    public List<Transaction> findByUserId(Long userId) {
        return transactionDao.findByUserId(userId);
    }

    @Override
    public List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end) {
        return transactionDao.findByUserIdAndDateBetween(userId, start, end);
    }

    @Override
    public List<Transaction> findByCategoryId(Long categoryId) {
        return transactionDao.findByCategoryId(categoryId);
    }

    @Override
    public Transaction update(Long id, TransactionRequest req) {
        Transaction existing = transactionDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("İşlem bulunamadı"));
        existing.setAmount(req.getAmount());
        existing.setType(req.getType());
        existing.setDescription(req.getDescription());
        existing.setTransactionDate(req.getTransactionDate());
        existing.setCategoryId(req.getCategoryId());
        return transactionDao.update(existing);
    }

    @Override
    public void delete(Long id) {
        transactionDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("İşlem bulunamadı"));
        transactionDao.delete(id);
    }

    @Override
    public String exportToCsv(Long userId) {
        List<Transaction> list = transactionDao.findByUserId(userId);
        StringBuilder csv = new StringBuilder("id,amount,type,description,date,categoryId\n");
        for (Transaction t : list) {
            csv.append(t.getId()).append(",")
                    .append(t.getAmount()).append(",")
                    .append(t.getType()).append(",")
                    .append(t.getDescription() != null ? t.getDescription() : "").append(",")
                    .append(t.getTransactionDate()).append(",")
                    .append(t.getCategoryId()).append("\n");
        }
        return csv.toString();
    }

    @Override
    public byte[] exportToPdf(Long userId) {
        List<Transaction> list    = transactionDao.findByUserId(userId);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document         = new Document();
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("Islem Raporu", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            Font h = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            for (String col : new String[]{"ID","Tutar","Tip","Aciklama","Tarih","Kategori ID"})
                table.addCell(new PdfPCell(new Phrase(col, h)));
            for (Transaction t : list) {
                table.addCell(String.valueOf(t.getId()));
                table.addCell(t.getAmount().toString());
                table.addCell(t.getType().toString());
                table.addCell(t.getDescription() != null ? t.getDescription() : "");
                table.addCell(t.getTransactionDate().toString());
                table.addCell(String.valueOf(t.getCategoryId()));
            }
            document.add(table);
        } catch (Exception e) {
            throw new RuntimeException("PDF oluşturulamadı: " + e.getMessage(), e);
        } finally {
            document.close();
        }
        return out.toByteArray();
    }
}