package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.dto.response.ComplaintAttachmentResponse;
import com.example.road_complaint_cms.dto.response.ComplaintReopenHistoryResponse;
import com.example.road_complaint_cms.entity.ComplaintAttachment;
import com.example.road_complaint_cms.exception.ConflictException;
import com.example.road_complaint_cms.iservice.IComplaintAttachmentService;
import com.example.road_complaint_cms.iservice.IComplaintService;
import com.example.road_complaint_cms.repository.ComplaintAttachmentRepository;
import com.example.road_complaint_cms.repository.ComplaintReopenHistoryRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ComplaintAttachmentServiceImpl implements IComplaintAttachmentService {
    private static final String ATTACHMENT_NOT_FOUND = "Attachment not found";
    private static final String FILE_NOT_AVAILABLE = "Attachment file is not available";

    private final IComplaintService complaintService;
    private final ComplaintAttachmentRepository attachmentRepository;
    private final ComplaintReopenHistoryRepository reopenHistoryRepository;
    private final Path storageRoot;

    public ComplaintAttachmentServiceImpl(
            IComplaintService complaintService,
            ComplaintAttachmentRepository attachmentRepository,
            ComplaintReopenHistoryRepository reopenHistoryRepository,
            @Value("${app.crm.storage-location:}") String storageLocation
    ) {
        this.complaintService = complaintService;
        this.attachmentRepository = attachmentRepository;
        this.reopenHistoryRepository = reopenHistoryRepository;
        this.storageRoot = storageLocation == null || storageLocation.isBlank()
                ? null
                : Paths.get(storageLocation.trim()).toAbsolutePath().normalize();
    }

    @Override
    public List<ComplaintAttachmentResponse> getAttachments(Long complaintId, Long systemUserId) {
        complaintService.checkReadAccess(complaintId, systemUserId);

        return attachmentRepository.findAllByComplaintIdOrderByUploadedAtAscIdAsc(complaintId)
                .stream()
                .map(attachment -> new ComplaintAttachmentResponse(
                        attachment.getId(),
                        attachment.getComplaintId(),
                        attachment.getFileName(),
                        attachment.getFileType(),
                        attachment.getFileSize(),
                        attachment.getUploadedAt()
                ))
                .toList();
    }

    @Override
    public AttachmentFile getAttachmentFile(Long complaintId, Long attachmentId, Long systemUserId) {
        complaintService.checkReadAccess(complaintId, systemUserId);

        ComplaintAttachment attachment = attachmentRepository
                .findByIdAndComplaintId(attachmentId, complaintId)
                .orElseThrow(() -> new EntityNotFoundException(ATTACHMENT_NOT_FOUND));

        if (storageRoot == null) {
            throw new ConflictException("Citizen portal file storage location is not configured");
        }

        Path file = resolveInsideStorage(attachment.getFilePath());

        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new EntityNotFoundException(FILE_NOT_AVAILABLE);
        }

        String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

        if (attachment.getFileType() != null && !attachment.getFileType().isBlank()) {
            try {
                contentType = MediaType.parseMediaType(attachment.getFileType()).toString();
            } catch (InvalidMediaTypeException exception) {
            }
        }

        return new AttachmentFile(new FileSystemResource(file), attachment.getFileName(), contentType,
                file.toFile().length());
    }

    @Override
    public List<ComplaintReopenHistoryResponse> getReopenHistory(Long complaintId, Long systemUserId) {
        complaintService.checkReadAccess(complaintId, systemUserId);

        return reopenHistoryRepository.findAllByComplaintIdOrderByReopenNumberAsc(complaintId)
                .stream()
                .map(history -> new ComplaintReopenHistoryResponse(
                        history.getId(),
                        history.getComplaintId(),
                        history.getReopenNumber(),
                        history.getReason(),
                        history.getReopenedAt()
                ))
                .toList();
    }

    private Path resolveInsideStorage(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw new EntityNotFoundException(FILE_NOT_AVAILABLE);
        }

        try {
            Path relative = Paths.get(relativePath);
            Path file = storageRoot.resolve(relative).normalize();

            if (relative.isAbsolute() || !file.startsWith(storageRoot)) {
                throw new EntityNotFoundException(FILE_NOT_AVAILABLE);
            }

            return file;
        } catch (InvalidPathException exception) {
            throw new EntityNotFoundException(FILE_NOT_AVAILABLE);
        }
    }
}
