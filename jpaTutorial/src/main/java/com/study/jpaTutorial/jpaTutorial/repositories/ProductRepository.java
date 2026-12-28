package com.study.jpaTutorial.jpaTutorial.repositories;

import com.study.jpaTutorial.jpaTutorial.DTO.CProduct;
import com.study.jpaTutorial.jpaTutorial.DTO.IProduct;
import com.study.jpaTutorial.jpaTutorial.entities.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>
{
/*
   1- JpaRepository is an in-built repository provided by hibernate which implements
      SimpleJpaRepository which has many in-built methods like findById, deleteById, save, saveAll
      and many more...

   2- users can create as many as custom methods to get data by implementing various custom method in
      repository using rules and keywords provided by Spring Data JPA.
      <returnType> {'querySubject'+'queryPredicate'}(input if any);
      EX: List<Product> findBySku(String sku);

      URL for more rules and keywords -->
      https://docs.spring.io/spring-data/jpa/reference/repositories/query-keywords-reference.html
 */
    List<Product> findBySku(String sku);
    List<Product> findByTitleAndPrice(String title, BigDecimal Price);

//    Using Custom Query (used for complex queries like aggregation, average etc.)
//    @Query("select e from Product e where e.title=?1 and e.quantity=?2") will also work as same
    @Query("select e from Product e where e.title=:title and e.quantity=:quantity")
    List<Product> findByTitleAndQuantity(String title, Integer quantity);


    List<Product> id(long id);


    // PROJECTION applied here to fetch only id, title and price instead all columns
    @Query("select p.id as id, p.title as title, p.price as price from Product p")
    List<IProduct> fetchIdTitlePriceOnly();

    // PROJECTION applied here to fetch only id, title and price instead all columns with pageable
    @Query("select p.id as id, p.title as title, p.price as price from Product p")
    Page<IProduct> fetchIdTitlePriceOnlyWithPage(Pageable pageable);

    //PROJECTION using DTO object
    @Query("select new com.study.jpaTutorial.jpaTutorial.DTO.CProduct(p.id, p.title) from Product p")
    List<CProduct> fetchIdTitleOnly();

    //PROJECTION using DTO object with page and sort
    @Query("select new com.study.jpaTutorial.jpaTutorial.DTO.CProduct(p.id, p.title) from Product p")
    Page<CProduct> fetchIdTitleOnlyWithPage(Pageable pageable);

    //Update price with given id
    @Transactional //Executes the operation within a transaction
    @Modifying //By default, Spring Data JPA treats @Query as a SELECT query so adding this
    @Query("update Product p set p.price=:price where p.id=:id")
    int updateById(@Param("price")  BigDecimal price, @Param("id") Long id);
    //it returns the number of rows affected
}
