package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CodeSubmissionResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class CodeSubmissionRepositoryImpl implements CodeSubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CodeSubmissionResponse> submissionRowMapper = (rs, rn) -> {
        CodeSubmissionResponse s = new CodeSubmissionResponse();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        s.setQuestionId(rs.getLong("question_id"));
        s.setLanguage(rs.getString("language"));
        s.setCode(rs.getString("code"));
        s.setStatus(rs.getString("status"));
        s.setRuntimeMs((Integer) rs.getObject("runtime_ms"));
        s.setMemoryKb((Integer) rs.getObject("memory_kb"));
        Timestamp ts = rs.getTimestamp("submitted_at");
        if (ts != null) s.setSubmittedAt(ts.toLocalDateTime());
        return s;
    };

    public Long insertSubmissionAndGetId(Long userId, Long questionId, String language, String code) {
        var sql = """
                INSERT INTO code_submissions
                  (user_id, question_id, language, code, status)
                VALUES (?, ?, ?, ?, 'Pending')
                """;

        var keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            var ps = con.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, userId);
            ps.setLong(2, questionId);
            ps.setString(3, language);
            ps.setString(4, code);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new RuntimeException("Failed to retrieve generated submission ID");
        return key.longValue();
    }

    public void updateSubmissionStatus(Long submissionId, String status, Integer runtimeMs, Integer memoryKb) {
        var sql = """
                UPDATE code_submissions
                SET status = ?, runtime_ms = ?, memory_kb = ?
                WHERE id = ?
                """;
        jdbcTemplate.update(sql, status, runtimeMs, memoryKb, submissionId);
    }

    public Optional<CodeSubmissionResponse> findById(Long id) {
        var sql = "SELECT * FROM code_submissions WHERE id = ?";
        return jdbcTemplate.query(sql, submissionRowMapper, id).stream().findFirst();
    }

    public List<CodeSubmissionResponse> findByUserAndQuestionId(Long userId, Long questionId) {
        var sql = """
                SELECT * FROM code_submissions
                WHERE user_id = ? AND question_id = ?
                ORDER BY submitted_at DESC
                """;
        return jdbcTemplate.query(sql, submissionRowMapper, userId, questionId);
    }
}