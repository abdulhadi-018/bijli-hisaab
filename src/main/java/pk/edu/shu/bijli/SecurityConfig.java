package pk.edu.shu.bijli;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(UserRepository users){return username -> users.findByUsername(username).map(u -> User.withUsername(u.username).password(u.password).roles(u.role).build()).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));}
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a->a.requestMatchers("/","/login","/register","/css/**","/js/**").permitAll().requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated())
                .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/dashboard",true).permitAll())
                .logout(l->l.logoutSuccessUrl("/login?logout").permitAll()).build();
    }
}
