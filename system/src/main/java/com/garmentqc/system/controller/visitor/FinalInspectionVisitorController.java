package com.garmentqc.system.controller.visitor;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.garmentqc.system.dto.FinalInspectionProgressResponse;
import com.garmentqc.system.dto.FinalInspectionResponse;
import com.garmentqc.system.enums.FinalInspectionPurpose;
import com.garmentqc.system.enums.FinalInspectionResult;
import com.garmentqc.system.model.User;
import com.garmentqc.system.service.FinalInspectionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("visitor/final/inspections")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('VISITOR')")
public class FinalInspectionVisitorController {

    private final FinalInspectionService finalInspectionService;

    @GetMapping("/all")
    public ResponseEntity<List<FinalInspectionResponse>> getAll(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(finalInspectionService.getAll(currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinalInspectionResponse> getById(@PathVariable String id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(finalInspectionService.getById(id, currentUser));
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<FinalInspectionResponse>> getAllPaginated(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) FinalInspectionPurpose purpose,
            @RequestParam(required = false) String buyerId,
            @RequestParam(required = false) String poNumber,
            @RequestParam(required = false) FinalInspectionResult inspectionResult,
            @RequestParam(required = false) String keyword,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,

            @AuthenticationPrincipal User currentUser) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy));

        return ResponseEntity.ok(
                finalInspectionService.getAllPaginated(
                        currentUser,
                        startDate,
                        endDate,
                        purpose,
                        buyerId,
                        poNumber,
                        inspectionResult,
                        keyword,
                        pageable));
    }

    @GetMapping("/progress")
    public ResponseEntity<FinalInspectionProgressResponse> getProgress(@RequestParam String poNumber,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(finalInspectionService.getProgressByPoNumber(poNumber, currentUser));
    }
}