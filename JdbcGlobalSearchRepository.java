/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcGlobalSearchRepository
        implements GlobalSearchRepository {

    @Override
    public List<SearchResult> search(String keyword)
            throws SQLException {

        String sql = """
            SELECT
                'PROJECT' AS entity_type,
                project_id AS entity_id,
                name AS title,
                project_key AS description

            FROM projects
            WHERE name LIKE ? OR project_key LIKE ?

            UNION ALL

            SELECT
                'REQUIREMENT',
                requirement_id,
                title,
                requirement_key

            FROM requirements
            WHERE title LIKE ? OR requirement_key LIKE ?

            UNION ALL

            SELECT
                'TEST_CASE',
                test_case_id,
                title,
                case_key

            FROM test_cases
            WHERE title LIKE ? OR case_key LIKE ?

            UNION ALL

            SELECT
                'DEFECT',
                defect_id,
                title,
                defect_key

            FROM defects
            WHERE title LIKE ? OR defect_key LIKE ?

            LIMIT 50
            """;

        String pattern = "%" + keyword.trim() + "%";

        List<SearchResult> results = new ArrayList<>();

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            for (int i = 1; i <= 8; i++) {
                ps.setString(i, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String type =
                            rs.getString("entity_type");

                    Route route = switch (type) {

                        case "PROJECT" -> Route.PROJECTS;

                        case "REQUIREMENT" -> Route.REQUIREMENTS;

                        case "TEST_CASE" -> Route.TEST_CASES;

                        case "DEFECT" -> Route.DEFECTS;

                        default -> Route.HOME;
                    };

                    results.add(new SearchResult(
                            type,
                            rs.getLong("entity_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            route
                    ));
                }
            }
        }

        return results;
    }
}