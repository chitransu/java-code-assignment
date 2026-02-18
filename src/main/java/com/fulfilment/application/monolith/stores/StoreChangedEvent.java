package com.fulfilment.application.monolith.stores;

public class StoreChangedEvent {

    public enum Action {
        CREATE,
        UPDATE,
        DELETE
    }

    public final Store store;
    public final Action action;

    public StoreChangedEvent(Store store, Action action) {
        this.store = store;
        this.action = action;
    }
}
