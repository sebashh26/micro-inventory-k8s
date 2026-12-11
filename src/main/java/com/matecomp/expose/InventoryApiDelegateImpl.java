package com.matecomp.expose;

import com.matecomp.api.InventoriesApiDelegate;
import com.matecomp.dto.InventoryRequest;
import com.matecomp.dto.InventoryResponse;
import com.matecomp.dto.OrderInvRequest;
import com.matecomp.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@Slf4j
@RequiredArgsConstructor
public class InventoryApiDelegateImpl  implements InventoriesApiDelegate{

    private final InventoryService inventoryService;

    @Override
    public @Valid Mono<ResponseEntity<InventoryResponse>> getInventory(String productId, ServerWebExchange exchange) {
        log.info("GetInventory");
        return inventoryService.getInventory(productId)
                .doOnSubscribe( sub -> log.info("Fetching inventory for productId: {}", productId))
                .doOnSuccess(ir -> log.info("Successfully fetched inventory for productId: {}", productId))
                .doOnError(ex-> log.error("Error fetching inventory fot productId: {}", productId, ex))
                .map(ResponseEntity::ok) //.map(inventoryResponse -> ResponseEntity.ok(inventoryResponse))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Override
    public Mono<ResponseEntity<Flux<InventoryResponse>>> listInventory(ServerWebExchange exchange) {
        Flux<InventoryResponse> inventoryFlux = inventoryService.getList()
                .delayElements(Duration.ofSeconds(3))
                .doOnSubscribe( subscription -> log.info("ListInventory"))
                .doOnComplete(() -> log.info("List Inventory Complete"))
                .doOnError(ex -> log.error("Error List Inventory", ex));

        return Mono.just(ResponseEntity.ok(inventoryFlux));

    }

    @Override
    public Mono<ResponseEntity<InventoryResponse>> registerInventory(Mono<InventoryRequest> inventoryRequest, ServerWebExchange exchange) {
        return inventoryService.createInventory(inventoryRequest)
                .doOnSubscribe(sub -> log.info("Registering new inventory"))
                .doOnNext(response -> log.info("Successfully registered inventory with productId: {}", response.getIdProduct()))
                .doOnError(ex -> log.error("Error registering inventory", ex))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }
}
