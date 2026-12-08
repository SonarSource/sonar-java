package checks;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.RowMapperResultSetExtractor;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.EmptySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.jdbc.JdbcDaoImpl;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

public class SQLInjectionCheckSample {

  void testJdbcClient(String input, JdbcClient jdbcClient) {
    jdbcClient.sql("SELECT " + input).query();
  }

  void testJdbcDao(String input, JdbcDaoImpl jdbcDao) {
    jdbcDao.setAuthoritiesByUsernameQuery("SELECT " + input);
    jdbcDao.setGroupAuthoritiesByUsernameQuery("SELECT " + input);
    jdbcDao.setUsersByUsernameQuery("SELECT " + input);
  }

  void testJdbcOperations(String input, JdbcOperations jdbcOperations, RowMapper<String> rowMapper) {
    jdbcOperations.execute("SELECT " + input);
    jdbcOperations.queryForStream("SELECT " + input, rowMapper);
  }

  void testJdbcTemplate(String input, JdbcTemplate jdbcTemplate, RowMapper<String> rowMapper) {
    jdbcTemplate.execute("SELECT " + input);
    jdbcTemplate.queryForStream("SELECT " + input, rowMapper);
  }

  void testNamedParameterJdbcTemplate(String input, NamedParameterJdbcTemplate namedParameterJdbcTemplate, RowMapper<String> rowMapper,
    PreparedStatementCallback<String> preparedStatementCallback) {
    namedParameterJdbcTemplate.batchUpdate("SELECT " + input, new SqlParameterSource[1]);
    namedParameterJdbcTemplate.execute("SELECT " + input, preparedStatementCallback);
    namedParameterJdbcTemplate.query("SELECT " + input, new BeanPropertySqlParameterSource(new Object()), new RowMapperResultSetExtractor(rowMapper));
    namedParameterJdbcTemplate.queryForList("SELECT " + input, EmptySqlParameterSource.INSTANCE);
    namedParameterJdbcTemplate.queryForMap("SELECT " + input, EmptySqlParameterSource.INSTANCE);
    namedParameterJdbcTemplate.queryForObject("SELECT " + input, EmptySqlParameterSource.INSTANCE, rowMapper);
    namedParameterJdbcTemplate.queryForRowSet("SELECT " + input, EmptySqlParameterSource.INSTANCE);
    namedParameterJdbcTemplate.queryForStream("SELECT " + input, EmptySqlParameterSource.INSTANCE, rowMapper);
    namedParameterJdbcTemplate.update("SELECT " + input, EmptySqlParameterSource.INSTANCE);
  }

  void testJdbcUserDetailsManager(String input) {
    JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager();
    jdbcUserDetailsManager.setChangePasswordSql("SELECT " + input);
    jdbcUserDetailsManager.setCreateAuthoritySql("SELECT " + input);
    jdbcUserDetailsManager.setCreateUserSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteGroupAuthoritiesSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteGroupAuthoritySql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteGroupMemberSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteGroupMembersSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteGroupSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteUserAuthoritiesSql("SELECT " + input);
    jdbcUserDetailsManager.setDeleteUserSql("SELECT " + input);
    jdbcUserDetailsManager.setFindAllGroupsSql("SELECT " + input);
    jdbcUserDetailsManager.setFindGroupIdSql("SELECT " + input);
    jdbcUserDetailsManager.setFindUsersInGroupSql("SELECT " + input);
    jdbcUserDetailsManager.setGroupAuthoritiesSql("SELECT " + input);
    jdbcUserDetailsManager.setInsertGroupAuthoritySql("SELECT " + input);
    jdbcUserDetailsManager.setInsertGroupMemberSql("SELECT " + input);
    jdbcUserDetailsManager.setInsertGroupSql("SELECT " + input);
    jdbcUserDetailsManager.setRenameGroupSql("SELECT " + input);
    jdbcUserDetailsManager.setUpdateUserSql("SELECT " + input);
    jdbcUserDetailsManager.setUserExistsSql("SELECT " + input);
  }

}
