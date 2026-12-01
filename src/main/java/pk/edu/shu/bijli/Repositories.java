package pk.edu.shu.bijli;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

interface UserRepository extends JpaRepository<AppUser,Long> { Optional<AppUser> findByUsername(String username); }
interface PlannerRepository extends JpaRepository<PlannerItem,Long> {
    List<PlannerItem> findByOwnerOrderByStartsAtAsc(String owner);
    List<PlannerItem> findByOwnerAndTypeInOrderByStartsAtAsc(String owner, List<String> types);
    List<PlannerItem> findByTypeOrderByStartsAtAsc(String type);
    Optional<PlannerItem> findFirstByTypeAndStartsAtAfterOrderByStartsAtAsc(String type, LocalDateTime startsAt);
}
