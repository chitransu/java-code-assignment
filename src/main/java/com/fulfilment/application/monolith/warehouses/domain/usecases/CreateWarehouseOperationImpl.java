package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreateWarehouseOperationImpl implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseOperationImpl(WarehouseStore warehouseStore,
                                LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {

    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new IllegalArgumentException("Business Unit Code already exists");
    }

    var location = locationResolver.resolveByIdentifier(warehouse.location);

    long activeWarehouses =
            warehouseStore.getAll().stream()
                    .filter(w -> w.location.equals(warehouse.location))
                    .filter(w -> w.archivedAt == null)
                    .count();

    if (activeWarehouses >= location.maxNumberOfWarehouses) {
      throw new IllegalArgumentException("Maximum warehouses reached for location");
    }

    if (warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException("Capacity exceeds location max capacity");
    }

    if (warehouse.stock > warehouse.capacity) {
      throw new IllegalArgumentException("Stock cannot exceed capacity");
    }

    warehouse.createdAt = java.time.LocalDateTime.now();
    warehouse.archivedAt = null;

    warehouseStore.create(warehouse);
  }
}
