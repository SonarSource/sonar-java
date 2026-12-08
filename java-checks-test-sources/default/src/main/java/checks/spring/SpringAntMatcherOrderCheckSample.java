package checks.spring;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;

public class SpringAntMatcherOrderCheckSample {

  protected void configure(HttpSecurity http, String dynamicUrl) throws Exception {

    http
      .authorizeRequests()
        .antMatchers("/login/*me").permitAll()

        .antMatchers("/login/admin").hasRole("ADMIN")
        .antMatchers("/login/home").permitAll()

        .antMatchers(
          "/lo?in",

          dynamicUrl,
          "/login"

        ).permitAll();

    http
      .authorizeRequests()
        .antMatchers("/login/home").permitAll()
        .antMatchers("/login").hasRole("ADMIN")
        .antMatchers("/login/*me").permitAll();

    http
      .authorizeRequests()
      .antMatchers(HttpMethod.GET,"/home").permitAll()
      .antMatchers(HttpMethod.POST,"/home").permitAll();

    http
      .antMatcher("/root1")
        .authorizeRequests()
          .antMatchers("/level1").permitAll()
    .and()
      .antMatcher("/root2")
        .authorizeRequests()
          .antMatchers("/level1").permitAll();

    http
      .antMatcher("/root1")
        .authorizeRequests()
          .antMatchers("/level1").permitAll()
          .antMatchers("/level1").permitAll();

    http
      .authorizeRequests()
        .antMatchers("/", "/index", "/secured/*/**", "/authenticate").permitAll()

        .antMatchers("/secured/*/index", "/secured/socket", "/secured/success").authenticated()

        .anyRequest().authenticated();

    ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry authorizeRequests = http.authorizeRequests();
    authorizeRequests.antMatchers("/login").permitAll();
    authorizeRequests.antMatchers("/login").permitAll(); // false-negative, limitation

    // coverage
    Object o = http
      .authorizeRequests()
      .antMatchers();

  }

}
