package com.ra.base_spring_boot.controller.paymentProvider;


import com.ra.base_spring_boot.dto.request.paymentProvider.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.paymentProvider.PaymentProviderResponseDTO;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.services.PaymentProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment-providers")
@RequiredArgsConstructor
@Tag(name = "Payment Provider")
public class PaymentProviderController {

    private final PaymentProviderService paymentProviderService;


    @GetMapping
    @Operation(summary = "List payment provider")
    public ApiResponse<PaginationResponse<PaymentProviderResponseDTO>> listProviders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PaymentProviderStatus status
    ) {
        return paymentProviderService.listPaymentProviders(page, size, sort, keyword, status);
    }

    @PostMapping("/create")
    @Operation(summary = "Create new provider (admin)")
    public ApiResponse<PaymentProviderResponseDTO> createProvider(
            @RequestBody PaymentProviderRequestDTO dto
    ) {
        return paymentProviderService.create(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete provider (admin)")
    public ResponseEntity<Void> deleteProvider(@PathVariable Integer id) {
        paymentProviderService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
