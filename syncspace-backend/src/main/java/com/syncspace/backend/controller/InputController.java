package com.syncspace.backend.controller;

import com.syncspace.backend.entity.Schedule;
import com.syncspace.backend.entity.Transaction;
import com.syncspace.backend.service.MlClientService;
import com.syncspace.backend.service.ScheduleService;
import com.syncspace.backend.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/input")
public class InputController {

    private final MlClientService mlClientService;
    private final ScheduleService scheduleService;
    private final TransactionService transactionService;

    public InputController(MlClientService mlClientService,
                           ScheduleService scheduleService,
                           TransactionService transactionService) {
        this.mlClientService = mlClientService;
        this.scheduleService = scheduleService;
        this.transactionService = transactionService;
    }

    // Endpoint AI Terpusat: 1 pintu untuk To-Do, Kalender, dan Transaksi
    @PostMapping("/parse")
    public ResponseEntity<Object> parseInput(
            @RequestParam Long workspaceId,
            @RequestParam Long userId,
            @RequestParam(required = false) Long assignedTo,
            @RequestBody String rawText) {

        // 1. Panggil FastAPI SEKALI saja
        Map<String, Object> mlResult = mlClientService.parseText(rawText);

        // 2. Cek intent/type dari hasil ML
        String detectedType = String.valueOf(
                mlResult.getOrDefault("intent", mlResult.getOrDefault("type", ""))
        ).toLowerCase();

        // 3. Arahkan ke modul yang sesuai
        if (detectedType.contains("income")
                || detectedType.contains("expense")
                || detectedType.contains("pemasukan")
                || detectedType.contains("pengeluaran")
                || detectedType.contains("masuk")
                || detectedType.contains("keluar")) {
            Transaction savedTx = transactionService.saveFromMlResult(workspaceId, userId, rawText, mlResult);
            return new ResponseEntity<>(savedTx, HttpStatus.CREATED);
        }

        // Default: todo / schedule / event masuk ke ScheduleService
        Schedule savedSchedule = scheduleService.parseAndSaveSchedule(workspaceId, userId, assignedTo, rawText);
        return new ResponseEntity<>(savedSchedule, HttpStatus.CREATED);
    }
}