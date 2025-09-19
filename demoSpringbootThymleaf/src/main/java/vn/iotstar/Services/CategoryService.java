package vn.iotstar.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import vn.iotstar.Entities.Category;

public interface CategoryService {

	void deleteById(Long id);

	long count();

	Optional<Category> findById(Long id);

	List<Category> findAll();

	Page<Category> findAll(org.springframework.data.domain.Pageable pageable);

	<S extends Category> S save(S entity);

	List<Category> findAll(Sort sort);

	Page<Category> findByNameContaining(String keyword, Pageable pageable);

	Optional<Category> findByName(String name);

}
