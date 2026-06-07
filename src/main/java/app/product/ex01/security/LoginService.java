package app.product.ex01.security;

import app.product.ex01.dto.AuthResponse;
import app.product.ex01.dto.LoginRequest;
import app.product.ex01.entity.Employee;
import app.product.ex01.entity.Token;
import app.product.ex01.entity.TokenType;
import app.product.ex01.repository.EmployeeRepository;
import app.product.ex01.repository.TokenRepository;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class LoginService {
	private final AuthenticationManager authenticationManager;
	private final EmployeeRepository employeeRepository;
	private final TokenRepository tokenRepository;
	private final JwtService jwtService;
	public LoginService(AuthenticationManager authenticationManager, EmployeeRepository employeeRepository, TokenRepository tokenRepository, JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.employeeRepository = employeeRepository;
		this.tokenRepository = tokenRepository;
		this.jwtService = jwtService;
	}

	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						request.getUsername(),
						request.getPassword()
				)
		);

		Employee employee = employeeRepository.findByUsername(
				request.getUsername()
		).orElseThrow(() -> new RuntimeException("User not found"));

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		assert userDetails != null;
		List<String> roles = userDetails.getAuthorities().stream()
				.map(auth -> Objects.requireNonNull(auth.getAuthority()).replace("ROLE_", ""))
				.collect(Collectors.toList());

		// Generate tokens
		String accessToken = jwtService.generateAccessToken(userDetails, roles);
		String refreshToken = jwtService.generateRefreshToken(userDetails);

		// Save tokens to database
		saveToken(accessToken, TokenType.ACCESS, employee);
		saveToken(refreshToken, TokenType.REFRESH, employee);

		return AuthResponse.builder()
				.accessToken(accessToken)
				.refreshToken(refreshToken)
				.tokenType("Bearer")
				.expiresIn(jwtService.getAccessTokenExpiration() / 1000)
				.build();
	}

	private void saveToken(String tokenValue, TokenType tokenType, Employee employee) {
		Token token = Token.builder()
				.tokenValue(tokenValue)
				.tokenType(tokenType)
				.employee(employee)
				.revoked(false)
				.expired(false)
				.build();
		tokenRepository.save(token);
	}

	public AuthResponse refresh(String refreshToken) {
		if (!jwtService.isTokenValid(refreshToken) || jwtService.isTokenExpired(refreshToken)) {
			throw new RuntimeException("Invalid or expired refresh token");
		}

		Token savedToken = tokenRepository.findByTokenValue(refreshToken)
				.orElseThrow(() -> new RuntimeException("Refresh token not found"));

		if (savedToken.getRevoked() || savedToken.getExpired()) {
			throw new RuntimeException("Refresh token has been revoked or expired");
		}

		String username = jwtService.extractUsername(refreshToken);
		UserDetails userDetails = new org.springframework.security.core.userdetails.User(
				username, "", savedToken.getEmployee().getRoles().stream()
				.map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role.getName()))
				.collect(Collectors.toList())
		);

		// Extract roles using Stream API
		List<String> roles = userDetails.getAuthorities().stream()
				.map(auth -> Objects.requireNonNull(auth.getAuthority()).replace("ROLE_", ""))
				.collect(Collectors.toList());

		String newAccessToken = jwtService.generateAccessToken(userDetails, roles);
		saveToken(newAccessToken, TokenType.ACCESS, savedToken.getEmployee());

		return AuthResponse.builder()
				.accessToken(newAccessToken)
				.refreshToken(refreshToken)
				.tokenType("Bearer")
				.expiresIn(jwtService.getAccessTokenExpiration() / 1000)
				.build();
	}

	public void logout(String token) {
		Token savedToken = tokenRepository.findByTokenValue(token)
				.orElseThrow(() -> new RuntimeException("Token not found"));

		Employee employee = savedToken.getEmployee();

		List<Token> validTokens = tokenRepository
				.findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(employee.getId());

		validTokens
				.forEach(t -> {
					t.setRevoked(true);
					t.setExpired(true);
				});

		tokenRepository.saveAll(validTokens);

		SecurityContextHolder.clearContext();
	}
}
