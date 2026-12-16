/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GlobalSearchService {

    private final Object globalSearchRepository;

    public GlobalSearchService(Object globalSearchRepository) {
        if (globalSearchRepository == null) throw new IllegalArgumentException("Global search repository cannot be null.");
        this.globalSearchRepository = globalSearchRepository;
    }

    public List<SearchResult> search(String query) throws SQLException {
        String cleanQuery = query == null ? "" : query.trim();
        if (cleanQuery.isEmpty()) return List.of();

        Object result = ServiceAccess.invokeOptional(
                globalSearchRepository,
                new String[]{"search", "globalSearch", "searchAll", "searchEverything", "findMatches"},
                cleanQuery
        );

        if (result == ServiceAccess.NOT_FOUND) {
            result = ServiceAccess.invokeOptional(
                    globalSearchRepository,
                    new String[]{"search", "globalSearch", "searchAll", "searchEverything", "findMatches"},
                    cleanQuery,
                    50
            );
        }

        if (result == ServiceAccess.NOT_FOUND) return List.of();

        List<SearchResult> results = new ArrayList<>();
        for (Object item : ServiceAccess.asList(result)) {
            if (item instanceof SearchResult searchResult) {
                results.add(searchResult);
                continue;
            }

            String title = ServiceAccess.stringValue(ServiceAccess.read(item, "title", "name", "label", "key"));
            String type = ServiceAccess.stringValue(ServiceAccess.read(item, "type", "category", "module", "entityType"));
            String description = ServiceAccess.stringValue(ServiceAccess.read(item, "description", "subtitle", "details", "summary"));
            String route = ServiceAccess.stringValue(ServiceAccess.read(item, "route", "routeName", "page", "destination"));
            Object id = ServiceAccess.read(item, "id", "entityId", "projectId", "recordId");
            results.add(new SearchResult(title, type, description, route, id == null ? null : String.valueOf(id)));
        }
        return results;
    }

    public List<SearchResult> search(String query, int limit) throws SQLException {
        List<SearchResult> results = search(query);
        if (limit <= 0 || results.size() <= limit) return results;
        return new ArrayList<>(results.subList(0, limit));
    }

    public List<SearchResult> globalSearch(String query) throws SQLException {
        return search(query);
    }

    public List<SearchResult> searchAll(String query) throws SQLException {
        return search(query);
    }

    public static class SearchResult {
        private final String title;
        private final String type;
        private final String description;
        private final String route;
        private final String id;

        public SearchResult(String title, String type, String description, String route, String id) {
            this.title = title == null ? "" : title;
            this.type = type == null ? "" : type;
            this.description = description == null ? "" : description;
            this.route = route == null ? "" : route;
            this.id = id;
        }

        public String getTitle() { return title; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public String getRoute() { return route; }
        public String getId() { return id; }
        public String getSubtitle() { return description; }
        public String getIcon() { return iconFor(type); }

        private String iconFor(String value) {
            String text = value.toLowerCase();
            if (text.contains("project")) return "📁";
            if (text.contains("case") || text.contains("suite")) return "🧪";
            if (text.contains("defect") || text.contains("bug")) return "🐞";
            if (text.contains("run")) return "▶";
            if (text.contains("report")) return "📊";
            if (text.contains("user") || text.contains("team")) return "👥";
            return "🔎";
        }
    }
}

