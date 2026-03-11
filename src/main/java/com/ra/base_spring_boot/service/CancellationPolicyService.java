package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.CancellationPolicyUpsertRequest;
import com.ra.base_spring_boot.model.entity.CancellationPolicy;

public interface CancellationPolicyService {
    CancellationPolicy upsertPolicy(CancellationPolicyUpsertRequest req);
}
