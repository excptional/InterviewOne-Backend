package com.example.InterviewOne.repository;

import com.example.InterviewOne.data.CompanyResponse;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class CompanyRepositoryImpl implements CompanyRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CompanyResponse> companyRowMapper = (rs, rowNum) -> {
        CompanyResponse company = new CompanyResponse();

        company.setId(rs.getLong("id"));
        company.setName(rs.getString("name"));
        company.setCode(rs.getString("code"));
        company.setLogoUrl(rs.getString("logo_url"));
        company.setDescription(rs.getString("description"));
        company.setSalaryOffered(rs.getString("avg_salary_offered"));

        return company;
    };

    @Override
    public Optional<CompanyResponse> findById(Long id) {
        var sql = """
                SELECT *
                FROM companies
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, companyRowMapper, id).stream().findFirst();
    }

    @Override
    public List<CompanyResponse> findAll() {
        var sql = """
                SELECT *
                FROM companies
                """;

        return jdbcTemplate.query(sql, companyRowMapper);
    }
}