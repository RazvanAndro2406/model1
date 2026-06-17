package org.example.services;

/**
 * Server-side contract used by request workers to broadcast domain changes.
 */
public interface IDomainUpdatePublisher {
    void domainDataChanged(String entityType) throws ChatException;
}

