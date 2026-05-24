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

            Employee employee3 = new Employee("Lucia", "Kovacova", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
            employee3.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee3.addQualification(Qualification.EMERGENCY_EVACUATION_TRAINING);
            employee3.addLanguage(Language.ENGLISH);
            employee3.addLanguage(Language.GERMAN);

            Employee employee4 = new Employee("Martin", "Hruby", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
            employee4.addQualification(Qualification.DANGEROUS_GOODS_HANDLING);
            employee4.addQualification(Qualification.PASSENGER_SERVICE_TRAINING);
            employee4.addLanguage(Language.ENGLISH);
            employee4.addLanguage(Language.CZECH);

            Employee employee5 = new Employee("Jana", "Novakova", Status.ACTIVE, Role.PILOT);
            employee5.addQualification(Qualification.SAFETY_TRAINING);
            employee5.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee5.addLanguage(Language.ENGLISH);
            employee5.addLanguage(Language.CZECH);

            Employee employee6 = new Employee("Tomas", "Kral", Status.ACTIVE, Role.PILOT);
            employee6.addQualification(Qualification.SAFETY_TRAINING);
            employee6.addQualification(Qualification.CPR_CERTIFICATION);
            employee6.addLanguage(Language.ENGLISH);
            employee6.addLanguage(Language.GERMAN);

            Employee employee7 = new Employee("Eva", "Horakova", Status.ACTIVE, Role.PILOT);
            employee7.addQualification(Qualification.SAFETY_TRAINING);
            employee7.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee7.addLanguage(Language.ENGLISH);
            employee7.addLanguage(Language.CZECH);

            Employee employee8 = new Employee("Jakub", "Marek", Status.ACTIVE, Role.PILOT);
            employee8.addQualification(Qualification.SAFETY_TRAINING);
            employee8.addQualification(Qualification.CPR_CERTIFICATION);
            employee8.addLanguage(Language.ENGLISH);
            employee8.addLanguage(Language.SLOVAK);

            Employee employee9 = new Employee("Anna", "Dvorakova", Status.ACTIVE, Role.PILOT);
            employee9.addQualification(Qualification.SAFETY_TRAINING);
            employee9.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee9.addLanguage(Language.ENGLISH);
            employee9.addLanguage(Language.GERMAN);

            Employee employee10 = new Employee("Filip", "Pospisil", Status.ACTIVE, Role.PILOT);
            employee10.addQualification(Qualification.SAFETY_TRAINING);
            employee10.addQualification(Qualification.CPR_CERTIFICATION);
            employee10.addLanguage(Language.ENGLISH);
            employee10.addLanguage(Language.CZECH);

            Employee employee11 = new Employee("Katerina", "Zemanova", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
            employee11.addQualification(Qualification.FIRST_AID_CERTIFICATION);
            employee11.addQualification(Qualification.PASSENGER_SERVICE_TRAINING);
            employee11.addLanguage(Language.ENGLISH);
            employee11.addLanguage(Language.CZECH);

            Employee employee12 = new Employee("David", "Jelinek", Status.ACTIVE, Role.FLIGHT_ATTENDANT);
            employee12.addQualification(Qualification.EMERGENCY_EVACUATION_TRAINING);
            employee12.addQualification(Qualification.DANGEROUS_GOODS_HANDLING);
            employee12.addLanguage(Language.ENGLISH);
            employee12.addLanguage(Language.GERMAN);

            List<Employee> saved = employeeJpaRepository.saveAll(List.of(
                    employee1, employee2, employee3, employee4,
                    employee5, employee6, employee7, employee8,
                    employee9, employee10, employee11, employee12));

            saved.forEach(
                    employee -> eventPublisher.publishEmployeeCreated(EmployeeEventMapper.toCreatedEvent(employee)));
            log.info("Published {} EmployeeCreated events for seed data", saved.size());
        };
    }
}
