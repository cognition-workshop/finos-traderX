package finos.traderx.accountservice.model;

import java.io.Serial;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ACCOUNTS")
@Schema(description = "Trading account entity representing a customer's trading account")
public class Account implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

		@Id
		@Column(name = "ID")
		@GeneratedValue(strategy = GenerationType.SEQUENCE, generator="account_generator")
		@SequenceGenerator(name = "account_generator", sequenceName = "ACCOUNTS_SEQ", allocationSize = 1)
		@Schema(description = "Unique identifier for the account", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
		private int id;

		@Column(length = 50, name = "DisplayName")
		@NotBlank(message = "Display name is required")
		@Size(min = 1, max = 50, message = "Display name must be between 1 and 50 characters")
		@Schema(description = "Human-readable display name for the account", example = "John's Trading Account", requiredMode = Schema.RequiredMode.REQUIRED)
		private String displayName;

		public int getId() {
			return this.id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public String getDisplayName() {
			return this.displayName;
		}

		public void setDisplayName(String displayName) {
			this.displayName = displayName;
		}
}
