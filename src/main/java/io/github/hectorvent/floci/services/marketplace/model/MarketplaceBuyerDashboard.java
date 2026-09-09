package io.github.hectorvent.floci.services.marketplace.model;

import java.util.List;

/** Buyer dashboard embed result returned by Marketplace Reporting. */
public record MarketplaceBuyerDashboard(
        String dashboardIdentifier,
        String embedUrl,
        List<String> embeddingDomains) {
    public MarketplaceBuyerDashboard {
        embeddingDomains = embeddingDomains == null ? List.of() : List.copyOf(embeddingDomains);
    }
}
