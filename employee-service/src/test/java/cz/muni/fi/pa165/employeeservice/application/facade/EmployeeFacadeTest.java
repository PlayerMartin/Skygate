package cz.muni.fi.pa165.employeeservice.application.facade;

import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeDetailDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeSummaryDto;
import cz.muni.fi.pa165.employeeservice.application.dto.EmployeeUserInputDto;
import cz.muni.fi.pa165.employeeservice.application.service.EmployeeService;
import cz.muni.fi.pa165.employeeservice.domain.model.Employee;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Language;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Qualification;
import cz.muni.fi.pa165.employeeservice.domain.model.enums.Status;
import cz.muni.fi.pa165.shared.enums.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeFacadeTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeFacade employeeFacade;

    private Employee defaultEmployee;

    @BeforeEach
    void setUp() {
        defaultEmployee = new Employee(1, "John", "Doe", Status.ACTIVE, Role.PILOT);
        defaultEmployee.addQualification(Qualification.SAFETY_TRAINING);
        defaultEmployee.addLanguage(Language.ENGLISH);
    }

    @Test
    void getAllEmployees_returnsSummaryDtos() {
        when(employeeService.getAll()).thenReturn(List.of(defaultEmployee));

        List<EmployeeSummaryDto> result = employeeFacade.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().firstName()).isEqualTo("John");
    }

    @Test
    void getEmployeeById_existingId_returnsDetailDto() {
        when(employeeService.getById(1)).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.getEmployeeById(1);

        assertThat(result.firstName()).isEqualTo("John");
        assertThat(result.qualifications()).containsExactly(Qualification.SAFETY_TRAINING);
    }

    @Test
    void createEmployee_validInput_returnsDetailDto() {
        EmployeeUserInputDto inputDto = new EmployeeUserInputDto(
                "John",
                "Doe",
                Role.PILOT,
                Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        when(employeeService.create(any(Employee.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.createEmployee(inputDto);

        assertThat(result.id()).isEqualTo(1);
        assertThat(result.firstName()).isEqualTo("John");
        verify(employeeService).create(any(Employee.class));
    }

    @Test
    void updateEmployee_validInput_returnsDetailDto() {
        EmployeeUserInputDto inputDto = new EmployeeUserInputDto(
                "John",
                "Doe",
                Role.PILOT,
                Status.ACTIVE,
                Set.of(Qualification.SAFETY_TRAINING),
                Set.of(Language.ENGLISH)
        );

        when(employeeService.update(eq(1), any(Employee.class))).thenReturn(defaultEmployee);

        EmployeeDetailDto result = employeeFacade.updateEmployee(1, inputDto);

        assertThat(result.firstName()).isEqualTo("John");
        verify(employeeService).update(eq(1), any(Employee.class));
    }

    @Test
    void deleteEmployee_existingId_delegatesToService() {
        employeeFacade.deleteEmployee(1);

        verify(employeeService).delete(1);
    }
}