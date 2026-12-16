package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class GlobalSearchService {

    private final GlobalSearchRepository repository;

    public GlobalSearchService(GlobalSearchRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Global search repository is required.");
    }

    public List<SearchResult> search(String query) throws SQLException {
        String cleanQuery = query == null ? "" : query.trim();
        if (cleanQuery.isEmpty()) {
            return List.of();
        }
        return repository.search(cleanQuery);
    }

    public List<SearchResult> search(String query, int limit) throws SQLException {
        if (limit <= 0) {
            return List.of();
        }
        List<SearchResult> results = search(query);
        return results.size() <= limit ? results : results.subList(0, limit);
    }
}
