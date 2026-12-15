
package com.example.road_complaint_cms.service;

import com.example.road_complaint_cms.dto.response.ComplaintStatusHistoryResponse;
import com.example.road_complaint_cms.entity.ComplaintStatusHistory;
import com.example.road_complaint_cms.iservice.IComplaintService;
import com.example.road_complaint_cms.iservice.IComplaintStatusHistoryService;
import com.example.road_complaint_cms.repository.ComplaintStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComplaintStatusHistoryServiceImpl implements IComplaintStatusHistoryService {

    private final IComplaintService complaintService;
    private final ComplaintStatusHistoryRepository historyRepository;

    @Override
    public List<ComplaintStatusHistoryResponse> getComplaintStatusHistory(
            Long complaintId,
            Long systemUserId
    ) {
        complaintService.checkReadAccess(complaintId, systemUserId);

        return historyRepository
                .findAllByComplaint_IdOrderByChangedAtAsc(complaintId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ComplaintStatusHistoryResponse mapToResponse(ComplaintStatusHistory history) {
        ComplaintStatusHistoryResponse response = new ComplaintStatusHistoryResponse();

        response.setId(history.getId());
        response.setPreviousStatus(
                history.getPreviousStatus() != null
                        ? history.getPreviousStatus().getName()
                        : null
        );
        response.setNewStatus(history.getNewStatus().getName());
        response.setChangedBy(
                history.getChangedByActor() != null
                        ? history.getChangedByActor().getFullName()
                        : null
        );
        response.setRemarks(history.getRemarks());
        response.setChangedAt(history.getChangedAt());

        return response;
    }
}
