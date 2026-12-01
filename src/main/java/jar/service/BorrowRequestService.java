package jar.service;

import jar.model.BorrowRequest;
import jar.repository.BorrowRequestRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BorrowRequestService {

    private final BorrowRequestRepository borrowRequestRepository;

    public BorrowRequestService(BorrowRequestRepository borrowRequestRepository) {
        this.borrowRequestRepository = borrowRequestRepository;
    }

    public BorrowRequest createRequest(BorrowRequest request) {
        request.setStatus("Pending");
        return borrowRequestRepository.save(request);
    }

    public List<BorrowRequest> getRequestsByEmail(String email) {
        return borrowRequestRepository.findByBorrowerEmail(email);
    }
}