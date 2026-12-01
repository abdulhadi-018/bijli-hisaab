package pk.edu.shu.bijli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@Configuration
class SeedData {
    @Bean CommandLineRunner seed(UserRepository users,PlannerRepository items,PasswordEncoder encoder){return args->{
        if(users.findByUsername("admin").isEmpty())users.save(new AppUser("admin",encoder.encode("BijliAdmin21!"),"ADMIN"));
        if(users.findByUsername("student").isEmpty())users.save(new AppUser("student",encoder.encode("BijliUser21!"),"USER"));
        if(items.findByTypeOrderByStartsAtAsc("Schedule").isEmpty()){
            LocalDateTime tomorrow=LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
            items.save(new PlannerItem("Schedule","DEMO · Sample outage","Demo only — not an official utility schedule",tomorrow,tomorrow.plusHours(2),"PUBLIC"));
        }
    };}
}
