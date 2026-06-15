package com.flowtrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
        Dotenv dotenv = Dotenv.configure()
                .directory("./")
                .ignoreIfMissing()
                .load();

        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });

        SpringApplication.run(BackendApplication.class, args);
    }

    @org.springframework.context.annotation.Bean
    public org.springframework.boot.CommandLineRunner uatColumnMigration(
            com.flowtrack.repository.ProjectRepository projectRepo,
            com.flowtrack.repository.BoardColumnRepository colRepo) {
        return args -> {
            for (com.flowtrack.model.Project p : projectRepo.findAll()) {
                java.util.List<com.flowtrack.model.BoardColumn> cols = colRepo
                        .findByProjectIdOrderByOrderIndexAsc(p.getId());
                System.out.println("PROJECT " + p.getId() + " COLUMNS:");
                for (com.flowtrack.model.BoardColumn c : cols) {
                    System.out.println("- " + c.getName() + " (order=" + c.getOrderIndex() + ")");
                }
                boolean hasUat = cols.stream().anyMatch(c -> "UAT".equalsIgnoreCase(c.getName()));
                if (!hasUat && !cols.isEmpty()) {
                    int maxOrder = cols.stream().mapToInt(com.flowtrack.model.BoardColumn::getOrderIndex).max()
                            .orElse(0);
                    com.flowtrack.model.BoardColumn uat = new com.flowtrack.model.BoardColumn();
                    uat.setProject(p);
                    uat.setName("UAT");
                    uat.setOrderIndex(maxOrder + 1);
                    colRepo.save(uat);
                    System.out.println("ADDED UAT COLUMN FOR PROJECT " + p.getId());
                }
            }
        };
    }
}
