package in.sarthak.models;

import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
public class Task {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(min = 1, max = 200)
	@Column(nullable = false, length = 200)
	private String title;

	@Size(max = 2000)
	@Column(length = 2000)
	private String description;

	private boolean completed;

	@ManyToOne(optional = false)
	@JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
	@JsonIgnore
	private AppUser owner;

	   
	   public String getTitle() {
		   return title;
	   }
	   public void setTitle(String title) {
		   this.title = title;
	   }
	   
	   public String getDescription() { return description; }
	   public void setDescription(String description) { this.description = description; }

	   public Long getId() {
		   return id;
	   }
	   
	   public void setId(Long id) {
		   this.id = id;
	   }
	   
	   public boolean isCompleted() {
		   return completed;
	   }
	   
	   public void setCompleted(boolean completed) {
		   this.completed = completed;
	   }	

	   public AppUser getOwner() {
		   return owner;
	   }

	   public void setOwner(AppUser owner) {
		   this.owner = owner;
	   }
}
