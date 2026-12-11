package com.matecomp.model.mapper;

import com.matecomp.dto.InventoryRequest;
import com.matecomp.dto.InventoryResponse;
import com.matecomp.model.entity.ProductsModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    InventoryMapper INSTANCE = Mappers.getMapper(InventoryMapper.class);

    @Mapping(target = "code", source = "idProduct")
    ProductsModel requestToModel(InventoryRequest inventoryRequest);

    @Mapping(target = "idProduct", source = "code")
    InventoryResponse modelToResponse(ProductsModel productsModel);
}
