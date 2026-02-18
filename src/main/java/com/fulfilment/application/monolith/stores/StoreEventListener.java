package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

@ApplicationScoped
public class StoreEventListener {

    @Inject
    LegacyStoreManagerGateway legacyStoreManagerGateway;

    public void onStoreChanged(
            @Observes(during = TransactionPhase.AFTER_SUCCESS)
            StoreChangedEvent event) {

        switch (event.action) {
            case CREATE:
                legacyStoreManagerGateway.createStoreOnLegacySystem(event.store);
                break;

            case UPDATE:
                legacyStoreManagerGateway.updateStoreOnLegacySystem(event.store);
                break;

            case DELETE:
                break;
        }
    }
}
