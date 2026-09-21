package com.axog.crm.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

import com.axog.crm.security.JwtAuthFilter;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity(prePostEnabled = true)
@Order(2)
public class ApiSecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .antMatcher("/api/**")
                .csrf().disable()
                .authorizeRequests()

                .antMatchers("/api/auth/**", "/api/public/**", "/api/webhook/**", "/api/location/**")
                .permitAll()

                .antMatchers(HttpMethod.POST, "/api/admin/contractors")
                .permitAll()

                .antMatchers("/api/admin/**")
                .hasAnyRole("SUPER_ADMIN", "ADMIN")

                .antMatchers("/api/contractor/**")
                .hasRole("CONTRACTOR")

                .anyRequest().authenticated();

        // FILTER ORDER
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
