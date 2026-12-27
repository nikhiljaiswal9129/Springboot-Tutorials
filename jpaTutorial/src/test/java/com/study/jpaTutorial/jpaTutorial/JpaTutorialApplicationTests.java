package com.study.jpaTutorial.jpaTutorial;

import com.study.jpaTutorial.jpaTutorial.entities.Product;
import com.study.jpaTutorial.jpaTutorial.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

@SpringBootTest
class JpaTutorialApplicationTests {

//	user can write as many as Unit test cases here

	@Autowired
	private ProductRepository productRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void getData() {
		List<Product> products = productRepository.findAll();
		System.out.println("All products:::: " + products);
		//findAll is implemented in default SimpleJpaRepository

		List<Product> bySku = productRepository.findBySku("maza_122");
		System.out.println("All products bySku maza_122:::: " + bySku);
		//notice here findBySku is not in-built method in any repo.
		//I have created a custom method with the help of Spring Data JPA provided rules and keywords

		List<Product> pepsi = productRepository.findByTitleAndPrice("pepsi", BigDecimal.valueOf(10));
		System.out.println("All products pepsi:::: " + pepsi);

		List<Product> pepsiWIthQuantity = productRepository.findByTitleAndQuantity("pepsi", 5);
		System.out.println("All products pepsiWIthQuantity:::: " + pepsiWIthQuantity);
	}

}
