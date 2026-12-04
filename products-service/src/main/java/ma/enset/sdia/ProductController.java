package ma.enset.sdia;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/products") public class ProductController {
  private final ProductRepository repository;ProductController(ProductRepository repository){this.repository=repository;}
  @GetMapping public List<Product> list(){return repository.findAll();}
  @GetMapping("/{id}") public ResponseEntity<Product> one(@PathVariable Long id){return repository.findById(id).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
  @PostMapping public ResponseEntity<Product> add(@RequestBody Product product){if(product.name==null||product.name.isBlank()||product.price<0||product.quantity<0)return ResponseEntity.badRequest().build();product.id=null;return ResponseEntity.status(201).body(repository.save(product));}
  @Bean CommandLineRunner seedProducts(ProductRepository repository){return args->repository.saveAll(List.of(new Product("Clavier mécanique",350,12),new Product("Écran 24 pouces",1700,7),new Product("Souris sans fil",120,25)));}
}
