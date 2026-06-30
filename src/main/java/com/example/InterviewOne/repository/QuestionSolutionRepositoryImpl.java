package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.QuestionSolutionResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@AllArgsConstructor
public class QuestionSolutionRepositoryImpl implements QuestionSolutionRepository {

    private JdbcTemplate jdbcTemplate;

    private final RowMapper<QuestionSolutionResponse> questionSolutionResponseRowMapper = (rs, rowNum) -> QuestionSolutionResponse.builder()
            .id(rs.getLong("id"))
            .questionId(rs.getLong("question_id"))
            .starterCode(rs.getString("starter_code"))
            .solutionCode(rs.getString("solution_code"))
            .explanation(rs.getString("explanation"))
            .language(rs.getString("language"))
            .build();

    @Override
    public List<QuestionSolutionResponse> findByQuestionId(Long questionId) {
        var sql = """
                SELECT * FROM question_solutions
                WHERE question_id = ?
                """;

        return jdbcTemplate.query(sql, questionSolutionResponseRowMapper, questionId);
    }

    @Override
    public Map<Long, List<QuestionSolutionResponse>> findByQuestionIds(List<Long> questionIds) {
        String placeholders = questionIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = """
            SELECT * FROM question_solutions
            WHERE question_id IN (%s)
            """.formatted(placeholders);

        List<QuestionSolutionResponse> solutions = jdbcTemplate.query(
                sql,
                questionSolutionResponseRowMapper,
                questionIds.toArray()
        );

        return solutions.stream()
                .collect(Collectors.groupingBy(
                        QuestionSolutionResponse::getQuestionId
                ));
    }
}