package vn.iotstar.Controllers.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;
import vn.iotstar.Entities.Category;
import vn.iotstar.Services.CategoryService;
import vn.iotstar.models.CategoryModel;

import vn.iotstar.Utils.*;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

	@Autowired
	CategoryService categoryService;

	@RequestMapping("")
	//Phân trang	
	public String all(Model model,
	                  @RequestParam(defaultValue = "0") int page,
	                  @RequestParam(defaultValue = "10") int size,
	                  @RequestParam(required = false) String name) {

	    Page<Category> categoryPage;

	    if (name != null && !name.isEmpty()) {
	        categoryPage = categoryService.findByNameContaining(name, PageRequest.of(page, size));
	        model.addAttribute("name", name);
	    } else {
	        categoryPage = categoryService.findAll(PageRequest.of(page, size));
	    }

	    model.addAttribute("categoryPage", categoryPage);

	    // Tạo danh sách số trang để hiển thị
	    int totalPages = categoryPage.getTotalPages();
	    if (totalPages > 0) {
	        List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages).boxed().toList();
	        model.addAttribute("pageNumbers", pageNumbers);
	    }

	    return "admin/category/list";
	}


	@GetMapping("/add")
	public String add(Model model) {
		CategoryModel category = new CategoryModel();
		category.setIsEdit(false);
		model.addAttribute("category",category);
		return "admin/category/add";
	}
	//Không phân trang
//	public String all(Model model) {
//		List<Category> list = categoryService.findAll();
//		model.addAttribute("categoryPage", list);
//		return "admin/category/list";
//	}

	@PostMapping("/save")
	public ModelAndView saveOrUpdate(ModelMap model,
	        @Valid @ModelAttribute("category") CategoryModel cateModel,
	        BindingResult result) {

	    if (result.hasErrors()) {
	        return new ModelAndView("admin/category/add");
	    }

	    Category entity = new Category();
	    BeanUtils.copyProperties(cateModel, entity);

	    MultipartFile file = cateModel.getImages();
	    String uploadDir = Constant.UPLOAD_DIR;

	    try {
	        if (file != null && !file.isEmpty()) {
	            // lưu file mới
	            String filename = file.getOriginalFilename();
	            Path path = Paths.get(uploadDir + filename);
	            Files.createDirectories(path.getParent());
	            file.transferTo(path.toFile());

	            entity.setImages(filename);
	        } else if (cateModel.getIsEdit()) {
	            // nếu edit nhưng không chọn file mới -> giữ file cũ
	            entity.setImages(cateModel.getOldImage());
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	        model.addAttribute("message", "Lỗi upload file!");
	        return new ModelAndView("admin/category/add");
	    }

	    categoryService.save(entity);

	    String message = cateModel.getIsEdit() ? "Category is Edited!!!" : "Category is saved!!!";
	    model.addAttribute("message", message);

	    return new ModelAndView("forward:/admin/categories", model);
	}



	@GetMapping("/delete/{id}")
	public ModelAndView delete(ModelMap model, @PathVariable("id") long categoryId) {
		categoryService.deleteById(categoryId);
		model.addAttribute("message", "Category is deleted");
		return new ModelAndView("forward:/admin/categories", model);
	}

	@GetMapping("/edit/{id}")
	public ModelAndView edit(ModelMap model, @PathVariable("id") long categoryId) {
	    Optional<Category> optCategory = categoryService.findById(categoryId);
	    if (optCategory.isPresent()) {
	        Category entity = optCategory.get();
	        CategoryModel cateModel = new CategoryModel();

	        // copy dữ liệu từ entity sang model
	        BeanUtils.copyProperties(entity, cateModel);

	        cateModel.setIsEdit(true); // đánh dấu đang edit
	        cateModel.setOldImage(entity.getImages()); // lưu tên ảnh cũ để hiển thị

	        model.addAttribute("category", cateModel);
	        return new ModelAndView("admin/category/add", model);
	    }
	    model.addAttribute("message", "Category is not existed!!!");
	    return new ModelAndView("forward:/admin/categories", model);
	}


	@RequestMapping("/searchpaginated")

	public String search(ModelMap model,

			@RequestParam(name = "name", required = false) String name,

			@RequestParam("page") Optional<Integer> page,

			@RequestParam("size") Optional<Integer> size) {

		int count = (int) categoryService.count();

		int currentPage = page.orElse(1);

		int pageSize = size.orElse(3);

		Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("name"));

		Page<Category> resultPage = null;

		if (StringUtils.hasText(name)) {

			resultPage = categoryService.findByNameContaining(name, pageable);

			model.addAttribute("name", name);

		} else {

			resultPage = categoryService.findAll(pageable);

		}

		int totalPages = resultPage.getTotalPages();

		if (totalPages > 0) {

			int start = Math.max(1, currentPage - 2);

			int end = Math.min(currentPage + 2, totalPages);

			if (totalPages > count) {

				if (end == totalPages)
					start = end - count;

				else if (start == 1)
					end = start + count;

			}

			List<Integer> pageNumbers = IntStream.rangeClosed(start, end)

					.boxed()

					.collect(Collectors.toList());

			model.addAttribute("pageNumbers", pageNumbers);

		}

		model.addAttribute("categoryPage", resultPage);

		return "admin/category/list";

	}
}
