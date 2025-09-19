package vn.iotstar.Entities;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;


@Data
@AllArgsConstructor
@NoArgsConstructor


@Entity
@Table(name = "category")

public class Category implements Serializable {

	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "categoryid")
	private long id;
	
	@Column(name = "categoryname", columnDefinition = "nvarchar(50)")
	@NotEmpty(message = "Không được bỏ trống")
	private String name;
	
	@Column(name = "images", columnDefinition = "nvarchar(500)")
	private String  images;
	
	@Column(name = "Status")
	private int status;
	
}
