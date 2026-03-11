package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.CancellationPolicyUpsertRequest;
import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.repository.CancellationPolicyRepository;
import com.ra.base_spring_boot.repository.RouteRepository;
import com.ra.base_spring_boot.service.CancellationPolicyService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancellationPolicyServiceImpl implements CancellationPolicyService {

    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final RouteRepository routeRepository;

    @Override
    @Transactional
    public CancellationPolicy upsertPolicy(CancellationPolicyUpsertRequest req) {
        Route route = routeRepository.findById(req.getRouteId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tuyến đường"));

        CancellationPolicy policy = cancellationPolicyRepository.findByRoute_Id(route.getId())
                .orElseGet(CancellationPolicy::new);

        policy.setDescriptions(req.getDescriptions());
        policy.setRefundPercentage(req.getRefundPercentage());

        return cancellationPolicyRepository.save(policy);
    }
}
