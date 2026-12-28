package com.study.jpaTutorial.jpaTutorial.controllers;

import com.study.jpaTutorial.jpaTutorial.DTO.CProduct;
import com.study.jpaTutorial.jpaTutorial.DTO.IProduct;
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

import java.math.BigDecimal;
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
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "0") Integer PageNumber) {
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



    //:::: P R O J E C T I O N ::::
    //there are two ways to implement projection
    //1- using interface (clean code but use for read only)
    @GetMapping(path = "/projection")
    public List<IProduct> getProductWithProjection(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "0") Integer PageNumber
    ){

        //EX: Get only id, title, price from all entries in table
        List<IProduct> p1 = productRepository.fetchIdTitlePriceOnly();

        //Ex: with sort and page and projection
        Sort sort = Sort.by(Sort.Order.desc(sortBy));
        Pageable pageable = PageRequest.of(PageNumber, PAGE_SIZE, sort);
        Page<IProduct> p2 = productRepository.fetchIdTitlePriceOnlyWithPage(pageable);


        return p2.getContent();
    }


    @GetMapping(path = "/projectionClass")
    public List<CProduct> getProductWithProjectionUsingClass(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "0") Integer PageNumber
    ){

        //EX: Get only id, title from all entries in table
        List<CProduct> p1 = productRepository.fetchIdTitleOnly();

        //Ex: with sort and page and projection
        Sort sort = Sort.by(Sort.Order.desc(sortBy));
        Pageable pageable = PageRequest.of(PageNumber, PAGE_SIZE, sort);
        Page<CProduct> p2 = productRepository.fetchIdTitleOnlyWithPage(pageable);

        //EX: update title
        int updatedRows = productRepository.updateById(BigDecimal.valueOf(18), Long.valueOf(3));
        System.out.println(updatedRows);


        return p2.getContent();

    }

}
