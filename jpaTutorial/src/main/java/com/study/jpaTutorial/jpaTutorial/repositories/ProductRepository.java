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
      These methods are actually implemented in SimpleJpaRepository using EntityManager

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


/*
   :::::::::::::::: HIBERNATE - ENTITY LIFECYCLE (Lec-3.6) :::::::::::::::::::

- TRANSIENT STATE: when we create an object of an entity, then that object is present in heap memory
  and that state is called transient state

- PERSISTENT STATE: At transient state when save(), persist(), update() method are called from entityManager
  using JpaRepository then that object of entity goes into persistent state. In this state the object get saved
  into database.
  If save(), persist(), update() etc. methods are not invoked in transient state over a object of the entity
  then that object goes to GARBAGE COLLECTOR.
  From transient state if, get(), load() methods are called then it ot directly goes to  persistent state.
  Persistent state is always get synced with database at the end of the operations.

- REMOVED STATE: when remove() method of entityManger is called that object goes to removed state.

- DETACHED STATE: This is different from removed state because from detached state object can go back
  to persistent state using save(), merge(), lock().
  From persistent state object can go to detached state using detach(), close(), clear() method provided by
  entityManager.


- PERSISTENCE CONTEXT: Inside a Transactional context when a db is call is made to fetch a data, then that
  data goes to persistence context and when user tries to fetch the same data again then no db is call
  made again because that data is present in the same persistence context of that transaction.
  EX:

  Public getProductById(String id) {
       Product p1 = productRepostory.findById(id);
       Product p2 = productRepostory.findById(id); //2nd DB call will be made.

       System.Out.Println(p1 == p2);    // prints false
  }

  @Transactional
  Public getProductById(String id) {
       Product p1 = productRepostory.findById(id);
       Product p2 = productRepostory.findById(id); // only one db call will be made

       System.Out.Println(p1 == p2);   // prints true.

       p1.setTitle("random");
       //Also one thing if user changes something in this p1 or p2 and didn't call save() or update(), still
       it going to be updated in DB because everything in the persistence state is going ot be synchronized
       with DB at the end. At the end one Hibernate call to update is made here.
  }

*/
