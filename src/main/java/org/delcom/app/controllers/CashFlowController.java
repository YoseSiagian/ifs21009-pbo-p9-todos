package org.delcom.app.controllers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.entities.CashFlow;
import org.delcom.app.services.CashFlowService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/cash-flows")
public class CashFlowController {
    private final CashFlowService cashFlowService;

    public CashFlowController(CashFlowService cashFlowService) {
        this.cashFlowService = cashFlowService;
    }

    // Menambahkan cashflow baru
    // -------------------------------
    @PostMapping
    public ApiResponse<Map<String, UUID>> createCashFlow(@RequestBody CashFlow cashflow) {
        // cashflow: process POST request
        if (cashflow.getType() == null || cashflow.getType().isEmpty() ||
                cashflow.getSource() == null || cashflow.getSource().isEmpty() ||
                cashflow.getLabel() == null || cashflow.getLabel().isEmpty() ||
                cashflow.getAmount() == null || cashflow.getAmount() == 0 ||
                cashflow.getDescription() == null || cashflow.getDescription().isEmpty()) {
            return new ApiResponse<>("fail", "Data tidak valid", null);
        }

        CashFlow newcashflow = cashFlowService.createCashFlow(cashflow.getType(), cashflow.getSource(),
                cashflow.getLabel(), cashflow.getAmount(), cashflow.getDescription());

        return new ApiResponse<Map<String, UUID>>(
                "success",
                "cashflow berhasil dibuat",
                Map.of("id", newcashflow.getId()));
    }

    // Mendapatkan semua cashflow dengan opsi pencarian
    // -------------------------------
    @GetMapping
    public ApiResponse<Map<String, List<CashFlow>>> getAllCashFlows(@RequestParam(required = false) String search) {
        List<CashFlow> cashflows = cashFlowService.getAllCashFlows(search);
        return new ApiResponse<>(
                "success",
                "Daftar cashflow berhasil diambil",
                Map.of("cash_flows", cashflows));
    }

    // Mendapatkan cashflow berdasarkan ID
    // -------------------------------
    @GetMapping("/{id}")
    public ApiResponse<Map<String, CashFlow>> getCashFlowById(@PathVariable UUID id) {
        CashFlow cashflow = cashFlowService.getCashFlowById(id);

        if (cashflow == null) {
            return new ApiResponse<>(
                    "fail",
                    "Data cashflow tidak ditemukan",
                    null);
        }

        return new ApiResponse<>(
                "success",
                "Data cashflow berhasil diambil",
                Map.of("cash_flow", cashflow));
    }

    // Mendapatkan cashflow berdasarkan Label
    // -------------------------------
    @GetMapping("/labels")
    public ApiResponse<Map<String, List<String>>> getCashFlowLabels() {
        List<String> labels = cashFlowService.getCashFlowLabels();
        // Api Response
        return new ApiResponse<>(
                "success",
                "Data labels berhasil diambil",
                Map.of("labels", labels));
    }

    // Memperbarui cashflow berdasarkan ID
    // -------------------------------
    @PutMapping("/{id}")
    public ApiResponse<CashFlow> updateCashFlow(@PathVariable UUID id,
            @RequestBody CashFlow cashflow) {

        if (cashflow.getType() == null || cashflow.getType().isEmpty() ||
                cashflow.getSource() == null || cashflow.getSource().isEmpty() ||
                cashflow.getLabel() == null || cashflow.getLabel().isEmpty() ||
                cashflow.getAmount() == null || cashflow.getAmount() == 0 ||
                cashflow.getDescription() == null || cashflow.getDescription().isEmpty()) {
            return new ApiResponse<>("fail", "Data tidak valid", null);
        }

        CashFlow updatedCashFlow = cashFlowService.updateCashFlow(id, cashflow.getType(), cashflow.getSource(),
                cashflow.getLabel(), cashflow.getAmount(), cashflow.getDescription());

        if (updatedCashFlow == null) {
            return new ApiResponse<>("fail", "Data cashFlow tidak ditemukan", null);
        }

        return new ApiResponse<>("success", "Data cashFlow berhasil diperbarui", null);
    }

    // Menghapus cashflow berdasarkan ID
    // -------------------------------
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCashFlow(@PathVariable UUID id) {
        boolean status = cashFlowService.deleteCashFlow(id);

        if (!status) {
            return new ApiResponse<>(
                    "fail",
                    "Data cashFlow tidak ditemukan",
                    null);
        }

        return new ApiResponse<>(
                "success",
                "Data cashFlow berhasil dihapus",
                null);
    }
}
