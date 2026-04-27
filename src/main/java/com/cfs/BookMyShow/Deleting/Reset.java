package com.cfs.bms.Deleting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Reset {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    public void resetIds(String tableName) {
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
        String sql = "UPDATE " + tableName + " t " +
                "JOIN (SELECT id, (@count := @count + 1) AS new_id FROM " + tableName + " ORDER BY id) temp " +
                "ON t.id = temp.id " +
                "SET t.id = temp.new_id";

        jdbcTemplate.execute("SET @count = 0");
        jdbcTemplate.execute(sql);
        jdbcTemplate.execute("ALTER TABLE " + tableName + " AUTO_INCREMENT = 1");

        // Enable foreign key checks
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
    }
}
