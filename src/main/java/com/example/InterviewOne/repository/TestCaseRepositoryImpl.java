package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.TestCaseResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@AllArgsConstructor
public class TestCaseRepositoryImpl implements TestCaseRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<TestCaseResponse> rowMapper = (rs, rn) -> {
        TestCaseResponse tc = new TestCaseResponse();
        tc.setId(rs.getLong("id"));
        tc.setQuestionId(rs.getLong("question_id"));
        tc.setInput(rs.getString("input"));
        tc.setExpectedOutput(rs.getString("expected_output"));
        tc.setIsPublic(rs.getBoolean("is_public"));
        tc.setOrderIndex(rs.getInt("order_index"));
        tc.setExplanation(rs.getString("explanation"));
        return tc;
    };

    public List<TestCaseResponse> findAllByQuestionId(Long questionId) {
        String sql = """
            SELECT * FROM test_cases
            WHERE question_id = ?
            ORDER BY order_index ASC
            """;
        return jdbcTemplate.query(sql, rowMapper, questionId);
    }

    public List<TestCaseResponse> findPublicByQuestionId(Long questionId) {
        String sql = """
            SELECT * FROM test_cases
            WHERE question_id = ? AND is_public = true
            ORDER BY order_index ASC
            """;
        return jdbcTemplate.query(sql, rowMapper, questionId);
    }
}