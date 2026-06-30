package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.ObjectiveQuestionResponse;
import com.example.InterviewOne.data.SaveAttemptRequest;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class ObjectiveQuestionRepositoryImpl implements ObjectiveQuestionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ObjectiveQuestionResponse> rowMapper = (rs, rowNum) -> {
        ObjectiveQuestionResponse r = new ObjectiveQuestionResponse();
        r.setId(rs.getLong("id"));
        r.setProgramId(rs.getLong("program_id"));
        r.setTopic(rs.getString("topic_name"));
        r.setTitle(rs.getString("title"));
        r.setQuestionText(rs.getString("question_text"));
        r.setQuestionType(rs.getString("question_type"));
        r.setDifficulty(rs.getString("difficulty"));
        r.setExplanation(rs.getString("explanation"));
        r.setOptionA(rs.getString("option_a"));
        r.setOptionB(rs.getString("option_b"));
        r.setOptionC(rs.getString("option_c"));
        r.setOptionD(rs.getString("option_d"));
        r.setCorrectAnswer(rs.getString("correct_answer"));
        r.setAttemptedAnswer(rs.getString("attempted_answer")); // null if never attempted
        return r;
    };

    @Override
    public Optional<ObjectiveQuestionResponse> findById(Long id, Long userId) {
        var sql = """
                SELECT q.*, t.name AS topic_name,
                       qa.selected_answer AS attempted_answer
                FROM objective_questions q
                JOIN topics t ON t.id = q.topic_id
                LEFT JOIN question_attempts qa
                       ON qa.question_id = q.id AND qa.user_id = ?
                WHERE q.id = ?
                """;

        return jdbcTemplate.query(sql, rowMapper, userId, id)
                .stream().findFirst();
    }

    @Override
    public List<ObjectiveQuestionResponse> findAll(
            Long programId, Long topicId, Long userId) {

        var sql = new StringBuilder("""
                SELECT q.*, t.name AS topic_name,
                       qa.selected_answer AS attempted_answer
                FROM objective_questions q
                JOIN topics t ON t.id = q.topic_id
                LEFT JOIN question_attempts qa
                       ON qa.question_id = q.id AND qa.user_id = ?
                WHERE 1 = 1
                """);

        var params = new ArrayList<>();
        params.add(userId);

        if (programId != null) { sql.append(" AND q.program_id = ?"); params.add(programId); }
        if (topicId != null)    { sql.append(" AND t.id = ?");         params.add(topicId); }

        return jdbcTemplate.query(sql.toString(), rowMapper, params.toArray());
    }

    @Override
    public int saveAttempt(SaveAttemptRequest request) {
        var sql = """
                INSERT INTO question_attempts
                    (user_id, question_id, selected_answer, is_correct, attempt_count, last_attempted_at)
                VALUES (?, ?, ?, ?, 1, NOW() AT TIME ZONE 'UTC')
                ON CONFLICT (user_id, question_id) DO UPDATE SET
                    selected_answer   = EXCLUDED.selected_answer,
                    is_correct        = EXCLUDED.is_correct,
                    attempt_count     = question_attempts.attempt_count + 1,
                    last_attempted_at = NOW() AT TIME ZONE 'UTC'
                """;

        return jdbcTemplate.update(sql,
                request.getUserId(), request.getQuestionId(),
                request.getSelectedAnswer(), request.getIsCorrect());
    }

    @Override
    public void saveAttempts(List<SaveAttemptRequest> requests) {
        var sql = """
                INSERT INTO question_attempts
                    (user_id, question_id, selected_answer, is_correct, attempt_count, last_attempted_at)
                VALUES (?, ?, ?, ?, 1, NOW() AT TIME ZONE 'UTC')
                ON CONFLICT (user_id, question_id) DO UPDATE SET
                    selected_answer   = EXCLUDED.selected_answer,
                    is_correct        = EXCLUDED.is_correct,
                    attempt_count     = question_attempts.attempt_count + 1,
                    last_attempted_at = NOW() AT TIME ZONE 'UTC'
                """;

        jdbcTemplate.batchUpdate(sql, requests, requests.size(), (ps, r) -> {
            ps.setLong(1, r.getUserId());
            ps.setLong(2, r.getQuestionId());
            ps.setString(3, r.getSelectedAnswer());
            ps.setBoolean(4, r.getIsCorrect());
        });
    }
}