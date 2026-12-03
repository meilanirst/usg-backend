
package com.garmentqc.system.controller.finale;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.garmentqc.system.dto.FinalInspectionLookupResponse;
import com.garmentqc.system.dto.InlineInspectionListResponse;
import com.garmentqc.system.dto.InlineInspectionRequest;
import com.garmentqc.system.dto.InlineInspectionResponse;
import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.service.InlineInspectionExcelService;
import com.garmentqc.system.service.InlineInspectionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/final/inline-inspections")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'USER')")
public class InlineInspectionController {

        private final InlineInspectionService inlineInspectionService;
        private final InlineInspectionExcelService inlineInspectionExcelService;

        @GetMapping("/search/lines")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getLines() {
                return ResponseEntity.ok(inlineInspectionService.getLines());
        }

        @GetMapping("/search/buyers")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getBuyers(
                        @RequestParam(required = false) String keyword) {
                return ResponseEntity.ok(inlineInspectionService.getBuyers(keyword));
        }

        @GetMapping("/search/styles")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getStyles(
                        @RequestParam String buyerId) {
                return ResponseEntity.ok(inlineInspectionService.getStyles(buyerId));
        }

        @GetMapping("/search/colors")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getColors(
                        @RequestParam String styleId) {
                return ResponseEntity.ok(inlineInspectionService.getColors(styleId));
        }

        @GetMapping("/search/accessories")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getAccessories(
                        @RequestParam(required = false) String keyword) {
                return ResponseEntity.ok(inlineInspectionService.getAccessories(keyword));
        }

        @GetMapping("/search/defects")
        public ResponseEntity<List<FinalInspectionLookupResponse>> getDefects(
                        @RequestParam(required = false) String keyword) {
                return ResponseEntity.ok(inlineInspectionService.getDefects(keyword));
        }

        @GetMapping("/paginated")
        public ResponseEntity<Page<InlineInspectionListResponse>> getAllInspections(
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

                        @RequestParam(required = false) InlineInspectionPurpose purpose,
                        @RequestParam(required = false) String lineId,
                        @RequestParam(required = false) String buyerId,
                        @RequestParam(required = false) String keyword,

                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(defaultValue = "inspectionDate") String sortBy,
                        @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

                Pageable pageable = org.springframework.data.domain.PageRequest.of(
                                Math.max(page, 0),
                                Math.max(1, Math.min(size, 100)),
                                Sort.by(direction, sortBy));

                return ResponseEntity.ok(
                                inlineInspectionService.getAllInspections(
                                                startDate,
                                                endDate,
                                                purpose,
                                                lineId,
                                                buyerId,
                                                keyword,
                                                pageable));
        }

        @GetMapping("/{id}")
        public ResponseEntity<InlineInspectionResponse> getInspectionById(
                        @PathVariable String id) {

                return ResponseEntity.ok(
                                inlineInspectionService.getInspectionById(id));
        }

        @PostMapping
        public ResponseEntity<InlineInspectionResponse> createInspection(
                        @Valid @RequestBody InlineInspectionRequest request) {
                InlineInspectionResponse response = inlineInspectionService.createInspection(request);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @PutMapping("/{id}")
        public ResponseEntity<InlineInspectionResponse> updateInspection(@PathVariable String id,
                        @Valid @RequestBody InlineInspectionRequest request) {
                return ResponseEntity.ok(inlineInspectionService.updateInspection(id, request));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteInspection(@PathVariable String id) {
                inlineInspectionService.deleteInspection(id);
                return ResponseEntity.noContent().build();
        }

        @GetMapping("/{id}/excel")
        public ResponseEntity<byte[]> exportInspectionExcel(@PathVariable String id) throws IOException {
                InlineInspectionResponse inspection = inlineInspectionService.getInspectionById(id);
                byte[] excel = inlineInspectionExcelService.generate(inspection);
                String filename = "Inline-Inspection-"
                                + inspection.inspectionDate()
                                // + "_" + inspection.styleCode()
                                + ".xlsx";

                return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(
                                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                                .header(
                                                HttpHeaders.CONTENT_DISPOSITION,
                                                "attachment; filename=\"" + filename + "\"")
                                .body(excel);
        }

}
