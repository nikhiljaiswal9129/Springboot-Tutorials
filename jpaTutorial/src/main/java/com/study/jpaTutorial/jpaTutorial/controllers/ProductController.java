package com.study.jpaTutorial.jpaTutorial.controllers;

import com.study.jpaTutorial.jpaTutorial.entities.Product;
import com.study.jpaTutorial.jpaTutorial.repositories.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(path = "/product")
public class ProductController {

    private final ProductRepository  productRepository;
    private final int PAGE_SIZE = 5;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Product> getProduct(
            @RequestParam String sortBy,
            @RequestParam Integer PageNumber) {
        List<Product> x = productRepository.findAll(); //return all product


        //:::: S O R T I N G ::::
        /*
        Sort sort = Sort.by(Sort.Order.DIRECTION(fieldName));
        Sort sort = Sort.by(Sort.Order.asc("name"), Sort.Order.desc("price"));
        */

        //1- sort on the basis of sortBy variable
        List<Product> y = productRepository.findAll(Sort.by(sortBy).descending());

        //2- sort on the basis of sortBy variable first then id if two have same value of sortBy
        List<Product> z = productRepository.findAll(Sort.by(
                Sort.Order.desc(sortBy),
                Sort.Order.asc("id")
        ));

        //3- Another way of writing clause 2
        Sort sort = Sort.by(
                Sort.Order.desc(sortBy),
                Sort.Order.asc("price")
        );
        List<Product> z1 = productRepository.findAll(sort);


        //:::: P A G I N A T I O N ::::
        /*
        - it return page<T>
        - Pageable pageable = PageRequest.of(PageNumber, PAGE_SIZE);
        - Pageable pageable = PageRequest.of(PageNumber, PAGE_SIZE, sort)
        */

        Pageable pageable = PageRequest.of(PageNumber, PAGE_SIZE, sort);
        Page<Product> p1 = productRepository.findAll(pageable);



        return p1.getContent();
    }

}
