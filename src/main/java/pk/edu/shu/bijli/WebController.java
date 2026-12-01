package pk.edu.shu.bijli;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;

@Controller
class WebController {
    private final UserRepository users; private final PlannerRepository items; private final PasswordEncoder encoder;
    WebController(UserRepository users,PlannerRepository items,PasswordEncoder encoder){this.users=users;this.items=items;this.encoder=encoder;}
    @GetMapping("/") String home(){return "redirect:/dashboard";}
    @GetMapping("/login") String login(){return "login";}
    @GetMapping("/register") String register(){return "register";}
    @PostMapping("/register") String createUser(@RequestParam String username,@RequestParam String password,RedirectAttributes flash){
        if(username.isBlank()||password.length()<8){flash.addFlashAttribute("error","Enter a username and a password of at least 8 characters.");return "redirect:/register";}
        if(users.findByUsername(username.trim()).isPresent()){flash.addFlashAttribute("error","That username is already registered.");return "redirect:/register";}
        users.save(new AppUser(username.trim(),encoder.encode(password),"USER"));flash.addFlashAttribute("message","Account created. Please sign in.");return "redirect:/login";
    }
    @GetMapping("/dashboard") String dashboard(Model model,Authentication auth){model.addAttribute("items",items.findByOwnerOrderByStartsAtAsc(auth.getName()));model.addAttribute("name",auth.getName());return "dashboard";}
    @GetMapping("/planner") String planner(Model model,Authentication auth){model.addAttribute("items",items.findByOwnerOrderByStartsAtAsc(auth.getName()));model.addAttribute("kind","Activity");return "planner";}
    @GetMapping("/devices") String devices(Model model,Authentication auth){model.addAttribute("items",items.findByOwnerOrderByStartsAtAsc(auth.getName()).stream().filter(i->i.type.equals("Device")).toList());model.addAttribute("kind","Device");return "planner";}
    @GetMapping("/schedules") String schedules(Model model){model.addAttribute("items",items.findByTypeOrderByStartsAtAsc("Schedule"));return "schedules";}
    @GetMapping("/ledger") String ledger(Model model,Authentication auth){model.addAttribute("items",items.findByOwnerOrderByStartsAtAsc(auth.getName()).stream().filter(i->i.type.equals("Outage")).toList());return "ledger";}
    @PostMapping("/items") String add(@RequestParam String type,@RequestParam String title,@RequestParam(required=false) String detail,@RequestParam(required=false) String startsAt,@RequestParam(required=false) String endsAt,Authentication auth,RedirectAttributes flash){
        LocalDateTime s=parse(startsAt),e=parse(endsAt); if(title.isBlank()){flash.addFlashAttribute("error","Please enter a name.");return "redirect:/planner";}
        items.save(new PlannerItem(type,title.trim(),detail,s,e,auth.getName()));flash.addFlashAttribute("message","Saved successfully.");return "redirect:"+(type.equals("Outage")?"/ledger":type.equals("Device")?"/devices":"/planner");
    }
    @PostMapping("/items/{id}/delete") String delete(@PathVariable Long id,Authentication auth){items.findById(id).filter(i->i.owner.equals(auth.getName())).ifPresent(items::delete);return "redirect:/planner";}
    @PostMapping("/outage/{state}") String outage(@PathVariable String state,Authentication auth,RedirectAttributes flash){if(!state.equals("off")&&!state.equals("on"))return "redirect:/ledger";items.save(new PlannerItem("Outage",state.equals("off")?"Power OFF":"Power ON","Personal observation",LocalDateTime.now(),null,auth.getName()));flash.addFlashAttribute("message",state.equals("off")?"Power-off time recorded.":"Power-on time recorded.");return "redirect:/ledger";}
    @GetMapping("/admin") String admin(Model model){model.addAttribute("users",users.findAll());model.addAttribute("items",items.findByTypeOrderByStartsAtAsc("Schedule"));return "admin";}
    @PostMapping("/admin/schedules") String schedule(@RequestParam String title,@RequestParam(required=false) String detail,@RequestParam String startsAt,@RequestParam String endsAt){items.save(new PlannerItem("Schedule",title,detail,parse(startsAt),parse(endsAt),"PUBLIC"));return "redirect:/admin";}
    private LocalDateTime parse(String value){try{return value==null||value.isBlank()?null:LocalDateTime.parse(value);}catch(Exception e){return null;}}
}
