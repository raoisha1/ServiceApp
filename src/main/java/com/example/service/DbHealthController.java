package com.example.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DbHealthController {
  private final JdbcTemplate jdbc;
  public DbHealthController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  @GetMapping("/db/ping")
  public String ping() {
    String v = jdbc.queryForObject("select version()", String.class);
    return "DB OK: " + v;
  }
}