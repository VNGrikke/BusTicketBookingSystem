package com.ra.base_spring_boot.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.ra.base_spring_boot.model.enums.RoleName;
import com.ra.base_spring_boot.repository.account.BlacklistTokenRepo;
import com.ra.base_spring_boot.security.jwt.JwtAuthFilter;
import com.ra.base_spring_boot.security.jwt.JwtTokenProvider;
import com.ra.base_spring_boot.security.mes.CustomAccessDeniedHandler;
import com.ra.base_spring_boot.security.mes.CustomAuthenticationEntryPoint;
import com.ra.base_spring_boot.security.principle.CustomAccountDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomAccountDetailsService userDetailsService;
    private final BlacklistTokenRepo blacklistTokenRepo;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ObjectMapper mapper) throws Exception {
        JwtAuthFilter jwtFilter = new JwtAuthFilter(jwtTokenProvider, userDetailsService, blacklistTokenRepo, mapper);

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                // auth
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password", // đăng xuất, kích hoạt tài khoản cần đăng nhập

                                // bus
                                "/api/buses",

                                //company
                                "api/bus-companies/detail/**",
                                "api/bus-companies",
                                "/api/bus-companies/list/**",

                                //station
                                "/api/stations",
                                "api/stations/detail/**",

                                //banner
                                "api/banners",

                                //route
                                "api/routes",
                                "api/routes/detail/**",

                                //seat
                                "/api/seats/list/**",

                                //payment providers
                                "/api/payment-providers",

                                // bus-reviews
                                "/api/buses/reviews/list/**",

                                //home
                                "/api/home/**",

                                //policy
                                "/api/cancellation-policies/list",


                                // swagger
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/accounts/**",
                                "/api/stations/**",

                                //bus
                                "/api/buses/create",
                                "/api/buses/update/**",

                                // company
                                "/api/bus-companies/create",
                                "/api/bus-companies/update/**",
                                "/api/bus-companies/register",
                                "/api/bus-companies/sync",
                                "api/bus-companies/unregister",


                                //station
                                "/api/stations/create",
                                "/api/stations/update/**",

                                //banner
                                "/api/banners/create",
                                "/api/banners/update/**",
                                "api/banners/delete/**",

                                //route
                                "api/routes/create",
                                "api/routes/update/**",

                                //seat
                                "/api/seats/create/**",
                                "/api/seats/delete/**",

                                // policy
                                "/api/cancellation-policies/create",
                                "/api/cancellation-policies/delete/**",


                                // payment-provider
                                "/api/payment-providers/create",
                                "/api/payment-providers/delete/**",


                                //schedule
                                "/api/schedules/create",
                                "/api/schedules/export/**",
                                "/api/schedules/delete/**",
                                "/api/schedules/update/**"

                        ).hasAuthority(RoleName.ROLE_ADMIN.name())


                        .anyRequest().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new CustomAuthenticationEntryPoint(mapper))
                        .accessDeniedHandler(new CustomAccessDeniedHandler(mapper))
                )

                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
