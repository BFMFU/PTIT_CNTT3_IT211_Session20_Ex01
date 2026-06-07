package app.product.ex01.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

	@GetMapping("/public")
	public String publicEndpoint() {
		return "This is a public endpoint";
	}

	@GetMapping("/protected")
	@PreAuthorize("hasRole('USER')")
	public String protectedEndpoint() {
		return "This is a protected endpoint for USER role";
	}

	@GetMapping("/admin")
	@PreAuthorize("hasRole('ADMIN')")
	public String adminEndpoint() {
		return "This is a protected endpoint for ADMIN role";
	}
}

