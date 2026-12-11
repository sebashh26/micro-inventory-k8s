package com.matecomp.service;

import com.matecomp.dto.InventoryRequest;
import com.matecomp.dto.InventoryResponse;
import com.matecomp.model.mapper.InventoryMapper;
import com.matecomp.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl  implements InventoryService{

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    @Override
    public Mono<InventoryResponse> createInventory(Mono<InventoryRequest> inventoryRequest) {

        return inventoryRequest
                .map(InventoryMapper.INSTANCE::requestToModel)
                .flatMap(im -> inventoryRepository.existsByCode(im.getCode())
                        .filter(exist -> !exist)//si es false ponlo true y dejalo pasa el boooela para q el boolean no esta vacio y guarde, si es true lo pone false y no le deja pasa y esta vacio el mono y lanza el error
                        .switchIfEmpty(Mono.error(new IllegalArgumentException("Inventory with code " + im.getCode() + " already exist")))
                        .then(inventoryRepository.save(im)))
                .map(InventoryMapper.INSTANCE::modelToResponse);

    }

    @Override
    public Mono<InventoryResponse> getInventory(String code) {
        return inventoryRepository.findByCode(code)
                .map(InventoryMapper.INSTANCE::modelToResponse);
    }

    @Override
    public Flux<InventoryResponse> getList() {
        return inventoryRepository.findAll()
                .map(inventoryMapper::modelToResponse);// otra form sin e INSTANCE DE arriba
    }
}
