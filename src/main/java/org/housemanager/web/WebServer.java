package org.housemanager.web;

import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.housemanager.dto.CompanyDTO;
import org.housemanager.dto.EmployeeDTO;
import org.housemanager.service.CompanyService;
import org.housemanager.service.EmployeeService;
import org.housemanager.util.JPAUtil;
import org.housemanager.web.config.ThymeleafConfig;

import java.util.Map;

public class WebServer {

    private final Javalin app;

    public WebServer() {
        this.app = Javalin.create(config -> {
            config.fileRenderer(new JavalinThymeleaf(ThymeleafConfig.createTemplateEngine()));
            config.http.defaultContentType = "text/html";
        });

        defineRoutes();
    }

    public void start(int port) {
        JPAUtil.getEntityManagerFactory();
        this.app.start(port);
        System.out.println("Server started on port " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::shutdown));
    }

    private void defineRoutes() {
        CompanyService companyService = new CompanyService();
        EmployeeService employeeService = new EmployeeService();

        app.get("/", ctx -> {
            ctx.render("index.html", Map.of("companies", companyService.findAll()));
        });

        app.post("/select-company", ctx -> {
            int companyId = Integer.parseInt(ctx.formParam("companyId"));
            CompanyDTO company = companyService.findById(companyId);
            if (company != null) {
                ctx.sessionAttribute("companyId", company.getId());
                ctx.sessionAttribute("companyName", company.getName());
            }
            ctx.redirect("/dashboard");
        });

        app.post("/create-company", ctx -> {
            String companyName = ctx.formParam("companyName");
            if (companyName != null && !companyName.trim().isEmpty()) {
                CompanyDTO newCompany = new CompanyDTO();
                newCompany.setName(companyName);
                companyService.save(newCompany);
            }
            ctx.redirect("/");
        });
        
        app.get("/logout", ctx -> {
            ctx.sessionAttribute("companyId", null);
            ctx.sessionAttribute("companyName", null);
            ctx.redirect("/");
        });

        app.get("/dashboard", ctx -> {
            Integer companyId = ctx.sessionAttribute("companyId");
            if (companyId == null) {
                ctx.redirect("/");
                return;
            }
            ctx.render("company-dashboard.html", Map.of(
                "employees", employeeService.findByCompanyId(companyId)
            ));
        });

        app.before("/employees*", ctx -> {
            if (ctx.sessionAttribute("companyId") == null) {
                ctx.redirect("/");
            }
        });

        app.get("/employees", ctx -> {
            int companyId = ctx.sessionAttribute("companyId");
            ctx.render("employee-list.html", Map.of("employees", employeeService.findByCompanyId(companyId)));
        });

        app.get("/employees/new", ctx -> {
            ctx.render("employee-form.html", Map.of("employee", new EmployeeDTO()));
        });

        app.get("/employees/edit/{id}", ctx -> {
            EmployeeDTO employee = employeeService.findById(Integer.parseInt(ctx.pathParam("id")));
            ctx.render("employee-form.html", Map.of("employee", employee));
        });

        app.post("/employees", ctx -> {
            int companyId = ctx.sessionAttribute("companyId");
            EmployeeDTO employee = new EmployeeDTO();
            employee.setName(ctx.formParam("name"));
            employee.setCompanyId(companyId);
            
            String id = ctx.formParam("id");
            if (id == null || id.isEmpty() || "0".equals(id)) {
                employeeService.save(employee);
            } else {
                employee.setId(Integer.parseInt(id));
                employeeService.update(employee);
            }
            ctx.redirect("/dashboard");
        });

        app.get("/employees/delete/{id}", ctx -> {
            employeeService.delete(Integer.parseInt(ctx.pathParam("id")));
            ctx.redirect("/dashboard");
        });
    }
}
