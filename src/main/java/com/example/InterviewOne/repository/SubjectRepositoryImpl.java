package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.SubjectResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class SubjectRepositoryImpl implements SubjectRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SubjectResponse> subjectResponseRowMapper = (rs, rowNum) -> SubjectResponse.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .code(rs.getString("code"))
            .isCoding(rs.getBoolean("is_coding"))
            .totalTopics(rs.getObject("total_topics") != null ? rs.getInt("total_topics") : null)
            .completedTopics(rs.getObject("completed_topics") != null ? rs.getInt("completed_topics") : null)
            .build();

    @Override
    public Optional<SubjectResponse> findById(Long id, Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT id, name, code, is_coding,
                           NULL AS total_topics, NULL AS completed_topics
                    FROM subjects
                    WHERE id = ?
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper, id).stream().findFirst();
        } else {
            var sql = """
                    SELECT s.id, s.name, s.code, s.is_coding,
                           COALESCE(stats.total_topics, 0)     AS total_topics,
                           COALESCE(stats.completed_topics, 0) AS completed_topics
                    FROM subjects s
                    LEFT JOIN (
                        SELECT t.subject_id,
                               COUNT(*) AS total_topics,
                               SUM(CASE WHEN q_stats.attempted_q = q_stats.total_q
                                         AND q_stats.total_q > 0 THEN 1 ELSE 0 END) AS completed_topics
                        FROM topics t
                        JOIN (
                            SELECT oq.topic_id,
                                   COUNT(DISTINCT oq.id)          AS total_q,
                                   COUNT(DISTINCT qa.question_id) AS attempted_q
                            FROM objective_questions oq
                            LEFT JOIN question_attempts qa
                                   ON qa.question_id = oq.id AND qa.user_id = ?
                            JOIN topics t2 ON t2.id = oq.topic_id
                            JOIN subjects s2 ON s2.id = t2.subject_id AND s2.is_coding = false
                            GROUP BY oq.topic_id

                            UNION ALL

                            SELECT cq.topic_id,
                                   COUNT(DISTINCT cq.id) AS total_q,
                                   COUNT(DISTINCT CASE WHEN cs.status = 'Accepted'
                                                       THEN cs.question_id END) AS attempted_q
                            FROM coding_questions cq
                            LEFT JOIN code_submissions cs
                                   ON cs.question_id = cq.id AND cs.user_id = ?
                            JOIN topics t3 ON t3.id = cq.topic_id
                            JOIN subjects s3 ON s3.id = t3.subject_id AND s3.is_coding = true
                            GROUP BY cq.topic_id
                        ) q_stats ON t.id = q_stats.topic_id
                        GROUP BY t.subject_id
                    ) stats ON s.id = stats.subject_id
                    WHERE s.id = ?
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper, userId, userId, id).stream().findFirst();
        }
    }

    @Override
    public List<SubjectResponse> findByProgramId(Long programId, Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT s.id, s.name, s.code, s.is_coding,
                           NULL AS total_topics, NULL AS completed_topics
                    FROM subjects s
                    JOIN program_subjects ps ON s.id = ps.subject_id
                    WHERE ps.program_id = ?
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper, programId);
        } else {
            var sql = """
                    SELECT s.id, s.name, s.code, s.is_coding,
                           COALESCE(stats.total_topics, 0)     AS total_topics,
                           COALESCE(stats.completed_topics, 0) AS completed_topics
                    FROM subjects s
                    JOIN program_subjects ps ON s.id = ps.subject_id
                    LEFT JOIN (
                        SELECT t.subject_id,
                               COUNT(*) AS total_topics,
                               SUM(CASE WHEN q_stats.attempted_q = q_stats.total_q
                                         AND q_stats.total_q > 0 THEN 1 ELSE 0 END) AS completed_topics
                        FROM topics t
                        JOIN (
                            SELECT oq.topic_id,
                                   COUNT(DISTINCT oq.id)          AS total_q,
                                   COUNT(DISTINCT qa.question_id) AS attempted_q
                            FROM objective_questions oq
                            LEFT JOIN question_attempts qa
                                   ON qa.question_id = oq.id AND qa.user_id = ?
                            JOIN topics t2 ON t2.id = oq.topic_id
                            JOIN subjects s2 ON s2.id = t2.subject_id AND s2.is_coding = false
                            WHERE oq.program_id = ?
                            GROUP BY oq.topic_id

                            UNION ALL

                            SELECT cq.topic_id,
                                   COUNT(DISTINCT cq.id) AS total_q,
                                   COUNT(DISTINCT CASE WHEN cs.status = 'Accepted'
                                                       THEN cs.question_id END) AS attempted_q
                            FROM coding_questions cq
                            LEFT JOIN code_submissions cs
                                   ON cs.question_id = cq.id AND cs.user_id = ?
                            JOIN topics t3 ON t3.id = cq.topic_id
                            JOIN subjects s3 ON s3.id = t3.subject_id AND s3.is_coding = true
                            WHERE cq.program_id = ?
                            GROUP BY cq.topic_id
                        ) q_stats ON t.id = q_stats.topic_id
                        GROUP BY t.subject_id
                    ) stats ON s.id = stats.subject_id
                    WHERE ps.program_id = ?
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper,
                    userId, programId, userId, programId, programId);
        }
    }

    @Override
    public List<SubjectResponse> findAll(Long userId) {
        if (userId == null) {
            var sql = """
                    SELECT id, name, code, is_coding,
                           NULL AS total_topics, NULL AS completed_topics
                    FROM subjects
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper);
        } else {
            var sql = """
                    SELECT s.id, s.name, s.code, s.is_coding,
                           COALESCE(stats.total_topics, 0)     AS total_topics,
                           COALESCE(stats.completed_topics, 0) AS completed_topics
                    FROM subjects s
                    LEFT JOIN (
                        SELECT t.subject_id,
                               COUNT(*) AS total_topics,
                               SUM(CASE WHEN q_stats.attempted_q = q_stats.total_q
                                         AND q_stats.total_q > 0 THEN 1 ELSE 0 END) AS completed_topics
                        FROM topics t
                        JOIN (
                            SELECT oq.topic_id,
                                   COUNT(DISTINCT oq.id)          AS total_q,
                                   COUNT(DISTINCT qa.question_id) AS attempted_q
                            FROM objective_questions oq
                            LEFT JOIN question_attempts qa
                                   ON qa.question_id = oq.id AND qa.user_id = ?
                            JOIN topics t2 ON t2.id = oq.topic_id
                            JOIN subjects s2 ON s2.id = t2.subject_id AND s2.is_coding = false
                            GROUP BY oq.topic_id

                            UNION ALL

                            SELECT cq.topic_id,
                                   COUNT(DISTINCT cq.id) AS total_q,
                                   COUNT(DISTINCT CASE WHEN cs.status = 'Accepted'
                                                       THEN cs.question_id END) AS attempted_q
                            FROM coding_questions cq
                            LEFT JOIN code_submissions cs
                                   ON cs.question_id = cq.id AND cs.user_id = ?
                            JOIN topics t3 ON t3.id = cq.topic_id
                            JOIN subjects s3 ON s3.id = t3.subject_id AND s3.is_coding = true
                            GROUP BY cq.topic_id
                        ) q_stats ON t.id = q_stats.topic_id
                        GROUP BY t.subject_id
                    ) stats ON s.id = stats.subject_id
                    """;
            return jdbcTemplate.query(sql, subjectResponseRowMapper, userId, userId);
        }
    }
}