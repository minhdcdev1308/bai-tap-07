package vn.iotstar.models;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	@Id
	private long id;
	
	@NotEmpty
	private String name;
	
	private MultipartFile images;
	private int status;
	
	private Boolean isEdit = false;
	
	private String oldImage; // tên file cũ

}
