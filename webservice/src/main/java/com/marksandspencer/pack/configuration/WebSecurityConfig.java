package com.marksandspencer.pack.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configurers.provisioning.InMemoryUserDetailsManagerConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Configuration("WebSecurityConfig")
@EnableWebSecurity
@EnableConfigurationProperties
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    private static final String HASHING_ALGORITHM = "SHA-512";

    private static final String PASSWORD_PREFIX = "{" + HASHING_ALGORITHM + "}";

    @Autowired
    private User user;

    @Override
    protected void configure(final HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .antMatchers("/login").permitAll()
                .antMatchers(HttpMethod.GET, "/metrics").permitAll()
                .antMatchers(HttpMethod.GET, "/health").permitAll()
                .antMatchers(HttpMethod.GET, "/**").permitAll()  // changed for allowing all traffic ref :https://jira.marksandspencer.app/browse/MFS-5483
                .antMatchers(HttpMethod.POST, "/**").permitAll() // changed for allowing all traffic ref :https://jira.marksandspencer.app/browse/MFS-5483
                .anyRequest().fullyAuthenticated()
                .and()
                .httpBasic()
                .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .csrf().disable();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        final CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST"));
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Autowired
    @SuppressWarnings("deprecation")
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        Map<String, PasswordEncoder> encoders = new HashMap<>(1);
        encoders.put(HASHING_ALGORITHM, new MessageDigestPasswordEncoder(HASHING_ALGORITHM));
        PasswordEncoder encoder = new DelegatingPasswordEncoder(HASHING_ALGORITHM, encoders);
        InMemoryUserDetailsManagerConfigurer<AuthenticationManagerBuilder> inMemoryAuthentication = auth.inMemoryAuthentication()
                .passwordEncoder(encoder);
        for (String credential:user.getCredentials()) {
            inMemoryAuthentication.withUser(credential.split(":")[0]).password(
                    PASSWORD_PREFIX + credential.split(":")[1]).roles("USER");
        }
    }

    @Bean
    @ConfigurationProperties(prefix = "user")
    public User user() {
        return new User();
    }

    public static class User {
        private final List<String> credentials = new ArrayList<String>();

        public List<String> getCredentials() {
            return this.credentials;
        }
    }
}

