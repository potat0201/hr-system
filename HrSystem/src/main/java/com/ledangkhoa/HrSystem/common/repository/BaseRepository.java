package com.ledangkhoa.HrSystem.common.repository;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BaseRepository<T> {
    protected final NamedParameterJdbcTemplate jdbcTemplate;
    protected final RowMapper<T> rowMapper;
    protected final String tableName;
    protected final String idColumn;

    public BaseRepository(NamedParameterJdbcTemplate jdbcTemplate,
                              RowMapper<T> rowMapper,
                              String tableName,
                              String idColumn) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
        this.tableName = tableName;
        this.idColumn = idColumn;
    }

    public List<T> findAll() {
        String sql = "SELECT * FROM " + tableName;
        return jdbcTemplate.query(sql, rowMapper);
    }

    public List<T> findAllPaging(int page, int limit, String sortColumn) {
        int offset = 0;

        if (page > 0) {
            offset = (page - 1) * limit;
        }

        String sql = String.format("SELECT * FROM %s \n" +
                "ORDER BY %s DESC \n" +
                "LIMIT :limit OFFSET :offset", tableName, sortColumn);
        // offset < data <= offset + limit

        Map<String, Object> params = new HashMap<>();
        params.put("limit", limit);
        params.put("offset", offset);

        return jdbcTemplate.query(sql, params, rowMapper);
    }

    public T findById(Object id) {
        String sql = "SELECT * FROM " + tableName + " WHERE " + idColumn + " = :id";
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);

        try {
            return jdbcTemplate.queryForObject(sql, params, rowMapper);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int deleteById(Object id) {
        String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + " = :id";
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);

        return jdbcTemplate.update(sql, params);
    }
}
