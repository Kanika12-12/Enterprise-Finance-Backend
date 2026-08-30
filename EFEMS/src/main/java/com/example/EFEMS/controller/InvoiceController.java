package com.example.EFEMS.controller;

import com.example.EFEMS.entity.Invoice;
import com.example.EFEMS.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("invoices")
@CrossOrigin(origins = "http://localhost:5177")
public class InvoiceController {

    @Autowired
    private InvoiceRepository invoiceRepository;

    // 1. GET: Fetch all invoices
    @GetMapping
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        List<Invoice> invoices = invoiceRepository.findAll();
        return ResponseEntity.ok(invoices);
    }

    // 2. GET: Fetch invoice by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getInvoiceById(@PathVariable Long id) {
        Optional<Invoice> invoice = invoiceRepository.findById(id);
        if (invoice.isPresent()) {
            return ResponseEntity.ok(invoice.get());
        }
        return ResponseEntity.notFound().build();
    }

    // 3. POST: Create a new invoice
    @PostMapping
    public ResponseEntity<?> createInvoice(@RequestBody Invoice invoice) {
        try {
            // Auto-set current date if missing
            if (invoice.getDate() == null) {
                invoice.setDate(LocalDate.now());
            }

            // Auto-generate formatted Invoice ID if missing (e.g., INV-2026-001)
            if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().trim().isEmpty()) {
                long count = invoiceRepository.count() + 1;
                invoice.setInvoiceNumber("INV-2026-00" + count);
            }

            // Auto-set default status if missing
            if (invoice.getStatus() == null || invoice.getStatus().trim().isEmpty()) {
                invoice.setStatus("PENDING");
            }

            Invoice savedInvoice = invoiceRepository.save(invoice);
            return ResponseEntity.ok(savedInvoice);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error saving invoice: " + e.getMessage());
        }
    }

    // 4. PUT: Update invoice status (e.g., PENDING -> PAID)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateInvoiceStatus(@PathVariable Long id, @RequestParam String status) {
        Optional<Invoice> optionalInvoice = invoiceRepository.findById(id);
        if (optionalInvoice.isPresent()) {
            Invoice invoice = optionalInvoice.get();
            invoice.setStatus(status.toUpperCase());
            invoiceRepository.save(invoice);
            return ResponseEntity.ok(invoice);
        }
        return ResponseEntity.notFound().build();
    }

    // 5. DELETE: Delete an invoice
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInvoice(@PathVariable Long id) {
        if (invoiceRepository.existsById(id)) {
            invoiceRepository.deleteById(id);
            return ResponseEntity.ok("Invoice deleted successfully!");
        }
        return ResponseEntity.notFound().build();
    }
}
