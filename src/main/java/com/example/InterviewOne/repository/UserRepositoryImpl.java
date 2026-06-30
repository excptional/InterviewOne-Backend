package com.example.InterviewOne.repository;

import com.example.InterviewOne.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        return user;
    };

    @Override
    public int save(String name, String email, String role) {
        var sql = """
                INSERT INTO users (name, email, role)
                VALUES (?, ?, ?)
                """;

        var keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, role);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) throw new RuntimeException("Failed to retrieve generated user ID");
        return key.intValue();
    }

    @Override
    public Optional<User> findById(Long id) {
        var sql = """
                SELECT * FROM users
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, userRowMapper, id).stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        var sql = """
                SELECT * FROM users
                WHERE email = ?
                """;

        return jdbcTemplate.query(sql, userRowMapper, email).stream().findFirst();
    }

    @Override
    public boolean existsByEmail(String email) {
        var sql = """
                SELECT COUNT(*)
                FROM users
                WHERE email = ?
                """;

        var count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }
}