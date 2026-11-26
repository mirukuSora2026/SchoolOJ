package com.mirukusora26.soj.databases;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public DatabaseInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        jdbc.execute("CALL soj_ensure_default_settings()");
    }

    public int update(String sql, Object... params) {
        return jdbc.update(sql, params);
    }

    public long insertReturningId(String sql, Object... params) {
        Long id = jdbc.queryForObject(sql, Long.class, params);
        if (id == null) {
            throw new IllegalStateException("저장한 행의 ID를 받지 못했습니다.");
        }
        return id;
    }

    public boolean queryBoolean(String sql, Object... params) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, params));
    }

    public Optional<String> findSetting(String key) {
        return jdbc.queryForList("""
                SELECT setting_value
                FROM oj_settings
                WHERE setting_key = ?
                """, String.class, key)
                .stream()
                .findFirst();
    }

}

@Entity
@Table(name = "oj_settings")
class OjSetting {

    @Id
    @Column(name = "setting_key")
    private String key;

    @Column(name = "setting_value", nullable = false)
    private String value;

    protected OjSetting() {
    }
}
