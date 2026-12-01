package pk.edu.shu.bijli;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="app_users")
class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(unique=true,nullable=false) String username;
    @Column(nullable=false) String password;
    @Column(nullable=false) String role="USER";
    protected AppUser() {}
    AppUser(String username,String password,String role){this.username=username;this.password=password;this.role=role;}
    public Long getId(){return id;} public String getUsername(){return username;} public String getRole(){return role;}
}

@Entity
class PlannerItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) String type;
    @Column(nullable=false) String title;
    String detail;
    LocalDateTime startsAt;
    LocalDateTime endsAt;
    String status="Planned";
    String owner;
    protected PlannerItem() {}
    PlannerItem(String type,String title,String detail,LocalDateTime start,LocalDateTime end,String owner){this.type=type;this.title=title;this.detail=detail;this.startsAt=start;this.endsAt=end;this.owner=owner;}
    public Long getId(){return id;} public String getType(){return type;} public String getTitle(){return title;} public String getDetail(){return detail;} public LocalDateTime getStartsAt(){return startsAt;} public LocalDateTime getEndsAt(){return endsAt;} public String getStatus(){return status;}
}
