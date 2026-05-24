package cz.muni.fi.pa165.employeeservice.infrastructure.persistence;

import cz.muni.fi.pa165.employeeservice.application.mapper.EmployeeEventMapper;
import cz.muni.fi.pa165.employeeservice.application.messaging.EmployeeEventPublisher;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class EmployeeDataInitializer {
    private static final Logger log = LoggerFactory.getLogger(EmployeeDataInitializer.class);

    @Bean
    ApplicationRunner employeeSeedDataLoader(
            EmployeeJpaRepository employeeJpaRepository,
            EmployeeEventPublisher eventPublisher,
            @Value("${app.seed.clear:false}") boolean clearDatabase) {
        return args -> {
            if (clearDatabase) {
                employeeJpaRepository.deleteAll();
            }

            if (employeeJpaRepository.count() > 0) {
                return;
            }

            Employee employee1 = new Employee("Charlie", "Kirk", Status.ACTIVE, Role.PILOT);
            employee1.addQualification(Qualification.SAFETY_TRAINING);
            employee1.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee1.addLanguage(Language.ENGLISH);
            employee1.addLanguage(Language.CZECH);

            Employee employee2 = new Employee("Peter", "Svoboda", Status.ACTIVE, Role.PILOT);
            employee2.addQualification(Qualification.SAFETY_TRAINING);
            employee2.addQualification(Qualification.CPR_CERTIFICATION);
            employee2.addLanguage(Language.ENGLISH);
            employee2.addLanguage(Language.SLOVAK);

            Employee employee3 = new Employee("Lucia", "Kovacova", Status.ON_LEAVE, Role.FLIGHT_ATTENDANT);
            employee3.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee3.addQualification(Qualification.EMERGENCY_EVACUATION_TRAINING);
            employee3.addLanguage(Language.ENGLISH);
            employee3.addLanguage(Language.GERMAN);

            Employee employee4 = new Employee("Martin", "Hruby", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
            employee4.addQualification(Qualification.DANGEROUS_GOODS_HANDLING);
            employee4.addQualification(Qualification.PASSENGER_SERVICE_TRAINING);
            employee4.addLanguage(Language.ENGLISH);
            employee4.addLanguage(Language.CZECH);

            List<Employee> saved = employeeJpaRepository.saveAll(List.of(employee1, employee2, employee3, employee4));

            saved.forEach(
                    employee -> eventPublisher.publishEmployeeCreated(EmployeeEventMapper.toCreatedEvent(employee)));
            log.info("Published {} EmployeeCreated events for seed data", saved.size());
        };
    }
}