
package com.garmentqc.system.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.garmentqc.system.dto.CuttingInspectionRequest;
import com.garmentqc.system.dto.CuttingInspectionResponse;
import com.garmentqc.system.enums.CuttingProcessCheck;
import com.garmentqc.system.exception.BadRequestException;
import com.garmentqc.system.exception.ResourceNotFoundException;
import com.garmentqc.system.exception.UnauthorizedException;
import com.garmentqc.system.model.Attendance;
import com.garmentqc.system.model.Buyer;
import com.garmentqc.system.model.CuttingDefectType;
import com.garmentqc.system.model.CuttingInspection;
import com.garmentqc.system.model.CuttingInspectionItem;
import com.garmentqc.system.model.Line;
import com.garmentqc.system.model.Style;
import com.garmentqc.system.model.User;
import com.garmentqc.system.repository.AttendanceRepository;
import com.garmentqc.system.repository.BuyerRepository;
import com.garmentqc.system.repository.CuttingDefectTypeRepository;
import com.garmentqc.system.repository.CuttingInspectionItemRepository;
import com.garmentqc.system.repository.CuttingInspectionRepository;
import com.garmentqc.system.repository.LineRepository;
import com.garmentqc.system.repository.StyleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CuttingInspectionService {

        private static final ZoneId ZONE = ZoneId.of("Asia/Jakarta");

        private final CuttingInspectionRepository inspectionRepository;
        private final CuttingInspectionItemRepository itemRepository;
        private final CuttingDefectTypeRepository defectTypeRepository;
        private final LineRepository lineRepository;
        private final AttendanceRepository attendanceRepository;
        private final BuyerRepository buyerRepository;
        private final StyleRepository styleRepository;

        @Transactional
        public CuttingInspectionResponse create(
                        CuttingInspectionRequest request,
                        User submittedBy) {

                validateCanCreate(submittedBy);
                validateAttendance(submittedBy);
                validateItems(request);

                Line line = getActiveCuttingLine(request.getLineId());

                CuttingInspection inspection = new CuttingInspection();
                inspection.setProcessCheck(request.getProcessCheck());
                inspection.setLine(line);
                inspection.setSubmittedBy(submittedBy);
                inspection.setComment(request.getComment());

                inspection = inspectionRepository.save(inspection);

                saveItems(inspection, request);

                return toResponse(inspection);
        }

        @Transactional(readOnly = true)
        public List<CuttingInspectionResponse> getAll(User currentUser) {

                validateCuttingSection(currentUser);

                if ("USER".equals(currentUser.getRole().name())) {

                        return inspectionRepository
                                        .findBySubmittedById(currentUser.getId())
                                        .stream()
                                        .map(this::toResponse)
                                        .toList();
                }

                return inspectionRepository.findAll()
                                .stream()
                                .map(this::toResponse)
                                .toList();
        }

        @Transactional(readOnly = true)
        public Page<CuttingInspectionResponse> getAllPaginated(
                        User currentUser,
                        String buyer,
                        String style,
                        Pageable pageable) {

                validateCuttingSection(currentUser);

                buyer = buyer == null ? "" : buyer.trim();
                style = style == null ? "" : style.trim();

                Page<CuttingInspection> inspections;

                if ("USER".equals(currentUser.getRole().name())) {

                        inspections = inspectionRepository.findFilteredByUser(
                                        currentUser.getId(),
                                        buyer,
                                        style,
                                        pageable);

                } else {

                        inspections = inspectionRepository.findFiltered(
                                        buyer,
                                        style,
                                        pageable);
                }

                List<String> inspectionIds = inspections.getContent()
                                .stream()
                                .map(CuttingInspection::getId)
                                .toList();

                Map<String, List<CuttingInspectionItem>> itemsByInspection = inspectionIds.isEmpty()
                                ? Map.of()
                                : itemRepository.findAllWithDetailsByInspectionIds(inspectionIds)
                                                .stream()
                                                .collect(Collectors.groupingBy(
                                                                item -> item.getCuttingInspection().getId()));

                return inspections.map(inspection -> toPaginationResponse(
                                inspection,
                                itemsByInspection.getOrDefault(
                                                inspection.getId(),
                                                List.of())));
        }

        @Transactional(readOnly = true)
        public CuttingInspectionResponse getById(
                        String id,
                        User currentUser) {

                if (id == null || id.isBlank()) {
                        throw new BadRequestException("ID laporan wajib diisi");
                }

                CuttingInspection inspection = inspectionRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Laporan cutting tidak ditemukan"));

                validateCanAccessInspection(inspection, currentUser);

                return toResponse(inspection);
        }

        @Transactional
        public CuttingInspectionResponse update(
                        String id,
                        CuttingInspectionRequest request,
                        User currentUser) {

                if (id == null || id.isBlank()) {
                        throw new BadRequestException("ID laporan wajib diisi");
                }

                CuttingInspection inspection = inspectionRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Laporan cutting tidak ditemukan"));

                validateCanAccessInspection(inspection, currentUser);
                validateItems(request);

                Line line = getActiveCuttingLine(request.getLineId());

                inspection.setProcessCheck(request.getProcessCheck());
                inspection.setLine(line);
                inspection.setComment(request.getComment());

                inspection = inspectionRepository.save(inspection);

                deleteItems(inspection);
                saveItems(inspection, request);

                return toResponse(inspection);
        }

        @Transactional
        public void delete(
                        String id,
                        User currentUser) {

                if (id == null || id.isBlank()) {
                        throw new BadRequestException("ID laporan wajib diisi");
                }

                CuttingInspection inspection = inspectionRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Laporan cutting tidak ditemukan"));

                validateCanAccessInspection(inspection, currentUser);

                deleteItems(inspection);
                inspectionRepository.delete(inspection);
        }

        @Transactional
        public CuttingInspectionResponse patchComment(
                        String id,
                        String comment,
                        User currentUser) {

                if (id == null || id.isBlank()) {
                        throw new BadRequestException("ID laporan wajib diisi");
                }

                CuttingInspection inspection = inspectionRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Laporan cutting tidak ditemukan"));

                validateCanAccessInspection(inspection, currentUser);

                inspection.setComment(comment);

                return toResponse(inspectionRepository.save(inspection));
        }

        @Transactional(readOnly = true)
        public List<CuttingDefectType> searchDefectTypes(
                        CuttingProcessCheck processCheck,
                        String search,
                        User currentUser) {

                validateCuttingSection(currentUser);

                if (processCheck == null) {
                        throw new BadRequestException(
                                        "Proses cutting harus dipilih");
                }

                if (search == null || search.isBlank()) {

                        return defectTypeRepository
                                        .findByProcessCheckAndActiveTrue(processCheck);
                }

                return defectTypeRepository
                                .findByProcessCheckAndActiveTrueAndNameContainingIgnoreCase(
                                                processCheck,
                                                search.trim());
        }

        private void saveItems(
                        CuttingInspection inspection,
                        CuttingInspectionRequest request) {

                for (CuttingInspectionRequest.StyleItemRequest itemRequest : request.getItems()) {

                        Style style = getOrCreateStyle(
                                        itemRequest.getBuyerId(),
                                        itemRequest.getStyleCode());

                        String lot = requireText(
                                        itemRequest.getLot(),
                                        "Lot wajib diisi");

                        String operatorName = requireText(
                                        itemRequest.getOperatorName(),
                                        "Nama operator wajib diisi");

                        CuttingDefectType defectType = null;

                        Integer quantityDefect = itemRequest.getQuantityDefect();

                        if (quantityDefect != null && quantityDefect > 0) {

                                String defectTypeId = itemRequest.getDefectTypeId();

                                if (defectTypeId == null || defectTypeId.isBlank()) {
                                        throw new BadRequestException(
                                                        "Defect type wajib dipilih jika quantity defect lebih dari 0");
                                }

                                defectType = defectTypeRepository.findById(defectTypeId)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Cutting defect type tidak ditemukan: "
                                                                                + defectTypeId));

                                validateDefectType(
                                                defectType,
                                                request.getProcessCheck());
                        }

                        CuttingInspectionItem item = new CuttingInspectionItem();

                        item.setCuttingInspection(inspection);
                        item.setStyle(style);
                        item.setLot(lot);
                        item.setOperatorName(operatorName);
                        item.setDefectType(defectType);
                        item.setQuantityInspect(itemRequest.getQuantityInspect());
                        item.setQuantityDefect(quantityDefect);

                        itemRepository.save(item);
                }
        }

        private Style getOrCreateStyle(
                        String buyerId,
                        String styleCode) {

                String validBuyerId = requireText(
                                buyerId,
                                "Buyer wajib dipilih");

                String normalizedStyleCode = requireText(
                                styleCode,
                                "Style code wajib diisi");

                Buyer buyer = buyerRepository.findById(validBuyerId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Buyer tidak ditemukan"));

                return styleRepository
                                .findByBuyer_IdAndStyleCodeIgnoreCase(
                                                buyer.getId(),
                                                normalizedStyleCode)
                                .orElseGet(() -> {

                                        Style style = new Style();

                                        style.setBuyer(buyer);
                                        style.setStyleCode(normalizedStyleCode);

                                        return styleRepository.save(style);
                                });
        }

        private void validateItems(CuttingInspectionRequest request) {

                if (request == null) {
                        throw new BadRequestException(
                                        "Request tidak boleh kosong");
                }

                if (request.getProcessCheck() == null) {
                        throw new BadRequestException(
                                        "Proses cutting harus dipilih");
                }

                if (request.getLineId() == null || request.getLineId().isBlank()) {
                        throw new BadRequestException(
                                        "Line harus dipilih");
                }

                if (request.getItems() == null || request.getItems().isEmpty()) {
                        throw new BadRequestException(
                                        "Minimal harus ada satu item style");
                }

                Set<String> usedItems = new HashSet<>();

                for (CuttingInspectionRequest.StyleItemRequest item : request.getItems()) {

                        if (item == null) {
                                throw new BadRequestException(
                                                "Item style tidak boleh kosong");
                        }

                        String buyerId = requireText(
                                        item.getBuyerId(),
                                        "Buyer wajib dipilih");

                        String styleCode = requireText(
                                        item.getStyleCode(),
                                        "Style code wajib diisi");

                        String lot = requireText(
                                        item.getLot(),
                                        "Lot wajib diisi");

                        requireText(
                                        item.getOperatorName(),
                                        "Nama operator wajib diisi");

                        String itemKey = buyerId + "|"
                                        + styleCode.toLowerCase(Locale.ROOT) + "|"
                                        + lot.toLowerCase(Locale.ROOT);

                        if (!usedItems.add(itemKey)) {
                                throw new BadRequestException(
                                                "Kombinasi buyer, style, dan lot "
                                                                + "yang sama tidak boleh ditambahkan dua kali");
                        }

                        Integer quantityInspect = item.getQuantityInspect();

                        if (quantityInspect == null || quantityInspect <= 0) {
                                throw new BadRequestException(
                                                "Quantity inspect harus lebih besar dari 0");
                        }

                        Integer quantityDefect = item.getQuantityDefect();

                        if (quantityDefect == null || quantityDefect < 0) {
                                throw new BadRequestException(
                                                "Quantity defect tidak boleh kurang dari 0");
                        }

                        if (quantityDefect > quantityInspect) {
                                throw new BadRequestException(
                                                "Quantity defect tidak boleh melebihi quantity inspect");
                        }

                        String defectTypeId = item.getDefectTypeId();

                        if (quantityDefect > 0
                                        && (defectTypeId == null || defectTypeId.isBlank())) {

                                throw new BadRequestException(
                                                "Defect type wajib dipilih jika quantity defect lebih dari 0");
                        }
                }
        }

        private void validateDefectType(
                        CuttingDefectType defectType,
                        CuttingProcessCheck processCheck) {

                if (!defectType.isActive()) {
                        throw new BadRequestException(
                                        "Cutting defect type tidak aktif: "
                                                        + defectType.getName());
                }

                if (defectType.getProcessCheck() != processCheck) {
                        throw new BadRequestException(
                                        "Jenis defect " + defectType.getName()
                                                        + " tidak sesuai dengan proses "
                                                        + processCheck);
                }
        }

        private void deleteItems(CuttingInspection inspection) {

                List<CuttingInspectionItem> items = itemRepository.findByCuttingInspection(inspection);

                itemRepository.deleteAll(items);
        }

        private void validateAttendance(User user) {

                LocalDate today = LocalDate.now(ZONE);

                Attendance attendance = attendanceRepository
                                .findByUser_IdAndAttendanceDate(
                                                user.getId(),
                                                today)
                                .orElseThrow(() -> new BadRequestException(
                                                "Anda harus melakukan check-in sebelum membuat inspeksi"));

                if (attendance.getCheckInAt() == null) {
                        throw new BadRequestException(
                                        "Anda harus melakukan check-in sebelum membuat inspeksi");
                }

                if (attendance.getCheckOutAt() != null) {
                        throw new BadRequestException(
                                        "Anda sudah melakukan check-out. Tidak dapat membuat inspeksi baru");
                }
        }

        private CuttingInspectionResponse toResponse(
                        CuttingInspection inspection) {

                List<CuttingInspectionItem> items = itemRepository.findByCuttingInspection(inspection);

                return toResponse(inspection, items);
        }

        private CuttingInspectionResponse toResponse(
                        CuttingInspection inspection,
                        List<CuttingInspectionItem> items) {

                Line line = inspection.getLine();
                User submittedBy = inspection.getSubmittedBy();

                List<CuttingInspectionResponse.StyleItemResponse> itemResponses = new ArrayList<>();

                for (CuttingInspectionItem item : items) {

                        CuttingDefectType defectType = item.getDefectType();

                        String defectTypeId = defectType != null
                                        ? defectType.getId()
                                        : null;

                        String defectTypeName = defectType != null
                                        ? defectType.getName()
                                        : null;

                        Style style = item.getStyle();

                        Buyer buyer = style != null
                                        ? style.getBuyer()
                                        : null;

                        String buyerId = buyer != null
                                        ? buyer.getId()
                                        : null;

                        String buyerName = buyer != null
                                        ? buyer.getName()
                                        : null;

                        String styleId = style != null
                                        ? style.getId()
                                        : null;

                        String styleCode = style != null
                                        ? style.getStyleCode()
                                        : null;

                        int quantityInspect = item.getQuantityInspect() == null
                                        ? 0
                                        : item.getQuantityInspect();

                        int quantityDefect = item.getQuantityDefect() == null
                                        ? 0
                                        : item.getQuantityDefect();

                        double defectPercentage = calculatePercentage(
                                        quantityDefect,
                                        quantityInspect);

                        itemResponses.add(
                                        new CuttingInspectionResponse.StyleItemResponse(
                                                        item.getId(),
                                                        buyerId,
                                                        buyerName,
                                                        styleId,
                                                        styleCode,
                                                        item.getLot(),
                                                        item.getOperatorName(),
                                                        quantityInspect,
                                                        quantityDefect,
                                                        defectTypeId,
                                                        defectTypeName,
                                                        defectPercentage));
                }

                return new CuttingInspectionResponse(
                                inspection.getId(),
                                inspection.getProcessCheck(),
                                line.getId(),
                                line.getName(),
                                submittedBy.getId(),
                                submittedBy.getNama(),
                                inspection.getComment(),
                                itemResponses,
                                inspection.getCreatedAt(),
                                inspection.getUpdatedAt());
        }

        private double calculatePercentage(
                        int totalDefect,
                        int quantityInspect) {

                if (quantityInspect <= 0) {
                        return 0.0;
                }

                double percentage = (double) totalDefect / quantityInspect * 100;

                return Math.round(percentage * 100.0) / 100.0;
        }

        private Line getActiveCuttingLine(String lineId) {

                Line line = getActiveLine(lineId);

                if (line.getSection() == null
                                || !"CUTTING".equals(line.getSection().name())) {

                        throw new BadRequestException(
                                        "Laporan cutting hanya boleh menggunakan line CUTTING");
                }

                return line;
        }

        private Line getActiveLine(String lineId) {

                if (lineId == null || lineId.isBlank()) {
                        throw new BadRequestException(
                                        "Line harus dipilih");
                }

                Line line = lineRepository.findById(lineId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Line tidak ditemukan"));

                if (!line.isActive()) {
                        throw new BadRequestException(
                                        "Line tidak aktif");
                }

                return line;
        }

        private void validateCuttingSection(User user) {

                if (user == null || user.getRole() == null) {
                        throw new UnauthorizedException("Akses ditolak");
                }

                String role = user.getRole().name();

                if ("SUPER_ADMIN".equals(role)
                                || "VISITOR".equals(role)) {
                        return;
                }

                if (!"USER".equals(role)
                                && !"ADMIN".equals(role)) {

                        throw new UnauthorizedException("Akses ditolak");
                }

                if (user.getSection() == null
                                || !"CUTTING".equals(user.getSection().name())) {

                        throw new UnauthorizedException(
                                        "Akses hanya untuk pengguna section CUTTING");
                }
        }

        private void validateCanCreate(User user) {

                validateCuttingSection(user);

                if (!"USER".equals(user.getRole().name())) {
                        throw new UnauthorizedException(
                                        "Hanya USER section CUTTING yang boleh membuat laporan");
                }
        }

        private void validateCanAccessInspection(
                        CuttingInspection inspection,
                        User currentUser) {

                validateCuttingSection(currentUser);

                String role = currentUser.getRole().name();

                if ("VISITOR".equals(role)
                                || "SUPER_ADMIN".equals(role)) {
                        return;
                }

                if ("USER".equals(role)) {

                        User submittedBy = inspection.getSubmittedBy();

                        if (submittedBy == null
                                        || !submittedBy.getId().equals(currentUser.getId())) {

                                throw new UnauthorizedException(
                                                "Anda hanya dapat mengakses laporan yang anda input sendiri");
                        }
                }
        }

        private String requireText(
                        String value,
                        String message) {

                if (value == null || value.isBlank()) {
                        throw new BadRequestException(message);
                }

                return value.trim();
        }

        private CuttingInspectionResponse toPaginationResponse(
                        CuttingInspection inspection,
                        List<CuttingInspectionItem> items) {

                Line line = inspection.getLine();
                User submittedBy = inspection.getSubmittedBy();

                List<CuttingInspectionResponse.StyleItemResponse> itemResponses = new ArrayList<>();

                for (CuttingInspectionItem item : items) {

                        Style style = item.getStyle();
                        Buyer buyer = style != null ? style.getBuyer() : null;

                        int quantityInspect = item.getQuantityInspect() == null
                                        ? 0
                                        : item.getQuantityInspect();

                        itemResponses.add(
                                        new CuttingInspectionResponse.StyleItemResponse(
                                                        item.getId(),
                                                        buyer != null ? buyer.getId() : null,
                                                        buyer != null ? buyer.getName() : null,
                                                        style != null ? style.getId() : null,
                                                        style != null ? style.getStyleCode() : null,
                                                        item.getLot(),
                                                        item.getOperatorName(),
                                                        quantityInspect,
                                                        0,
                                                        null,
                                                        null,
                                                        0.0));
                }

                return new CuttingInspectionResponse(
                                inspection.getId(),
                                inspection.getProcessCheck(),
                                line.getId(),
                                line.getName(),
                                submittedBy.getId(),
                                submittedBy.getNama(),
                                inspection.getComment(),
                                itemResponses,
                                inspection.getCreatedAt(),
                                inspection.getUpdatedAt());
        }
}
