package app.product.ex01.controller;

import app.product.ex01.dto.AuthResponse;
import app.product.ex01.dto.LoginRequest;
import app.product.ex01.dto.RefreshRequest;
import app.product.ex01.security.JwtService;
import app.product.ex01.security.LoginService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired
	private LoginService loginService;

	@Autowired
	private JwtService jwtService;

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		AuthResponse response = loginService.login(request);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
		AuthResponse response = loginService.refresh(request.getRefreshToken());
		return ResponseEntity.ok(response);
	}

	@PostMapping("/logout")
	public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.badRequest().body("Invalid authorization header");
		}

		String token = authHeader.substring(7);
		loginService.logout(token);
		return ResponseEntity.ok("Logged out successfully");
	}
}

