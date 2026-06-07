package app.product.ex01.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Token {
	@Id
	@GeneratedValue
	private Long id;
	@Column(length = 1000)
	private String tokenValue;

	@Enumerated(EnumType.STRING)
	private TokenType tokenType;
	private Boolean revoked;
	private Boolean expired;
	@ManyToOne
	@JoinColumn(name = "employee_id")
	private Employee employee;
}
