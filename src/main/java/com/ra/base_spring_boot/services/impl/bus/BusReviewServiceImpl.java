package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.review.CreateBusReviewRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.review.BusReviewResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.BusReview;
import com.ra.base_spring_boot.model.entity.Ticket;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import com.ra.base_spring_boot.model.enums.TicketStatus;
import com.ra.base_spring_boot.repository.account.AccountRepo;
import com.ra.base_spring_boot.repository.bus.BusRepo;
import com.ra.base_spring_boot.repository.review.BusReviewRepo;
import com.ra.base_spring_boot.repository.ticket.TicketRepo;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.services.BusReviewService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BusReviewServiceImpl implements BusReviewService {

    private final BusReviewRepo busReviewRepo;
    private final TicketRepo ticketRepo;
    private final BusRepo busRepo;
    private final AccountRepo accountRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<PaginationResponse<BusReviewResponseDTO>> listReviews(
            Integer busId, int page, int size, String sort, Integer rating
    ) {

        validDisplayList.validPage(page, size, 1);
        String sortDir = (sort == null || sort.isBlank()) ? "desc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);
        Sort sortSpec = sortDir.equals("asc")
                ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sortSpec);

        Page<BusReview> p = busReviewRepo.findByBusWithFilter(
                busId, BusReviewStatus.ENABLED, rating, pageable
        );

        List<BusReviewResponseDTO> items = p.getContent().stream()
                .map(this::toDTO)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(p.getTotalPages() == 0 ? 1 : p.getTotalPages())
                .totalItems(p.getTotalElements())
                .build();

        return ApiResponse.success(
                PaginationResponse.<BusReviewResponseDTO>builder()
                        .items(items)
                        .pagination(pagination)
                        .build(),
                "Bus reviews"
        );
    }

    @Override
    public ApiResponse<BusReviewResponseDTO> createReview(Integer busId, CreateBusReviewRequest req) {
        if (req.getRating() == null || req.getRating() < 1 || req.getRating() > 5)
            throw new HttpBadRequest("rating must be between 1 and 5");

        Integer accountId = currentAccountId();


        // Vé thuộc user, đúng bus, đã COMPLETED 
        boolean validRide = ticketRepo.existsCompletedRideOfUserOnBus(
                req.getTicketId(), accountId, busId, TicketStatus.COMPLETED
        );
        if (!validRide) throw new HttpBadRequest("You can only review trips you completed on this bus");
        
        boolean alreadyEnabled = busReviewRepo
                .existsByAccount_IdAndTicket_IdAndStatus(accountId, req.getTicketId(), BusReviewStatus.ENABLED);
        if (alreadyEnabled) throw new HttpBadRequest("You already reviewed this ticket");

        //  Nếu có review DISABLED => re-activate 
        Optional<BusReview> existed = busReviewRepo.findByAccount_IdAndTicket_Id(accountId, req.getTicketId());
        if (existed.isPresent()) {
            BusReview r = existed.get(); 
            r.setRating(req.getRating());
            r.setReview(req.getReview());
            r.setStatus(BusReviewStatus.ENABLED);
            BusReview saved = busReviewRepo.save(r);
            return ApiResponse.success(toDTO(saved), "Review re-activated");
        }

 
        Bus bus = busRepo.findById(busId).orElseThrow(() -> new NoSuchElementException("Bus not found"));
        Account acc = accountRepo.findById(accountId).orElseThrow(() -> new NoSuchElementException("Account not found"));

        Ticket ticket = new Ticket();
        ticket.setId(req.getTicketId()); 

        BusReview review = new BusReview();
        review.setAccount(acc);
        review.setBus(bus);
        review.setTicket(ticket);
        review.setRating(req.getRating());
        review.setReview(req.getReview());
        review.setStatus(BusReviewStatus.ENABLED);

        BusReview saved = busReviewRepo.save(review);
        return ApiResponse.success(toDTO(saved), "Review created");
    }

    @Override
    public ApiResponse<Void> deleteReview(Integer busId, Integer reviewId) {
        Integer accountId = currentAccountId();

        BusReview review = busReviewRepo.findByIdAndAccount_Id(reviewId, accountId)
                .orElseThrow(() -> new HttpForbiden("You can only delete your own review"));

        review.setStatus(BusReviewStatus.DISABLED);
        busReviewRepo.save(review);

        return ApiResponse.success(null, "Review deleted");
    }

    // ---------------- helpers ----------------

    private BusReviewResponseDTO toDTO(BusReview br) {
        String fullname = br.getAccount().getFirstName() + br.getAccount().getLastName();
        return BusReviewResponseDTO.builder()
                .id(br.getId())
                .accountId(br.getAccount().getId())
                .accountName(fullname) 
                .busId(br.getBus().getId())
                .ticketId(br.getTicket().getId())
                .rating(br.getRating())
                .review(br.getReview())
                .createdAt(br.getCreatedAt())
                .build();
    }

    private Integer currentAccountId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new RuntimeException("Cannot get current account!");
        Object p = auth.getPrincipal();
        if (p instanceof AccountPrincipal ap) return ap.getAccount().getId();
        throw new RuntimeException("Cannot get current account!");
    }
}
