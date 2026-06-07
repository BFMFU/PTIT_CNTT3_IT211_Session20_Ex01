package app.product.ex01.config;

import app.product.ex01.entity.Employee;
import app.product.ex01.entity.Role;
import app.product.ex01.repository.EmployeeRepository;
import app.product.ex01.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) throws Exception {
		// Check if data already exists
		if (employeeRepository.count() > 0) {
			return;
		}

		// Create roles
		Role adminRole = Role.builder()
				.name("ADMIN")
				.build();

		Role userRole = Role.builder()
				.name("USER")
				.build();

		Role managerRole = Role.builder()
				.name("MANAGER")
				.build();

		roleRepository.saveAll(Arrays.asList(adminRole, userRole, managerRole));

		// Create employees
		Employee admin = Employee.builder()
				.username("admin")
				.password(passwordEncoder.encode("admin123"))
				.enabled(true)
				.roles(Arrays.asList(adminRole))
				.build();

		Employee user = Employee.builder()
				.username("user")
				.password(passwordEncoder.encode("user123"))
				.enabled(true)
				.roles(Arrays.asList(userRole))
				.build();

		Employee manager = Employee.builder()
				.username("manager")
				.password(passwordEncoder.encode("manager123"))
				.enabled(true)
				.roles(Arrays.asList(managerRole, userRole))
				.build();

		employeeRepository.saveAll(Arrays.asList(admin, user, manager));
	}
}

