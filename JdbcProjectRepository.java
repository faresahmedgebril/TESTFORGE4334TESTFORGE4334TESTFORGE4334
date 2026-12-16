/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcProjectRepository implements ProjectRepository {

    private static final String SELECT_PROJECTS = """
        SELECT
            p.project_id,
            p.project_key,
            p.name,
            p.description,
            p.project_status,
            p.updated_at,

            (SELECT COUNT(*)
             FROM test_cases tc
             WHERE tc.project_id = p.project_id) AS test_case_count,

            (SELECT COUNT(*)
             FROM defects d
             WHERE d.project_id = p.project_id
             AND d.defect_status NOT IN ('CLOSED','REJECTED')
            ) AS open_defect_count

        FROM projects p
        """;

    @Override
    public List<Project> findAll() throws SQLException {

        List<Project> projects = new ArrayList<>();

        String sql = SELECT_PROJECTS +
                     " ORDER BY p.updated_at DESC";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                projects.add(mapProject(rs));
            }
        }

        return projects;
    }

    @Override
    public Optional<Project> findById(long id)
            throws SQLException {

        String sql = SELECT_PROJECTS +
                     " WHERE p.project_id = ?";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapProject(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public Project create(
            String projectKey,
            String name,
            String description,
            String status,
            long createdBy
    ) throws SQLException {

        String sql = """
            INSERT INTO projects (
                project_key,
                name,
                description,
                project_status,
                created_by
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {

            ps.setString(1, projectKey);
            ps.setString(2, name);
            ps.setString(3, description);
            ps.setString(4, status);
            ps.setLong(5, createdBy);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    return findById(keys.getLong(1))
                            .orElseThrow(() ->
                                    new SQLException(
                                            "Created project could not be loaded."
                                    )
                            );
                }
            }
        }

        throw new SQLException("Project creation failed.");
    }

    @Override
    public void update(Project project) throws SQLException {

        String sql = """
            UPDATE projects
            SET name = ?,
                description = ?,
                project_status = ?
            WHERE project_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, project.getName());
            ps.setString(2, project.getDescription());
            ps.setString(3, project.getStatus().name());
            ps.setLong(4, project.getProjectId());

            ps.executeUpdate();
        }
    }

    @Override
    public void updateStatus(long id, String status)
            throws SQLException {

        String sql = """
            UPDATE projects
            SET project_status = ?
            WHERE project_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, status);
            ps.setLong(2, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Project not found.");
            }
        }
    }

    @Override
    public void delete(long id) throws SQLException {

        String sql = """
            DELETE FROM projects
            WHERE project_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Project not found.");
            }
        }
    }

    private Project mapProject(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("updated_at");

        return new Project(
                rs.getLong("project_id"),
                rs.getString("project_key"),
                rs.getString("name"),
                rs.getString("description"),
                ProjectStatus.valueOf(
                        rs.getString("project_status")
                ),
                rs.getInt("test_case_count"),
                rs.getInt("open_defect_count"),
                timestamp == null
                        ? null
                        : timestamp.toLocalDateTime()
        );
    }
}