package com.cfs.BookMyShow.Deleting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class Reset {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    public void resetIds(String tableName) {

        String sql = "SELECT MAX(id) FROM " + tableName;

        Integer maxId = jdbcTemplate.queryForObject(sql, Integer.class);

        int nextId = (maxId == null) ? 1 : maxId + 1;

        jdbcTemplate.execute("ALTER TABLE " + tableName + " AUTO_INCREMENT = " + nextId);
    }
}
