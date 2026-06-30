package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.ProgramResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class ProgramRepositoryImpl implements ProgramRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ProgramResponse> programResponseRowMapper = (rs, rowNum) -> ProgramResponse.builder()
            .id(rs.getLong("id"))
            .companyId(rs.getLong("company_id"))
            .name(rs.getString("name"))
            .companyName(rs.getString("company_name"))
            .code(rs.getString("code"))
            .description(rs.getString("description"))
            .price(rs.getInt("price"))
            .discount(rs.getInt("discount"))
            .recommended(rs.getBoolean("recommended"))
            .enrolled(rs.getBoolean("enrolled"))
            .totalQuestions(rs.getObject("total_questions") != null ? rs.getInt("total_questions") : null)
            .attemptedQuestions(rs.getObject("attempted_questions") != null ? rs.getInt("attempted_questions") : null)
            .percentComplete(rs.getObject("percent_complete") != null ? rs.getDouble("percent_complete") : null)
            .build();

    @Override
    public Optional<ProgramResponse> findById(Long id, Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT p.*,
                           c.name AS company_name,
                           false AS enrolled,
                           NULL AS total_questions,
                           NULL AS attempted_questions,
                           NULL AS percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    WHERE p.id = ?
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper, id).stream().findFirst();
        } else {
            var sql = """
                    SELECT p.*, c.name AS company_name,
                           CASE WHEN up.program_id IS NOT NULL THEN true ELSE false END AS enrolled,
                           COALESCE(stats.total_questions, 0) AS total_questions,
                           COALESCE(stats.attempted_questions, 0) AS attempted_questions,
                           stats.percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    LEFT JOIN user_programs up ON p.id = up.program_id AND up.user_id = ?
                    LEFT JOIN (
                        SELECT
                            oq.program_id,
                            COUNT(DISTINCT oq.id) AS total_questions,
                            COUNT(DISTINCT qa.question_id) AS attempted_questions,
                            (CAST(COUNT(DISTINCT qa.question_id) AS FLOAT) / NULLIF(COUNT(DISTINCT oq.id), 0) * 100) AS percent_complete
                        FROM objective_questions oq
                        LEFT JOIN question_attempts qa ON qa.question_id = oq.id AND qa.user_id = ?
                        GROUP BY oq.program_id
                    ) stats ON p.id = stats.program_id
                    WHERE p.id = ?
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper, userId, userId, id).stream().findFirst();
        }
    }

    @Override
    public List<ProgramResponse> findByCompanyId(Long companyId, Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT p.*,
                           c.name AS company_name,
                           false AS enrolled,
                           NULL AS total_questions,
                           NULL AS attempted_questions,
                           NULL AS percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    WHERE p.company_id = ?
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper, companyId);
        } else {
            var sql = """
                    SELECT p.*, c.name AS company_name,
                           CASE WHEN up.program_id IS NOT NULL THEN true ELSE false END AS enrolled,
                           COALESCE(stats.total_questions, 0) AS total_questions,
                           COALESCE(stats.attempted_questions, 0) AS attempted_questions,
                           stats.percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    LEFT JOIN user_programs up ON p.id = up.program_id AND up.user_id = ?
                    LEFT JOIN (
                        SELECT
                            oq.program_id,
                            COUNT(DISTINCT oq.id) AS total_questions,
                            COUNT(DISTINCT qa.question_id) AS attempted_questions,
                            (CAST(COUNT(DISTINCT qa.question_id) AS FLOAT) / NULLIF(COUNT(DISTINCT oq.id), 0) * 100) AS percent_complete
                        FROM objective_questions oq
                        LEFT JOIN question_attempts qa ON qa.question_id = oq.id AND qa.user_id = ?
                        GROUP BY oq.program_id
                    ) stats ON p.id = stats.program_id
                    WHERE p.company_id = ?
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper, userId, userId, companyId);
        }
    }

    @Override
    public List<ProgramResponse> findAll(Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT p.*,
                           c.name AS company_name,
                           false AS enrolled,
                           NULL AS total_questions,
                           NULL AS attempted_questions,
                           NULL AS percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper);
        } else {
            var sql = """
                    SELECT p.*, c.name AS company_name,
                           CASE WHEN up.program_id IS NOT NULL THEN true ELSE false END AS enrolled,
                           COALESCE(stats.total_questions, 0) AS total_questions,
                           COALESCE(stats.attempted_questions, 0) AS attempted_questions,
                           stats.percent_complete
                    FROM programs p
                    LEFT JOIN companies c ON p.company_id = c.id
                    LEFT JOIN user_programs up ON p.id = up.program_id AND up.user_id = ?
                    LEFT JOIN (
                        SELECT
                            oq.program_id,
                            COUNT(DISTINCT oq.id) AS total_questions,
                            COUNT(DISTINCT qa.question_id) AS attempted_questions,
                            (CAST(COUNT(DISTINCT qa.question_id) AS FLOAT) / NULLIF(COUNT(DISTINCT oq.id), 0) * 100) AS percent_complete
                        FROM objective_questions oq
                        LEFT JOIN question_attempts qa ON qa.question_id = oq.id AND qa.user_id = ?
                        GROUP BY oq.program_id
                    ) stats ON p.id = stats.program_id
                    """;
            return jdbcTemplate.query(sql, programResponseRowMapper, userId, userId);
        }
    }

    @Override
    public List<ProgramResponse> findEnrolledPrograms(Long userId) {
        var sql = """
                SELECT p.*, c.name AS company_name,
                       true AS enrolled,
                       COALESCE(stats.total_questions, 0) AS total_questions,
                       COALESCE(stats.attempted_questions, 0) AS attempted_questions,
                       stats.percent_complete
                FROM programs p
                LEFT JOIN companies c ON p.company_id = c.id
                JOIN user_programs up ON p.id = up.program_id AND up.user_id = ?
                LEFT JOIN (
                    SELECT
                        oq.program_id,
                        COUNT(DISTINCT oq.id) AS total_questions,
                        COUNT(DISTINCT qa.question_id) AS attempted_questions,
                        (CAST(COUNT(DISTINCT qa.question_id) AS FLOAT) / NULLIF(COUNT(DISTINCT oq.id), 0) * 100) AS percent_complete
                    FROM objective_questions oq
                    LEFT JOIN question_attempts qa ON qa.question_id = oq.id AND qa.user_id = ?
                    GROUP BY oq.program_id
                ) stats ON p.id = stats.program_id
                """;
        return jdbcTemplate.query(sql, programResponseRowMapper, userId, userId);
    }

    @Override
    public int enroll(Long userId, Long programId) {
        var sql = """
                INSERT INTO user_programs (user_id, program_id)
                VALUES (?, ?)
                """;

        return jdbcTemplate.update(sql, userId, programId);
    }
}