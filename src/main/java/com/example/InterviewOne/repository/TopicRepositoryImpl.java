package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.TopicResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class TopicRepositoryImpl implements TopicRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<TopicResponse> topicResponseRowMapper = (rs, rowNum) -> {
        Integer total    = rs.getObject("total_questions")    != null ? rs.getInt("total_questions")    : null;
        Integer attempted = rs.getObject("attempted_questions") != null ? rs.getInt("attempted_questions") : null;
        Double percent = null;

        if (total != null && attempted != null) {
            percent = total == 0 ? 0.0 : Math.round((attempted * 10000.0) / total) / 100.0;
        }

        return TopicResponse.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .totalQuestions(total)
                .attemptedQuestions(attempted)
                .percentComplete(percent)
                .build();
    };

    @Override
    public Optional<TopicResponse> findById(Long id, Long programId, Long userId) {
        if (userId == null || programId == null) {
            var sql = """
                    SELECT id, name,
                           NULL as total_questions, NULL as attempted_questions
                    FROM topics WHERE id = ?
                    """;
            return jdbcTemplate.query(sql, topicResponseRowMapper, id).stream().findFirst();
        } else {
            var sql = """
                    SELECT t.id, t.name,
                           COALESCE(stats.total_questions, 0)    AS total_questions,
                           COALESCE(stats.attempted_questions, 0) AS attempted_questions
                    FROM topics t
                    JOIN subjects s ON s.id = t.subject_id
                    LEFT JOIN (
                        SELECT oq.topic_id,
                               COUNT(DISTINCT oq.id)          AS total_questions,
                               COUNT(DISTINCT qa.question_id) AS attempted_questions
                        FROM objective_questions oq
                        LEFT JOIN question_attempts qa
                               ON qa.question_id = oq.id AND qa.user_id = ?
                        WHERE oq.program_id = ? AND oq.topic_id = ?
                          AND EXISTS (SELECT 1 FROM subjects sx
                                      JOIN topics tx ON tx.subject_id = sx.id
                                      WHERE tx.id = oq.topic_id AND sx.is_coding = FALSE)
                        GROUP BY oq.topic_id

                        UNION ALL

                        SELECT cq.topic_id,
                               COUNT(DISTINCT cq.id) AS total_questions,
                               COUNT(DISTINCT CASE WHEN cs.status = 'Accepted'
                                                   THEN cs.question_id END) AS attempted_questions
                        FROM coding_questions cq
                        LEFT JOIN code_submissions cs
                               ON cs.question_id = cq.id AND cs.user_id = ?
                        WHERE cq.program_id = ? AND cq.topic_id = ?
                          AND EXISTS (SELECT 1 FROM subjects sx
                                      JOIN topics tx ON tx.subject_id = sx.id
                                      WHERE tx.id = cq.topic_id AND sx.is_coding = TRUE)
                        GROUP BY cq.topic_id
                    ) stats ON t.id = stats.topic_id
                    WHERE t.id = ?
                    """;
            return jdbcTemplate.query(sql, topicResponseRowMapper,
                    userId, programId, id,
                    userId, programId, id,
                    id).stream().findFirst();
        }
    }

    @Override
    public List<TopicResponse> findAll() {
        var sql = """
                SELECT id, name,
                       NULL as total_questions, NULL as attempted_questions
                FROM topics
                """;
        return jdbcTemplate.query(sql, topicResponseRowMapper);
    }

    @Override
    public List<TopicResponse> findBySubjectId(Long subjectId) {
        var sql = """
                SELECT t.id, t.name,
                       NULL as total_questions, NULL as attempted_questions
                FROM topics t
                JOIN subjects s ON s.id = t.subject_id
                WHERE s.id = ?
                """;
        return jdbcTemplate.query(sql, topicResponseRowMapper, subjectId);
    }

    @Override
    public List<TopicResponse> findBySubjectAndProgramId(Long programId, Long subjectId, Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT t.id, t.name,
                           NULL as total_questions, NULL as attempted_questions
                    FROM topics t
                    JOIN program_subjects ps ON ps.subject_id = t.subject_id
                    WHERE ps.subject_id = ? AND ps.program_id = ?
                    """;
            return jdbcTemplate.query(sql, topicResponseRowMapper, subjectId, programId);
        } else {
            var sql = """
                    SELECT t.id, t.name,
                           COALESCE(stats.total_questions, 0)     AS total_questions,
                           COALESCE(stats.attempted_questions, 0) AS attempted_questions
                    FROM topics t
                    JOIN subjects s ON s.id = t.subject_id
                    JOIN program_subjects ps ON ps.subject_id = t.subject_id
                    LEFT JOIN (
                        SELECT oq.topic_id,
                               COUNT(DISTINCT oq.id)          AS total_questions,
                               COUNT(DISTINCT qa.question_id) AS attempted_questions
                        FROM objective_questions oq
                        LEFT JOIN question_attempts qa
                               ON qa.question_id = oq.id AND qa.user_id = ?
                        JOIN topics t2 ON t2.id = oq.topic_id
                        JOIN subjects s2 ON s2.id = t2.subject_id AND s2.is_coding = FALSE
                        WHERE oq.program_id = ? AND t2.subject_id = ?
                        GROUP BY oq.topic_id

                        UNION ALL

                        SELECT cq.topic_id,
                               COUNT(DISTINCT cq.id) AS total_questions,
                               COUNT(DISTINCT CASE WHEN cs.status = 'Accepted'
                                                   THEN cs.question_id END) AS attempted_questions
                        FROM coding_questions cq
                        LEFT JOIN code_submissions cs
                               ON cs.question_id = cq.id AND cs.user_id = ?
                        JOIN topics t3 ON t3.id = cq.topic_id
                        JOIN subjects s3 ON s3.id = t3.subject_id AND s3.is_coding = TRUE
                        WHERE cq.program_id = ? AND t3.subject_id = ?
                        GROUP BY cq.topic_id
                    ) stats ON t.id = stats.topic_id
                    WHERE ps.subject_id = ? AND ps.program_id = ?
                    """;
            return jdbcTemplate.query(sql, topicResponseRowMapper,
                    userId, programId, subjectId,
                    userId, programId, subjectId,
                    subjectId, programId);
        }
    }
}