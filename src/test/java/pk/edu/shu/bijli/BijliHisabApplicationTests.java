package pk.edu.shu.bijli;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:bijli-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class BijliHisabApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired PlannerRepository items;

    @Test void applicationStarts() {}

    @Test void loginFormIncludesCsrfToken() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test void unauthenticatedDashboardRedirectsToLogin() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern("**/login"));
    }

    @Test void normalUserCannotOpenAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("regular-user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test void adminCanOpenAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("test-admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test void userCannotCreateScheduleThroughItemsEndpoint() throws Exception {
        long before = items.findByTypeOrderByStartsAtAsc("Schedule").size();
        mvc.perform(post("/items").with(user("schedule-test-user").roles("USER")).with(csrf())
                        .param("type", "Schedule").param("title", "Rejected schedule"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/planner"))
                .andExpect(flash().attribute("error", "Only activities and devices can be added here."));
        org.junit.jupiter.api.Assertions.assertEquals(before, items.findByTypeOrderByStartsAtAsc("Schedule").size());
    }

    @Test void plannerShowsOnlyActivitiesForCurrentUser() throws Exception {
        String owner = "planner-test-" + UUID.randomUUID();
        items.save(new PlannerItem("Activity", "Only activity marker", "Study", null, null, owner));
        items.save(new PlannerItem("Device", "Hidden device marker", "Laptop", null, null, owner));
        items.save(new PlannerItem("Outage", "Hidden outage marker", "Personal observation", LocalDateTime.now(), null, owner));

        mvc.perform(get("/planner").with(user(owner).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Only activity marker")))
                .andExpect(content().string(not(containsString("Hidden device marker"))))
                .andExpect(content().string(not(containsString("Hidden outage marker"))))
                .andExpect(content().string(containsString(owner)))
                .andExpect(content().string(not(containsString("href=\"/admin\""))));
    }

    @Test void registeringDuplicateUsernameShowsError() throws Exception {
        String username = "register-test-" + UUID.randomUUID();
        mvc.perform(post("/register").with(csrf())
                        .param("username", username).param("password", "ValidPassword21!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        var result = mvc.perform(post("/register").with(csrf())
                        .param("username", username).param("password", "ValidPassword21!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andExpect(flash().attribute("error", "That username is already registered."))
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(get("/register").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("That username is already registered.")));
    }

    @Test void adminCanDeleteSchedulesButNotOtherPlannerItems() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        PlannerItem schedule = items.save(new PlannerItem("Schedule", "Removable schedule", "Demo",
                now.plusHours(1), now.plusHours(2), "PUBLIC"));
        PlannerItem activity = items.save(new PlannerItem("Activity", "Protected activity", "Study",
                now, now.plusHours(1), "delete-test-user"));

        mvc.perform(post("/admin/schedules/" + activity.id + "/delete")
                        .with(user("test-admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        org.junit.jupiter.api.Assertions.assertTrue(items.existsById(activity.id));

        mvc.perform(post("/admin/schedules/" + schedule.id + "/delete")
                        .with(user("test-admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andExpect(flash().attribute("message", "Schedule deleted."));
        org.junit.jupiter.api.Assertions.assertFalse(items.existsById(schedule.id));
    }

    @Test void schedulesPageHidesEndedSchedules() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        items.save(new PlannerItem("Schedule", "Future schedule marker", "Demo",
                now.plusHours(1), now.plusHours(2), "PUBLIC"));
        items.save(new PlannerItem("Schedule", "Ended schedule marker", "Demo",
                now.minusHours(3), now.minusHours(1), "PUBLIC"));

        mvc.perform(get("/schedules").with(user("schedule-viewer").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Future schedule marker")))
                .andExpect(content().string(not(containsString("Ended schedule marker"))));
    }

    @Test void dashboardShowsNextScheduleAndCountsOnlyActivitiesAndDevices() throws Exception {
        String owner = "dashboard-test-" + UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        items.save(new PlannerItem("Activity", "Dashboard activity marker", "Study", now, null, owner));
        items.save(new PlannerItem("Device", "Dashboard device marker", "Laptop", null, null, owner));
        items.save(new PlannerItem("Outage", "Dashboard outage marker", "Personal observation", now, null, owner));
        items.save(new PlannerItem("Schedule", "Soon sample schedule marker", "Demo",
                now.plusHours(1), now.plusHours(2), "PUBLIC"));
        items.save(new PlannerItem("Schedule", "Later sample schedule marker", "Demo",
                now.plusHours(3), now.plusHours(4), "PUBLIC"));

        mvc.perform(get("/dashboard").with(user(owner).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Soon sample schedule marker")))
                .andExpect(content().string(not(containsString("Later sample schedule marker"))))
                .andExpect(content().string(containsString(">2</strong>")))
                .andExpect(content().string(not(containsString("Dashboard outage marker"))));
    }
}
