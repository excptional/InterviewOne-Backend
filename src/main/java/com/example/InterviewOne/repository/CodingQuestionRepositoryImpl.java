package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CodingQuestionResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class CodingQuestionRepositoryImpl implements CodingQuestionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CodingQuestionResponse> rowMapper = (rs, rowNum) -> {
        CodingQuestionResponse r = new CodingQuestionResponse();
        r.setId(rs.getLong("id"));
        r.setProgramId(rs.getLong("program_id"));
        r.setTopicId(rs.getLong("topic_id"));
        r.setTopic(rs.getString("topic_name"));
        r.setTitle(rs.getString("title"));
        r.setSlug(rs.getString("slug"));
        r.setDifficulty(rs.getString("difficulty"));
        r.setProblemStatement(rs.getString("problem_statement"));
        r.setConstraints(rs.getString("constraints"));
        r.setInputFormat(rs.getString("input_format"));
        r.setOutputFormat(rs.getString("output_format"));
        r.setTimeLimitMs(rs.getInt("time_limit_ms"));
        r.setMemoryLimitMb(rs.getInt("memory_limit_mb"));

        String status = rs.getString("submission_status");
        r.setSubmissionStatus(status);
        r.setSolved("Accepted".equals(status));
        r.setAttempted(status != null);

        Timestamp ts = rs.getTimestamp("last_submitted_at");
        if (ts != null) r.setLastSubmittedAt(ts.toLocalDateTime());

        return r;
    };

    @Override
    public Optional<CodingQuestionResponse> findById(Long questionId, Long userId) {
        var sql = new StringBuilder("SELECT q.*, t.name AS topic_name");

        var params = new ArrayList<>();

        if (userId != null) {
            sql.append(", cs.status AS submission_status, cs.submitted_at AS last_submitted_at");
        } else {
            sql.append(", NULL AS submission_status, NULL AS last_submitted_at");
        }

        sql.append("""
             FROM coding_questions q
             JOIN topics t ON t.id = q.topic_id
            """);

        if (userId != null) {
            sql.append("""
                LEFT JOIN code_submissions cs
                    ON  cs.question_id = ?
                    AND cs.user_id     = ?
                    AND cs.submitted_at = (
                        SELECT submitted_at
                        FROM code_submissions
                        WHERE question_id = ?
                          AND user_id     = ?
                        ORDER BY
                            CASE WHEN status = 'Accepted' THEN 0 ELSE 1 END,
                            submitted_at DESC
                        LIMIT 1
                    )
                """);
            params.add(questionId);
            params.add(userId);
            params.add(questionId);
            params.add(userId);
        }

        sql.append(" WHERE q.id = ? AND q.is_active = true");
        params.add(questionId);

        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray())
                .stream().findFirst();
    }

    @Override
    public List<CodingQuestionResponse> findAll(
            Long programId, Long topicId, Long userId, String difficulty) {

        var sql = new StringBuilder("SELECT q.*, t.name AS topic_name");

        var params = new ArrayList<>();

        if (userId != null) {
            sql.append(", cs.status AS submission_status, cs.submitted_at AS last_submitted_at");
        } else {
            sql.append(", NULL AS submission_status, NULL AS last_submitted_at");
        }

        sql.append("""
             FROM coding_questions q
             JOIN topics t ON t.id = q.topic_id
            """);

        if (userId != null) {
            sql.append("""
                LEFT JOIN (
                    SELECT question_id,
                           status,
                           submitted_at,
                           ROW_NUMBER() OVER (
                               PARTITION BY question_id
                               ORDER BY
                                 CASE WHEN status = 'Accepted' THEN 0 ELSE 1 END,
                                 submitted_at DESC
                           ) AS rn
                    FROM code_submissions
                    WHERE user_id = ?
                ) cs ON cs.question_id = q.id AND cs.rn = 1
                """);
            params.add(userId);
        }

        sql.append(" WHERE q.is_active = true");

        if (programId  != null) { sql.append(" AND q.program_id = ?");  params.add(programId); }
        if (topicId    != null) { sql.append(" AND q.topic_id = ?");    params.add(topicId); }
        if (difficulty != null) { sql.append(" AND q.difficulty = ?");  params.add(difficulty); }

        sql.append(" ORDER BY q.id ASC");

        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }
}