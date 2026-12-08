package checks.security;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

// Tests for @EnableWebSecurity.
// Tests for printStackTrace are in java/checks/security/DebugFeatureEnabledCheckSample.java
@EnableWebSecurity(debug = true)

@EnableWebSecurity(unknown = true, debug = Boolean.TRUE)

@EnableWebSecurity(debug = false)
@EnableWebSecurity(debug)
@EnableWebSecurity(true)
@EnableWebSecurity
public class WebSecurityConfig {
}
