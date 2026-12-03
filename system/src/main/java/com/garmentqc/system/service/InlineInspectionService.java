
package com.garmentqc.system.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.garmentqc.system.dto.FinalInspectionLookupResponse;
import com.garmentqc.system.dto.InlineAccessoryRequest;
import com.garmentqc.system.dto.InlineInspectionListResponse;
import com.garmentqc.system.dto.InlineInspectionRequest;
import com.garmentqc.system.dto.InlineInspectionResponse;
import com.garmentqc.system.dto.InlineWorkmanshipCommentRequest;
import com.garmentqc.system.enums.InlineInspectionPurpose;
import com.garmentqc.system.enums.Role;
import com.garmentqc.system.enums.Section;
import com.garmentqc.system.exception.BadRequestException;
import com.garmentqc.system.exception.ResourceNotFoundException;
import com.garmentqc.system.exception.UnauthorizedException;
import com.garmentqc.system.model.Accessory;
import com.garmentqc.system.model.Buyer;
import com.garmentqc.system.model.DefectType;
import com.garmentqc.system.model.InlineAccessory;
import com.garmentqc.system.model.InlineInspection;
import com.garmentqc.system.model.InlineProductionStatus;
import com.garmentqc.system.model.InlineWorkmanshipComment;
import com.garmentqc.system.model.Line;
import com.garmentqc.system.model.Style;
import com.garmentqc.system.model.StyleColor;
import com.garmentqc.system.model.User;
import com.garmentqc.system.repository.AccessoryRepository;
import com.garmentqc.system.repository.BuyerRepository;
import com.garmentqc.system.repository.DefectTypeRepository;
import com.garmentqc.system.repository.InlineInspectionRepository;
import com.garmentqc.system.repository.LineRepository;
import com.garmentqc.system.repository.StyleColorRepository;
import com.garmentqc.system.repository.StyleRepository;
import com.garmentqc.system.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class InlineInspectionService {

        private final UserRepository userRepository;
        private final LineRepository lineRepository;
        private final BuyerRepository buyerRepository;
        private final StyleRepository styleRepository;
        private final StyleColorRepository styleColorRepository;
        private final AccessoryRepository accessoryRepository;
        private final InlineInspectionRepository inlineInspectionRepository;
        private final DefectTypeRepository defectTypeRepository;

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getLines() {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                return lineRepository.findByActiveTrueOrderByNameAsc()
                                .stream()
                                .map(line -> new FinalInspectionLookupResponse(
                                                line.getId(),
                                                line.getName(),
                                                null,
                                                null,
                                                line.getSection().name()))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getBuyers(String keyword) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                List<Buyer> buyers = keyword == null || keyword.isBlank()
                                ? buyerRepository.findAllByOrderByNameAsc()
                                : buyerRepository.findTop20ByNameContainingIgnoreCaseOrderByNameAsc(
                                                keyword.trim());

                return buyers.stream()
                                .map(buyer -> new FinalInspectionLookupResponse(
                                                buyer.getId(),
                                                buyer.getName(),
                                                null,
                                                null,
                                                null))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getStyles(String buyerId) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (buyerId == null || buyerId.isBlank()) {
                        throw new BadRequestException("Buyer wajib dipilih");
                }

                if (!buyerRepository.existsById(buyerId)) {
                        throw new ResourceNotFoundException("Buyer tidak ditemukan");
                }

                return styleRepository.findByBuyer_Id(buyerId)
                                .stream()
                                .map(style -> new FinalInspectionLookupResponse(
                                                style.getId(),
                                                style.getStyleCode(),
                                                null,
                                                null,
                                                null))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getColors(String styleId) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (styleId == null || styleId.isBlank()) {
                        throw new BadRequestException("Style wajib dipilih");
                }

                if (!styleRepository.existsById(styleId)) {
                        throw new ResourceNotFoundException("Style tidak ditemukan");
                }

                return styleColorRepository.findByStyle_Id(styleId)
                                .stream()
                                .map(color -> new FinalInspectionLookupResponse(
                                                color.getId(),
                                                color.getColorName(),
                                                null,
                                                null,
                                                null))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getAccessories(String keyword) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                List<Accessory> accessories = keyword == null || keyword.isBlank()
                                ? accessoryRepository.findByActiveTrueOrderByCategoryAscSortOrderAscNameAsc()
                                : accessoryRepository
                                                .findByActiveTrueAndNameContainingIgnoreCaseOrderByCategoryAscSortOrderAscNameAsc(
                                                                keyword.trim());

                return accessories.stream()
                                .map(accessory -> new FinalInspectionLookupResponse(
                                                accessory.getId(),
                                                accessory.getName(),
                                                null,
                                                null,
                                                accessory.getCategory().name()))
                                .toList();
        }

        @Transactional(readOnly = true)
        public List<FinalInspectionLookupResponse> getDefects(String keyword) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                List<DefectType> defects = keyword == null || keyword.isBlank()
                                ? defectTypeRepository.findBySectionAndActiveTrueOrderByNameAsc(
                                                Section.FINISHING)
                                : defectTypeRepository
                                                .findBySectionAndActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(
                                                                Section.FINISHING,
                                                                keyword.trim());

                return defects.stream()
                                .map(defect -> new FinalInspectionLookupResponse(
                                                defect.getId(),
                                                defect.getName(),
                                                defect.getDefectArea() != null
                                                                ? defect.getDefectArea().getId()
                                                                : null,
                                                defect.getDefectArea() != null
                                                                ? defect.getDefectArea().getName()
                                                                : null,
                                                defect.getCategory() != null
                                                                ? defect.getCategory().name()
                                                                : null))
                                .toList();
        }

        @Transactional(readOnly = true)
        public InlineInspectionResponse getInspectionById(String id) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (id == null || id.isBlank()) {
                        throw new BadRequestException("ID inspection wajib diisi");
                }

                InlineInspection inspection = inlineInspectionRepository
                                .findWithDetailsById(id.trim())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "QC Final Inline tidak ditemukan"));

                validateInspectionOwnership(inspection, currentUser);

                List<InlineAccessory> accessories = inlineInspectionRepository.findAccessoriesByInspectionId(id.trim());

                List<InlineWorkmanshipComment> comments = inlineInspectionRepository
                                .findCommentsByInspectionId(id.trim());

                return toResponse(inspection, accessories, comments);
        }

        @Transactional(readOnly = true)
        public Page<InlineInspectionListResponse> getAllInspections(
                        LocalDate startDate,
                        LocalDate endDate,
                        InlineInspectionPurpose purpose,
                        String lineId,
                        String buyerId,
                        String keyword,
                        Pageable pageable) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (startDate != null && endDate != null
                                && startDate.isAfter(endDate)) {
                        throw new BadRequestException(
                                        "Tanggal mulai tidak boleh melebihi tanggal akhir");
                }

                String normalizedLineId = normalizeOptional(lineId);
                String normalizedBuyerId = normalizeOptional(buyerId);
                String normalizedKeyword = normalizeOptional(keyword);
                String createdById = isFinalUser(currentUser)
                                ? currentUser.getId()
                                : null;

                return inlineInspectionRepository.findFiltered(
                                startDate,
                                endDate,
                                purpose,
                                normalizedLineId,
                                normalizedBuyerId,
                                normalizedKeyword,
                                createdById,
                                pageable);
        }

        @Transactional
        public InlineInspectionResponse createInspection(
                        InlineInspectionRequest request) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (request == null) {
                        throw new BadRequestException("Request body wajib diisi");
                }

                if (request.getInspectionDate() == null
                                || request.getPurpose() == null) {
                        throw new BadRequestException(
                                        "Tanggal dan purpose wajib diisi");
                }

                if (request.getQtyOrder() == null
                                || request.getQtyOrder() <= 0) {
                        throw new BadRequestException(
                                        "Qty Order harus lebih dari 0");
                }

                Line line = lineRepository.findById(request.getLineId())
                                .filter(Line::isActive)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Line tidak ditemukan atau sudah tidak aktif"));

                Buyer buyer = buyerRepository.findById(request.getBuyerId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Buyer tidak ditemukan"));

                Style style = styleRepository.findById(request.getStyleId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Style tidak ditemukan"));

                if (!style.getBuyer().getId().equals(buyer.getId())) {
                        throw new BadRequestException(
                                        "Style tidak sesuai dengan Buyer yang dipilih");
                }

                StyleColor styleColor = styleColorRepository
                                .findById(request.getStyleColorId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Color tidak ditemukan"));

                if (!styleColor.getStyle().getId().equals(style.getId())) {
                        throw new BadRequestException(
                                        "Color tidak sesuai dengan Style yang dipilih");
                }

                InlineInspection inspection = new InlineInspection();

                inspection.setCreatedBy(currentUser);
                inspection.setUpdatedBy(currentUser);

                inspection.setInspectionDate(request.getInspectionDate());
                inspection.setPurpose(request.getPurpose());
                inspection.setLine(line);
                inspection.setBuyer(buyer);
                inspection.setStyle(style);
                inspection.setStyleColor(styleColor);
                inspection.setSpecialProcess(
                                normalizeOptional(request.getSpecialProcess()));
                inspection.setQtyOrder(request.getQtyOrder());
                inspection.setTotalQtyInspect(request.getTotalQtyInspect());
                inspection.setContentFabric(
                                normalizeOptional(request.getContentFabric()));
                inspection.setAdditionalComment(
                                normalizeOptional(request.getAdditionalComment()));
                inspection.setInspectionResult(request.getInspectionResult());
                inspection.setInspector(
                                normalizeOptional(request.getInspector()));

                List<InlineAccessory> accessories = new ArrayList<>();
                Set<String> accessoryIds = new HashSet<>();

                if (request.getAccessories() != null) {

                        for (InlineAccessoryRequest item : request.getAccessories()) {

                                if (item == null
                                                || item.getAccessoryId() == null
                                                || item.getAccessoryId().isBlank()) {
                                        throw new BadRequestException(
                                                        "Accessory ID wajib diisi");
                                }

                                String accessoryId = item.getAccessoryId().trim();

                                if (!accessoryIds.add(accessoryId)) {
                                        throw new BadRequestException(
                                                        "Accessory tidak boleh dipilih lebih dari sekali");
                                }

                                Accessory accessory = accessoryRepository
                                                .findById(accessoryId)
                                                .filter(Accessory::isActive)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Accessory tidak ditemukan atau tidak aktif"));

                                InlineAccessory detail = new InlineAccessory();
                                detail.setInlineInspection(inspection);
                                detail.setAccessory(accessory);
                                detail.setStatus(item.getStatus());

                                accessories.add(detail);
                        }
                }

                inspection.setAccessories(accessories);

                List<InlineWorkmanshipComment> comments = new ArrayList<>();
                Set<String> defectIds = new HashSet<>();

                if (request.getWorkmanshipComments() != null) {

                        for (InlineWorkmanshipCommentRequest item : request.getWorkmanshipComments()) {

                                if (item == null
                                                || item.getDefectTypeId() == null
                                                || item.getDefectTypeId().isBlank()) {
                                        throw new BadRequestException(
                                                        "Defect Type ID wajib diisi");
                                }

                                if (item.getQuantity() == null
                                                || item.getQuantity() <= 0) {
                                        throw new BadRequestException(
                                                        "Quantity defect harus lebih dari 0");
                                }

                                String defectId = item.getDefectTypeId().trim();

                                if (!defectIds.add(defectId)) {
                                        throw new BadRequestException(
                                                        "Defect tidak boleh dipilih lebih dari sekali");
                                }

                                DefectType defect = defectTypeRepository
                                                .findById(defectId)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Defect tidak ditemukan"));

                                if (!defect.isActive()
                                                || defect.getSection() != Section.FINISHING) {
                                        throw new BadRequestException(
                                                        "Defect harus aktif dan berasal dari section FINISHING");
                                }

                                InlineWorkmanshipComment comment = new InlineWorkmanshipComment();

                                comment.setInlineInspection(inspection);
                                comment.setDefectType(defect);
                                comment.setQuantity(item.getQuantity());

                                comments.add(comment);
                        }
                }

                inspection.setWorkmanshipComments(comments);

                if (request.getProductionStatus() != null) {

                        var statusRequest = request.getProductionStatus();

                        Integer cutting = statusRequest.getCutting();
                        Integer loading = statusRequest.getLoading();
                        Integer sewing = statusRequest.getSewing();
                        Integer transfer = statusRequest.getTransfer();
                        Integer polybag = statusRequest.getPolybag();

                        validateProductionValue(cutting);
                        validateProductionValue(loading);
                        validateProductionValue(sewing);
                        validateProductionValue(transfer);
                        validateProductionValue(polybag);

                        boolean hasValue = cutting != null
                                        || loading != null
                                        || sewing != null
                                        || transfer != null
                                        || polybag != null;

                        if (hasValue) {

                                InlineProductionStatus status = new InlineProductionStatus();

                                status.setInlineInspection(inspection);
                                status.setCutting(cutting);
                                status.setLoading(loading);
                                status.setSewing(sewing);
                                status.setTransfer(transfer);
                                status.setPolybag(polybag);

                                inspection.setProductionStatus(status);
                        }
                }

                InlineInspection saved = inlineInspectionRepository.save(inspection);

                return toResponse(saved);
        }

        @Transactional
        public InlineInspectionResponse updateInspection(
                        String id,
                        InlineInspectionRequest request) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (id == null || id.isBlank()) {
                        throw new BadRequestException(
                                        "ID inspection wajib diisi");
                }

                if (request == null) {
                        throw new BadRequestException(
                                        "Request body wajib diisi");
                }

                if (request.getInspectionDate() == null
                                || request.getPurpose() == null) {
                        throw new BadRequestException(
                                        "Tanggal dan purpose wajib diisi");
                }

                if (request.getQtyOrder() == null
                                || request.getQtyOrder() <= 0) {
                        throw new BadRequestException(
                                        "Qty Order harus lebih dari 0");
                }

                InlineInspection inspection = inlineInspectionRepository
                                .findWithDetailsById(id.trim())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "QC Final Inline tidak ditemukan"));

                validateInspectionOwnership(inspection, currentUser);

                inspection.setUpdatedBy(currentUser);

                Line line = lineRepository.findById(request.getLineId())
                                .filter(Line::isActive)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Line tidak ditemukan atau sudah tidak aktif"));

                Buyer buyer = buyerRepository.findById(request.getBuyerId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Buyer tidak ditemukan"));

                Style style = styleRepository.findById(request.getStyleId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Style tidak ditemukan"));

                if (!style.getBuyer().getId().equals(buyer.getId())) {
                        throw new BadRequestException(
                                        "Style tidak sesuai dengan Buyer yang dipilih");
                }

                StyleColor styleColor = styleColorRepository
                                .findById(request.getStyleColorId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Color tidak ditemukan"));

                if (!styleColor.getStyle().getId().equals(style.getId())) {
                        throw new BadRequestException(
                                        "Color tidak sesuai dengan Style yang dipilih");
                }

                inspection.setInspectionDate(request.getInspectionDate());
                inspection.setPurpose(request.getPurpose());
                inspection.setLine(line);
                inspection.setBuyer(buyer);
                inspection.setStyle(style);
                inspection.setStyleColor(styleColor);

                inspection.setSpecialProcess(
                                normalizeOptional(request.getSpecialProcess()));

                inspection.setQtyOrder(request.getQtyOrder());

                inspection.setContentFabric(
                                normalizeOptional(request.getContentFabric()));

                inspection.setAdditionalComment(
                                normalizeOptional(request.getAdditionalComment()));

                inspection.setInspectionResult(request.getInspectionResult());

                inspection.setInspector(
                                normalizeOptional(request.getInspector()));

                inspection.getAccessories().clear();

                Set<String> accessoryIds = new HashSet<>();

                if (request.getAccessories() != null) {

                        for (InlineAccessoryRequest item : request.getAccessories()) {

                                if (item == null
                                                || item.getAccessoryId() == null
                                                || item.getAccessoryId().isBlank()) {
                                        throw new BadRequestException(
                                                        "Accessory ID wajib diisi");
                                }

                                String accessoryId = item.getAccessoryId().trim();

                                if (!accessoryIds.add(accessoryId)) {
                                        throw new BadRequestException(
                                                        "Accessory tidak boleh dipilih lebih dari sekali");
                                }

                                Accessory accessory = accessoryRepository
                                                .findById(accessoryId)
                                                .filter(Accessory::isActive)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Accessory tidak ditemukan atau tidak aktif"));

                                InlineAccessory detail = new InlineAccessory();

                                detail.setInlineInspection(inspection);
                                detail.setAccessory(accessory);
                                detail.setStatus(item.getStatus());

                                inspection.getAccessories().add(detail);
                        }
                }

                inspection.getWorkmanshipComments().clear();

                Set<String> defectIds = new HashSet<>();

                if (request.getWorkmanshipComments() != null) {

                        for (InlineWorkmanshipCommentRequest item : request.getWorkmanshipComments()) {

                                if (item == null
                                                || item.getDefectTypeId() == null
                                                || item.getDefectTypeId().isBlank()) {
                                        throw new BadRequestException(
                                                        "Defect Type ID wajib diisi");
                                }

                                if (item.getQuantity() == null
                                                || item.getQuantity() <= 0) {
                                        throw new BadRequestException(
                                                        "Quantity defect harus lebih dari 0");
                                }

                                String defectId = item.getDefectTypeId().trim();

                                if (!defectIds.add(defectId)) {
                                        throw new BadRequestException(
                                                        "Defect tidak boleh dipilih lebih dari sekali");
                                }

                                DefectType defect = defectTypeRepository
                                                .findById(defectId)
                                                .orElseThrow(() -> new ResourceNotFoundException(
                                                                "Defect tidak ditemukan"));

                                if (!defect.isActive()
                                                || defect.getSection() != Section.FINISHING) {
                                        throw new BadRequestException(
                                                        "Defect harus aktif dan berasal dari section FINISHING");
                                }

                                InlineWorkmanshipComment comment = new InlineWorkmanshipComment();

                                comment.setInlineInspection(inspection);
                                comment.setDefectType(defect);
                                comment.setQuantity(item.getQuantity());

                                inspection.getWorkmanshipComments().add(comment);
                        }
                }

                if (request.getProductionStatus() == null) {

                        inspection.setProductionStatus(null);

                } else {

                        var statusRequest = request.getProductionStatus();

                        Integer cutting = statusRequest.getCutting();
                        Integer loading = statusRequest.getLoading();
                        Integer sewing = statusRequest.getSewing();
                        Integer transfer = statusRequest.getTransfer();
                        Integer polybag = statusRequest.getPolybag();

                        validateProductionValue(cutting);
                        validateProductionValue(loading);
                        validateProductionValue(sewing);
                        validateProductionValue(transfer);
                        validateProductionValue(polybag);

                        boolean hasValue = cutting != null
                                        || loading != null
                                        || sewing != null
                                        || transfer != null
                                        || polybag != null;

                        if (hasValue) {

                                InlineProductionStatus status = inspection.getProductionStatus();

                                if (status == null) {
                                        status = new InlineProductionStatus();
                                        status.setInlineInspection(inspection);
                                        inspection.setProductionStatus(status);
                                }

                                status.setCutting(cutting);
                                status.setLoading(loading);
                                status.setSewing(sewing);
                                status.setTransfer(transfer);
                                status.setPolybag(polybag);

                        } else {

                                inspection.setProductionStatus(null);
                        }
                }

                InlineInspection updated = inlineInspectionRepository.save(inspection);

                return toResponse(updated);
        }


        @Transactional
        public void deleteInspection(String id) {

                User currentUser = getCurrentUser();
                validateInlineAccess(currentUser);

                if (id == null || id.isBlank()) {
                        throw new BadRequestException(
                                        "ID inspection wajib diisi");
                }

                InlineInspection inspection = inlineInspectionRepository
                                .findById(id.trim())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "QC Final Inline tidak ditemukan"));

                validateInspectionOwnership(inspection, currentUser);

                inlineInspectionRepository.delete(inspection);
        }

        private boolean isFinalUser(User user) {
                return user != null
                                && user.getRole() == Role.USER
                                && user.getSection() == Section.FINAL;
        }

        private void validateInspectionOwnership(
                        InlineInspection inspection,
                        User currentUser) {

                if (isFinalUser(currentUser)) {

                        if (inspection.getCreatedBy() == null
                                        || !Objects.equals(
                                                        inspection.getCreatedBy().getId(),
                                                        currentUser.getId())) {

                                throw new UnauthorizedException(
                                                "Anda hanya dapat mengakses QC Final Inline yang Anda buat");
                        }
                }
        }

        private void validateInlineAccess(User user) {

                if (user == null || user.getRole() == null) {
                        throw new UnauthorizedException("Akses ditolak");
                }

                if (user.getRole() == Role.SUPER_ADMIN) {
                        return;
                }

                if (user.getRole() == Role.ADMIN
                                && user.getSection() == Section.FINAL) {
                        return;
                }

                if (user.getRole() == Role.USER
                                && user.getSection() == Section.FINAL) {
                        return;
                }

                throw new UnauthorizedException(
                                "Anda tidak memiliki akses ke QC Final Inline");
        }

        private void validateProductionValue(Integer value) {

                if (value != null && value < 0) {
                        throw new BadRequestException(
                                        "Production status tidak boleh bernilai negatif");
                }
        }

        private String normalizeOptional(String value) {

                if (value == null || value.isBlank()) {
                        return null;
                }

                return value.trim();
        }

        private User getCurrentUser() {

                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                if (authentication == null
                                || !authentication.isAuthenticated()
                                || authentication instanceof AnonymousAuthenticationToken) {
                        throw new UnauthorizedException(
                                        "User belum terautentikasi. Silakan login kembali.");
                }

                Object principal = authentication.getPrincipal();

                if (principal instanceof User user) {
                        return user;
                }

                String username;

                if (principal instanceof UserDetails userDetails) {
                        username = userDetails.getUsername();
                } else {
                        username = authentication.getName();
                }

                if (username == null
                                || username.isBlank()
                                || "anonymousUser".equals(username)) {
                        throw new UnauthorizedException(
                                        "User belum terautentikasi. Silakan login kembali.");
                }

                return userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Data user yang login tidak ditemukan"));
        }

        private InlineInspectionResponse toResponse(
                        InlineInspection inspection) {

                return toResponse(
                                inspection,
                                inspection.getAccessories(),
                                inspection.getWorkmanshipComments());
        }

        private InlineInspectionResponse toResponse(
                        InlineInspection inspection,
                        List<InlineAccessory> accessories,
                        List<InlineWorkmanshipComment> comments) {

                var production = inspection.getProductionStatus();

                InlineInspectionResponse.ProductionStatusResponse productionResponse = production == null
                                ? null
                                : new InlineInspectionResponse.ProductionStatusResponse(
                                                production.getCutting(),
                                                production.getLoading(),
                                                production.getSewing(),
                                                production.getTransfer(),
                                                production.getPolybag());

                List<InlineInspectionResponse.AccessoryResponse> accessoryResponses = accessories.stream()
                                .map(item -> new InlineInspectionResponse.AccessoryResponse(
                                                item.getAccessory().getId(),
                                                item.getAccessory().getName(),
                                                item.getAccessory().getCategory(),
                                                item.getStatus()))
                                .toList();

                List<InlineInspectionResponse.WorkmanshipCommentResponse> commentResponses = comments.stream()
                                .map(item -> {

                                        DefectType defect = item.getDefectType();

                                        return new InlineInspectionResponse.WorkmanshipCommentResponse(
                                                        defect.getId(),
                                                        defect.getName(),
                                                        defect.getDefectArea() != null
                                                                        ? defect.getDefectArea().getId()
                                                                        : null,
                                                        defect.getDefectArea() != null
                                                                        ? defect.getDefectArea().getName()
                                                                        : null,
                                                        defect.getCategory(),
                                                        item.getQuantity());
                                })
                                .toList();

                return new InlineInspectionResponse(
                                inspection.getId(),
                                inspection.getInspectionDate(),
                                inspection.getPurpose(),
                                inspection.getLine().getId(),
                                inspection.getLine().getName(),
                                inspection.getLine().getSection(),
                                inspection.getBuyer().getId(),
                                inspection.getBuyer().getName(),
                                inspection.getStyle().getId(),
                                inspection.getStyle().getStyleCode(),
                                inspection.getStyleColor().getId(),
                                inspection.getStyleColor().getColorName(),
                                inspection.getSpecialProcess(),
                                inspection.getQtyOrder(),
                                inspection.getTotalQtyInspect(),
                                inspection.getContentFabric(),
                                productionResponse,
                                accessoryResponses,
                                commentResponses,
                                inspection.getAdditionalComment(),
                                inspection.getInspectionResult(),
                                inspection.getInspector(),
                                inspection.getCreatedAt(),
                                inspection.getUpdatedAt());
        }
}
