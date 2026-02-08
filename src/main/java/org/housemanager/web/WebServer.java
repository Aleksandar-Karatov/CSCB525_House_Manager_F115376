package org.housemanager.web;

import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.housemanager.dto.*;
import org.housemanager.service.*;
import org.housemanager.util.JPAUtil;
import org.housemanager.web.config.ThymeleafConfig;

import java.util.HashMap;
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
        BuildingService buildingService = new BuildingService();
        ApartmentService apartmentService = new ApartmentService();
        PaymentService paymentService = new PaymentService();

        app.get("/", ctx -> {
            ctx.render("index.html", Map.of(
                "companies", companyService.findAll(),
                "initialChartData", companyService.getCompanyRevenueAsJson(0, 12)
            ));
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
            companyService.save(new CompanyDTO(ctx.formParam("companyName")));
            ctx.redirect("/");
        });
        
        app.get("/logout", ctx -> {
            ctx.sessionAttribute("companyId", null);
            ctx.sessionAttribute("companyName", null);
            ctx.sessionAttribute("buildingId", null);
            ctx.redirect("/");
        });

        app.get("/dashboard", ctx -> {
            Integer companyId = ctx.sessionAttribute("companyId");
            if (companyId == null) {
                ctx.redirect("/");
                return;
            }
            Map<String, Object> model = new HashMap<>();
            model.put("employees", employeeService.findByCompanyId(companyId));
            model.put("buildings", buildingService.findByCompanyId(companyId));
            if (ctx.queryParam("error") != null) {
                model.put("error", ctx.queryParam("error"));
            }
            ctx.render("company-dashboard.html", model);
        });

        app.before("/employees*", ctx -> {
            if (ctx.sessionAttribute("companyId") == null) ctx.redirect("/");
        });
        app.get("/employees/new", ctx -> ctx.render("employee-form.html", Map.of("employee", new EmployeeDTO())));
        app.get("/employees/edit/{id}", ctx -> {
            EmployeeDTO employee = employeeService.findById(Integer.parseInt(ctx.pathParam("id")));
            ctx.render("employee-form.html", Map.of("employee", employee));
        });
        app.post("/employees", ctx -> {
            EmployeeDTO dto = new EmployeeDTO();
            dto.setName(ctx.formParam("name"));
            dto.setCompanyId(ctx.sessionAttribute("companyId"));
            String id = ctx.formParam("id");
            if (id == null || id.isEmpty() || "0".equals(id)) employeeService.save(dto);
            else {
                dto.setId(Integer.parseInt(id));
                employeeService.update(dto);
            }
            ctx.redirect("/dashboard");
        });
        app.get("/employees/delete/{id}", ctx -> {
            employeeService.delete(Integer.parseInt(ctx.pathParam("id")));
            ctx.redirect("/dashboard");
        });

        app.before("/buildings*", ctx -> {
            if (ctx.sessionAttribute("companyId") == null) ctx.redirect("/");
        });
        app.get("/buildings/new", ctx -> {
            ctx.render("building-form.html", Map.of(
                "building", new BuildingDTO(),
                "employees", employeeService.findByCompanyId(ctx.sessionAttribute("companyId"))
            ));
        });
        app.get("/buildings/edit/{id}", ctx -> {
            BuildingDTO building = buildingService.findById(Integer.parseInt(ctx.pathParam("id")));
            ctx.render("building-form.html", Map.of(
                "building", building,
                "employees", employeeService.findByCompanyId(ctx.sessionAttribute("companyId"))
            ));
        });
        app.post("/buildings", ctx -> {
            BuildingDTO dto = new BuildingDTO();
            dto.setAddress(ctx.formParam("address"));
            dto.setFloors(Integer.parseInt(ctx.formParam("floors")));
            dto.setTotalApartments(Integer.parseInt(ctx.formParam("totalApartments")));
            dto.setBuiltUpArea(Double.parseDouble(ctx.formParam("builtUpArea")));
            dto.setCommonPartsArea(Double.parseDouble(ctx.formParam("commonPartsArea")));
            dto.setFeePerSqm(Double.parseDouble(ctx.formParam("feePerSqm")));
            dto.setFeePerResidentWithElevator(Double.parseDouble(ctx.formParam("feePerResidentWithElevator")));
            dto.setFeePerPet(Double.parseDouble(ctx.formParam("feePerPet")));
            dto.setEmployeeId(Integer.parseInt(ctx.formParam("employeeId")));
            String id = ctx.formParam("id");
            if (id == null || id.isEmpty() || "0".equals(id)) buildingService.save(dto, ctx.sessionAttribute("companyId"));
            else {
                dto.setId(Integer.parseInt(id));
                buildingService.update(dto);
            }
            ctx.redirect("/dashboard");
        });
        app.get("/buildings/delete/{id}", ctx -> {
            try {
                buildingService.delete(Integer.parseInt(ctx.pathParam("id")));
                ctx.redirect("/dashboard");
            } catch (IllegalStateException e) {
                ctx.redirect("/dashboard?error=" + e.getMessage());
            }
        });

        app.before("/apartments*", ctx -> {
            String buildingIdParam = ctx.queryParam("buildingId");
            if (buildingIdParam != null) {
                ctx.sessionAttribute("buildingId", Integer.parseInt(buildingIdParam));
            }
            if (ctx.sessionAttribute("buildingId") == null) {
                ctx.redirect("/dashboard");
            }
        });
        app.get("/apartments", ctx -> {
            int buildingId = ctx.sessionAttribute("buildingId");
            BuildingDTO building = buildingService.findById(buildingId);
            Map<String, Object> model = new HashMap<>();
            model.put("apartments", apartmentService.findByBuildingId(buildingId));
            model.put("buildingId", buildingId);
            model.put("buildingAddress", building.getAddress());
            if (ctx.queryParam("error") != null) {
                model.put("error", ctx.queryParam("error"));
            }
            ctx.render("apartment-list.html", model);
        });
        app.get("/apartments/new", ctx -> {
            ctx.render("apartment-form.html", Map.of(
                "apartment", new ApartmentDTO(),
                "buildingId", ctx.sessionAttribute("buildingId")
            ));
        });
        app.get("/apartments/edit/{id}", ctx -> {
            ApartmentDTO apartment = apartmentService.findById(Integer.parseInt(ctx.pathParam("id")));
            ctx.render("apartment-form.html", Map.of(
                "apartment", apartment,
                "buildingId", ctx.sessionAttribute("buildingId")
            ));
        });
        app.post("/apartments", ctx -> {
            ApartmentDTO dto = new ApartmentDTO();
            dto.setNumber(ctx.formParam("number"));
            dto.setOwnerName(ctx.formParam("ownerName"));
            dto.setArea(Double.parseDouble(ctx.formParam("area")));
            dto.setHasPet(ctx.formParam("hasPet") != null);
            dto.setNumberOfResidents(Integer.parseInt(ctx.formParam("numberOfResidents")));
            dto.setElevatorUsersCount(Integer.parseInt(ctx.formParam("elevatorUsersCount")));
            dto.setBuildingId(ctx.sessionAttribute("buildingId"));
            String id = ctx.formParam("id");
            
            try {
                if (id == null || id.isEmpty() || "0".equals(id)) apartmentService.save(dto);
                else {
                    dto.setId(Integer.parseInt(id));
                    apartmentService.update(dto);
                }
                ctx.redirect("/apartments");
            } catch (IllegalArgumentException | IllegalStateException e) {
                ctx.render("apartment-form.html", Map.of(
                    "apartment", dto,
                    "buildingId", dto.getBuildingId(),
                    "error", e.getMessage()
                ));
            }
        });
        app.get("/apartments/delete/{id}", ctx -> {
            try {
                apartmentService.delete(Integer.parseInt(ctx.pathParam("id")));
                ctx.redirect("/apartments");
            } catch (IllegalStateException e) {
                ctx.redirect("/apartments?error=" + e.getMessage());
            }
        });

        app.post("/payments/make", ctx -> {
            int apartmentId = Integer.parseInt(ctx.formParam("apartmentId"));
            paymentService.makePaymentForApartment(apartmentId);
            ctx.redirect("/apartments");
        });

        app.get("/api/revenue", ctx -> {
            String monthsStr = ctx.queryParam("months");
            String companyIdStr = ctx.queryParam("companyId");
            int months = (monthsStr == null) ? 12 : Integer.parseInt(monthsStr);
            int companyId = (companyIdStr == null) ? 0 : Integer.parseInt(companyIdStr);
            ctx.contentType("application/json").result(companyService.getCompanyRevenueAsJson(companyId, months));
        });
    }
}
