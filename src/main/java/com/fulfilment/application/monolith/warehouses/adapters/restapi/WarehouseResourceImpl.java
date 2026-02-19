package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseOperationImpl;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseOperationImpl;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseOperationImpl;
import com.warehouse.api.WarehouseResource;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject WarehouseRepository warehouseRepository;
  @Inject CreateWarehouseOperationImpl createWarehouseOperationImpl;
  @Inject ArchiveWarehouseOperationImpl archiveWarehouseOperationImpl;
  @Inject ReplaceWarehouseOperationImpl replaceWarehouseOperationImpl;

  @Override
  public List<com.warehouse.api.beans.Warehouse> listAllWarehousesUnits() {

    return warehouseRepository.getAll()
            .stream()
            .map(this::toWarehouseResponse)
            .toList();
  }

  @Override
  public com.warehouse.api.beans.Warehouse createANewWarehouseUnit(
          @NotNull com.warehouse.api.beans.Warehouse data) {

    var domain = toDomain(data);

    createWarehouseOperationImpl.create(domain);

    return toWarehouseResponse(domain);
  }

  @Override
  public com.warehouse.api.beans.Warehouse getAWarehouseUnitByID(String id) {

    var warehouse = warehouseRepository.findByBusinessUnitCode(id);

    if (warehouse == null) {
      throw new RuntimeException("Warehouse not found");
    }

    return toWarehouseResponse(warehouse);
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {

    var warehouse = warehouseRepository.findByBusinessUnitCode(id);

    if (warehouse == null) {
      throw new RuntimeException("Warehouse not found");
    }

    archiveWarehouseOperationImpl.archive(warehouse);
  }

  @Override
  public com.warehouse.api.beans.Warehouse replaceTheCurrentActiveWarehouse(
          String businessUnitCode,
          @NotNull com.warehouse.api.beans.Warehouse data) {

    var domain = toDomain(data);
    domain.businessUnitCode = businessUnitCode;

    replaceWarehouseOperationImpl.replace(domain);

    return toWarehouseResponse(domain);
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(
          com.warehouse.api.beans.Warehouse data) {

    var warehouse =
            new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();

    warehouse.businessUnitCode = data.getBusinessUnitCode();
    warehouse.location = data.getLocation();
    warehouse.capacity = data.getCapacity();
    warehouse.stock = data.getStock();

    return warehouse;
  }

  private com.warehouse.api.beans.Warehouse toWarehouseResponse(
          com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {

    var response = new com.warehouse.api.beans.Warehouse();

    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }
}
