package org.example.chatclientfx.gui;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DomainUiEventBus {
    public enum EventType {
        ARTISTS_CHANGED,
        SPECTACLES_CHANGED,
        TICKETS_CHANGED,
        BUYERS_CHANGED,
        TICKET_SALES_CHANGED,
        ARTIST_SPECTACLES_CHANGED,
    }

    public interface Listener {
        void onDomainEvent(EventType type);
    }

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(Listener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(Listener listener) {
        listeners.remove(listener);
    }

    public void publish(EventType type) {
        for (Listener listener : listeners) {
            listener.onDomainEvent(type);
        }
    }

    public void publishMany(EventType... types) {
        EnumSet<EventType> unique = EnumSet.noneOf(EventType.class);
        for (EventType type : types) {
            unique.add(type);
        }
        List<EventType> ordered = new ArrayList<>(unique);
        for (EventType type : ordered) {
            publish(type);
        }
    }
}

