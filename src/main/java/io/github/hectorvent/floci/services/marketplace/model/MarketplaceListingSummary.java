package io.github.hectorvent.floci.services.marketplace.model;

/** Core sortable listing attributes used by Marketplace Discovery. */
public record MarketplaceListingSummary(
        String listingId,
        String listingName,
        double averageCustomerRating,
        String deployedOnAws,
        int numberOfProducts) {}
