package dev.queryable.tutorial.app.service.rs;

import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import dev.queryable.tutorial.developer.model.Developer;
import dev.queryable.tutorial.project.model.Project;
import dev.queryable.tutorial.team.model.Team;

/**
 * Application REST resource that reads entities defined in the
 * {@code team}, {@code developer} and {@code project} modules.
 */
@Path("/api/app")
@Produces(MediaType.APPLICATION_JSON)
public class AppResource {

    @GET
    public AppSummary summary() {
        List<Team> teams = Team.list("order by name");
        List<Developer> developers = Developer.list("active = true order by surname");
        List<Project> projects = Project.list("order by name");
        return new AppSummary(teams.size(), developers.size(), projects.size(), teams, developers, projects);
    }

    @GET
    @Path("/teams/{uuid}")
    public TeamOverview teamOverview(@PathParam("uuid") String uuid) {
        Team team = Team.findById(uuid);
        if (team == null) {
            throw new NotFoundException();
        }
        List<Developer> developers = Developer.list("team_uuid = ?1 and active = true order by surname", uuid);
        List<String> developerIds = developers.stream().map(developer -> developer.uuid).toList();
        List<Project> projects = Project.<Project>list("order by name").stream()
                .filter(project -> project.developers_uuid.stream().anyMatch(developerIds::contains))
                .toList();
        return new TeamOverview(team, developers, projects);
    }

    public record AppSummary(
            long teamCount,
            long developerCount,
            long projectCount,
            List<Team> teams,
            List<Developer> developers,
            List<Project> projects) {
    }

    public record TeamOverview(Team team, List<Developer> developers, List<Project> projects) {
    }
}
