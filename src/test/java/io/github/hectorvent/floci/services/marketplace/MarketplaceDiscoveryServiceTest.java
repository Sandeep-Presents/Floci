package io.github.hectorvent.floci.services.marketplace;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.hectorvent.floci.core.storage.AccountAwareStorageBackend;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketplaceDiscoveryServiceTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private AccountAwareStorageBackend<JsonNode> entities;
    private MarketplaceDiscoveryService service;

    @BeforeEach
    void setUp() {
        entities = AccountAwareStorageBackend.inMemory("000000000000");
        service = new MarketplaceDiscoveryService(mapper, entities);
    }

    @Test
    void getOfferTermsReturnsStoredCatalogTerms() throws Exception {
        entities.put("offer-1", mapper.readTree("""
                {"EntityType":"Offer@1.0","EntityId":"offer-1","DetailsDocument":{
                "OfferTerms":[{"type":"LegalTerm","id":"term-1"}]}}
                """));
        JsonNode response = service.getOfferTerms(
                mapper.readTree("{\"offerId\":\"offer-1\"}"), "us-east-1");
        assertEquals("term-1", response.path("offerTerms").get(0).path("id").asText());
    }

    @Test
    void ratingSortAndFacetsUseListingValues() throws Exception {
        entities.put("prod-low", product("prod-low", "Low", "1.0", "NOT_DEPLOYED", 2));
        entities.put("prod-high", product("prod-high", "High", "4.8", "DEPLOYED", 5));
        JsonNode sorted = service.searchListings(mapper.readTree(
                "{\"sortBy\":\"AVERAGE_CUSTOMER_RATING\",\"sortOrder\":\"DESCENDING\"}"), "us-east-1");
        assertEquals("prod-high", sorted.path("listingSummaries").get(0).path("listingId").asText());

        JsonNode facets = service.searchFacets(mapper.readTree(
                "{\"facetTypes\":[\"DEPLOYED_ON_AWS\",\"NUMBER_OF_PRODUCTS\"]}"), "us-east-1");
        assertEquals(2, facets.path("listingFacets").path("DEPLOYED_ON_AWS").size());
        assertEquals(2, facets.path("listingFacets").path("NUMBER_OF_PRODUCTS").size());
    }


    @Test
    void clearResetsSharedMarketplaceEntityState() throws Exception {
        entities.put("prod-1", product("prod-1", "Product", "4.0", "DEPLOYED", 1));

        service.clear();

        assertEquals(0, entities.scan(key -> true).size());
    }

    private JsonNode product(String id, String title, String rating, String deployed, int count) throws Exception {
        return mapper.readTree("{\"EntityType\":\"SaaSProduct@1.0\",\"EntityId\":\"" + id
                + "\",\"DetailsDocument\":{\"ProductTitle\":\"" + title
                + "\",\"AverageCustomerRating\":\"" + rating + "\",\"DeployedOnAws\":\""
                + deployed + "\",\"NumberOfProducts\":" + count + "}}");
    }
}
