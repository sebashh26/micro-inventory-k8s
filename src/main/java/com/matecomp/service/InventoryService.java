package com.matecomp.service;

import com.matecomp.dto.InventoryRequest;
import com.matecomp.dto.InventoryResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface InventoryService {

    public Mono<InventoryResponse> createInventory (Mono<InventoryRequest> inventoryRequest);

    public Mono<InventoryResponse> getInventory (String code);

    public Flux<InventoryResponse> getList();
}
