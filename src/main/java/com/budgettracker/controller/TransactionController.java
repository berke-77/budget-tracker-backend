package com.budgettracker.controller;

import com.budgettracker.dto.request.TransactionRequest;
import com.budgettracker.dto.response.TransactionResponse;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.Transaction;
import com.budgettracker.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@RequestBody TransactionRequest req) {
        Transaction saved = transactionService.create(req);
        return ResponseEntity.created(URI.create("/api/transactions/" + saved.getId()))
                .body(TransactionResponse.fromTransaction(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(@PathVariable Long id) {
        Transaction t = transactionService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("İşlem bulunamadı"));
        return ResponseEntity.ok(TransactionResponse.fromTransaction(t));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionResponse>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(transactionService.findByUserId(userId).stream()
                .map(TransactionResponse::fromTransaction).collect(Collectors.toList()));
    }

    @GetMapping("/user/{userId}/between")
    public ResponseEntity<List<TransactionResponse>> findByDateBetween(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(transactionService
                .findByUserIdAndDateBetween(userId, startDate, endDate)
                .stream()
                .map(TransactionResponse::fromTransaction)
                .collect(Collectors.toList()));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<TransactionResponse>> findByCategoryId(@PathVariable Long categoryId) {
        return ResponseEntity.ok(transactionService.findByCategoryId(categoryId)
                .stream()
                .map(TransactionResponse::fromTransaction)
                .collect(Collectors.toList()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(@PathVariable Long id,
                                                      @RequestBody TransactionRequest req) {
        Transaction updated = transactionService.update(id, req);
        return ResponseEntity.ok(TransactionResponse.fromTransaction(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.ok("İşlem başarıyla silindi");
    }

    @GetMapping("/user/{userId}/export/csv")
    public ResponseEntity<String> exportCsv(@PathVariable Long userId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(transactionService.exportToCsv(userId));
    }

    @GetMapping("/user/{userId}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long userId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(transactionService.exportToPdf(userId));
    }
}