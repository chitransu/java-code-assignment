package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReplaceWarehouseOperationImpl implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseOperationImpl(WarehouseStore warehouseStore,
                                       LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {

    Warehouse existing =
            warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);

    if (existing == null) {
      throw new IllegalArgumentException("Warehouse not found");
    }

    if (existing.archivedAt != null) {
      throw new IllegalStateException("Cannot replace archived warehouse");
    }

    var location = locationResolver.resolveByIdentifier(newWarehouse.location);

    if (newWarehouse.capacity < existing.stock) {
      throw new IllegalArgumentException(
              "New capacity cannot accommodate old stock");
    }

    if (!newWarehouse.stock.equals(existing.stock)) {
      throw new IllegalArgumentException(
              "Stock must match existing warehouse stock");
    }

    if (newWarehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException(
              "Capacity exceeds location max capacity");
    }

    existing.archivedAt = java.time.LocalDateTime.now();
    warehouseStore.update(existing);

    newWarehouse.createdAt = java.time.LocalDateTime.now();
    newWarehouse.archivedAt = null;

    warehouseStore.create(newWarehouse);
  }
}
